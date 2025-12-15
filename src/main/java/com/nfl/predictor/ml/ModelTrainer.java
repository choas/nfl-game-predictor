package com.nfl.predictor.ml;

import com.nfl.predictor.entity.Game;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.LabelFactory;
import org.tribuo.classification.dtree.CARTClassificationTrainer;
import org.tribuo.classification.ensemble.VotingCombiner;
import org.tribuo.classification.sgd.linear.LogisticRegressionTrainer;
import org.tribuo.classification.xgboost.XGBoostClassificationTrainer;
import org.tribuo.common.tree.RandomForestTrainer;
import org.tribuo.datasource.ListDataSource;
import org.tribuo.impl.ArrayExample;
import org.tribuo.provenance.SimpleDataSourceProvenance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
@RegisterForReflection(targets = {Model.class})
public class ModelTrainer {

    private static final Logger LOG = Logger.getLogger(ModelTrainer.class);

    @Inject
    FeatureBuilder featureBuilder;

    private static final String MODEL_PATH_LOGREG = "model-logreg.nfl";
    private static final String MODEL_PATH_RF = "model-randomforest.nfl";
    private static final String MODEL_PATH_XGB = "model-xgboost.nfl";

    public enum ModelType {
        LOGISTIC_REGRESSION("Logistic Regression", MODEL_PATH_LOGREG),
        RANDOM_FOREST("Random Forest", MODEL_PATH_RF),
        XGBOOST("XGBoost", MODEL_PATH_XGB);

        public final String displayName;
        public final String path;

        ModelType(String displayName, String path) {
            this.displayName = displayName;
            this.path = path;
        }
    }

    public record TrainingResult(
            Map<ModelType, Model<Label>> models,
            int trainingGames,
            Map<ModelType, Double> accuracies
    ) {}

    public TrainingResult trainAllModels(List<Game> games) throws Exception {
        List<TrainingExample> rows = featureBuilder.buildTrainingSet(games);

        if (rows.isEmpty()) {
            throw new IllegalStateException("No training data available.");
        }

        LOG.infof("Training with %d games and %d features", rows.size(), TrainingExample.FEATURE_NAMES.length);

        // Build dataset
        LabelFactory labelFactory = new LabelFactory();
        List<Example<Label>> examples = new ArrayList<>();

        for (var r : rows) {
            Example<Label> ex = new ArrayExample<>(
                    new Label(r.label()),
                    TrainingExample.FEATURE_NAMES,
                    r.toFeatureArray()
            );
            examples.add(ex);
        }

        ListDataSource<Label> dataSource = new ListDataSource<>(
                examples,
                labelFactory,
                new SimpleDataSourceProvenance("NFL Games", labelFactory)
        );

        MutableDataset<Label> dataset = new MutableDataset<>(dataSource);

        Map<ModelType, Model<Label>> models = new HashMap<>();
        Map<ModelType, Double> accuracies = new HashMap<>();

        // 1. Logistic Regression
        try {
            LOG.info("Training Logistic Regression...");
            var logRegTrainer = new LogisticRegressionTrainer();
            Model<Label> logRegModel = logRegTrainer.train(dataset);
            models.put(ModelType.LOGISTIC_REGRESSION, logRegModel);
            saveModel(logRegModel, ModelType.LOGISTIC_REGRESSION);
            accuracies.put(ModelType.LOGISTIC_REGRESSION, evaluateModel(logRegModel, dataset));
            LOG.infof("Logistic Regression trained. Accuracy: %.1f%%", accuracies.get(ModelType.LOGISTIC_REGRESSION) * 100);
        } catch (Exception e) {
            LOG.errorf("Failed to train Logistic Regression: %s", e.getMessage());
        }

        // 2. Random Forest
        try {
            LOG.info("Training Random Forest...");
            // CART trainer with fractional features for Random Forest
            var cartTrainer = new CARTClassificationTrainer(
                    6,     // maxDepth
                    5.0f,  // minChildWeight
                    0.0f,  // minImpurityDecrease
                    0.7f,  // fractionFeaturesInSplit (< 1.0 required for RF)
                    false, // useRandomSplitPoints (must be false for RF)
                    new org.tribuo.classification.dtree.impurity.GiniIndex(),
                    1L     // seed
            );
            var rfTrainer = new RandomForestTrainer<>(
                    cartTrainer,
                    new VotingCombiner(),
                    100  // number of trees
            );
            Model<Label> rfModel = rfTrainer.train(dataset);
            models.put(ModelType.RANDOM_FOREST, rfModel);
            saveModel(rfModel, ModelType.RANDOM_FOREST);
            accuracies.put(ModelType.RANDOM_FOREST, evaluateModel(rfModel, dataset));
            LOG.infof("Random Forest trained. Accuracy: %.1f%%", accuracies.get(ModelType.RANDOM_FOREST) * 100);
        } catch (Exception e) {
            LOG.errorf("Failed to train Random Forest: %s", e.getMessage());
        }

        // 3. XGBoost (may fail on some platforms due to native library issues)
        try {
            LOG.info("Training XGBoost...");
            var xgbTrainer = new XGBoostClassificationTrainer(
                    50     // numTrees (uses defaults for other params)
            );
            Model<Label> xgbModel = xgbTrainer.train(dataset);
            models.put(ModelType.XGBOOST, xgbModel);
            saveModel(xgbModel, ModelType.XGBOOST);
            accuracies.put(ModelType.XGBOOST, evaluateModel(xgbModel, dataset));
            LOG.infof("XGBoost trained. Accuracy: %.1f%%", accuracies.get(ModelType.XGBOOST) * 100);
        } catch (Exception | Error e) {
            LOG.warnf("XGBoost not available on this platform: %s", e.getMessage());
        }

        return new TrainingResult(models, rows.size(), accuracies);
    }

    private double evaluateModel(Model<Label> model, MutableDataset<Label> dataset) {
        var eval = new org.tribuo.classification.evaluation.LabelEvaluator();
        var evaluation = eval.evaluate(model, dataset);
        return evaluation.accuracy();
    }

    public void saveModel(Model<Label> m, ModelType type) throws Exception {
        m.serializeToFile(Paths.get(type.path));
    }

    public Model<Label> loadModel(ModelType type) throws Exception {
        Path path = Paths.get(type.path);
        if (!Files.exists(path)) {
            return null;
        }
        return (Model<Label>) Model.deserializeFromFile(path);
    }

    public Map<ModelType, Model<Label>> loadAllModels() {
        Map<ModelType, Model<Label>> models = new HashMap<>();
        for (ModelType type : ModelType.values()) {
            try {
                Model<Label> model = loadModel(type);
                if (model != null) {
                    models.put(type, model);
                }
            } catch (Exception e) {
                LOG.warnf("Could not load %s model: %s", type.displayName, e.getMessage());
            }
        }
        return models;
    }

    public boolean modelExists(ModelType type) {
        return Files.exists(Paths.get(type.path));
    }

    public boolean anyModelExists() {
        for (ModelType type : ModelType.values()) {
            if (modelExists(type)) return true;
        }
        return false;
    }

    // Legacy support - train single model
    public Model<Label> train(List<Game> games) throws Exception {
        var result = trainAllModels(games);
        return result.models().get(ModelType.LOGISTIC_REGRESSION);
    }

    // Legacy support
    public Model<Label> loadModel() throws Exception {
        return loadModel(ModelType.LOGISTIC_REGRESSION);
    }

    public boolean modelExists() {
        return anyModelExists();
    }
}

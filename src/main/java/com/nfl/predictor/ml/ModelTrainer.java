package com.nfl.predictor.ml;

import com.nfl.predictor.entity.Game;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.LabelFactory;
import org.tribuo.classification.sgd.linear.LogisticRegressionTrainer;
import org.tribuo.datasource.ListDataSource;
import org.tribuo.impl.ArrayExample;
import org.tribuo.provenance.SimpleDataSourceProvenance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@RegisterForReflection(targets = {Model.class})
public class ModelTrainer {

    @Inject
    FeatureBuilder featureBuilder;

    private static final String MODEL_PATH = "model.nfl";

    private static final String[] FEATURE_NAMES = {
            "homeWinPct", "awayWinPct",
            "homeAvgScored", "awayAvgScored",
            "homeAvgAllowed", "awayAvgAllowed",
            "homeAdvantage"
    };

    public Model<Label> train(List<Game> games) throws Exception {
        List<TrainingExample> rows = featureBuilder.buildTrainingSet(games);

        if (rows.isEmpty()) {
            throw new IllegalStateException("No training data available. Need completed games to train the model.");
        }

        LabelFactory labelFactory = new LabelFactory();
        List<Example<Label>> examples = new ArrayList<>();

        for (var r : rows) {
            Example<Label> ex = new ArrayExample<>(
                    new Label(r.label()),
                    FEATURE_NAMES,
                    new double[]{
                            r.homeWinPct(), r.awayWinPct(),
                            r.homeAvgPointsScored(), r.awayAvgPointsScored(),
                            r.homeAvgPointsAllowed(), r.awayAvgPointsAllowed(),
                            r.homeAdvantage()
                    }
            );
            examples.add(ex);
        }

        // Create a data source from examples
        ListDataSource<Label> dataSource = new ListDataSource<>(
                examples,
                labelFactory,
                new SimpleDataSourceProvenance("NFL Games", labelFactory)
        );

        // Create the dataset
        MutableDataset<Label> dataset = new MutableDataset<>(dataSource);

        var trainer = new LogisticRegressionTrainer();
        Model<Label> model = trainer.train(dataset);

        saveModel(model);
        return model;
    }

    public void saveModel(Model<Label> m) throws Exception {
        m.serializeToFile(Paths.get(MODEL_PATH));
    }

    public Model<Label> loadModel() throws Exception {
        Path path = Paths.get(MODEL_PATH);
        if (!Files.exists(path)) {
            return null;
        }
        return (Model<Label>) Model.deserializeFromFile(path);
    }

    public boolean modelExists() {
        return Files.exists(Paths.get(MODEL_PATH));
    }
}

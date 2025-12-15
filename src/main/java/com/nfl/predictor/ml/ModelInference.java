package com.nfl.predictor.ml;

import com.nfl.predictor.entity.Game;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.classification.Label;
import org.tribuo.impl.ArrayExample;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ModelInference {

    @Inject
    FeatureBuilder featureBuilder;

    @Inject
    ModelTrainer trainer;

    private Map<ModelTrainer.ModelType, Model<Label>> models = new HashMap<>();

    private void ensureModelsLoaded() throws Exception {
        if (models.isEmpty()) {
            models = trainer.loadAllModels();
            if (models.isEmpty()) {
                throw new IllegalStateException("No models trained yet. Please train models first via /api/admin/model/train");
            }
        }
    }

    public record PredictionResult(
            double homeWinProbability,
            boolean homeWinPredicted
    ) {}

    public record MultiModelPrediction(
            Map<String, PredictionResult> predictions,
            PredictionResult consensus
    ) {}

    /**
     * Get predictions from all available models
     */
    public MultiModelPrediction predictAll(Game game, List<Game> allGames) throws Exception {
        ensureModelsLoaded();

        var features = featureBuilder.fromGame(game, allGames);
        Example<Label> ex = new ArrayExample<>(
                new Label("UNKNOWN"),
                TrainingExample.FEATURE_NAMES,
                features.toFeatureArray()
        );

        Map<String, PredictionResult> predictions = new HashMap<>();
        double totalProb = 0;
        int modelCount = 0;

        for (var entry : models.entrySet()) {
            try {
                PredictionResult result = predictWithModel(entry.getValue(), ex);
                predictions.put(entry.getKey().displayName, result);
                totalProb += result.homeWinProbability();
                modelCount++;
            } catch (Exception e) {
                // Skip failed predictions
            }
        }

        // Consensus: average of all model predictions
        double consensusProb = modelCount > 0 ? totalProb / modelCount : 0.5;
        PredictionResult consensus = new PredictionResult(consensusProb, consensusProb > 0.5);

        return new MultiModelPrediction(predictions, consensus);
    }

    private PredictionResult predictWithModel(Model<Label> model, Example<Label> ex) {
        var prediction = model.predict(ex);
        var scores = prediction.getOutputScores();

        var homeScoreLabel = scores.get("HOME_WIN");
        var awayScoreLabel = scores.get("AWAY_WIN");

        double homeScore = homeScoreLabel != null ? homeScoreLabel.getScore() : 0.0;
        double awayScore = awayScoreLabel != null ? awayScoreLabel.getScore() : 0.0;

        // Normalize using softmax
        double expHome = Math.exp(homeScore);
        double expAway = Math.exp(awayScore);
        double prob = expHome / (expHome + expAway);

        return new PredictionResult(prob, prob > 0.5);
    }

    /**
     * Legacy single prediction (uses first available model)
     */
    public PredictionResult predict(Game game) throws Exception {
        ensureModelsLoaded();

        var features = featureBuilder.fromGame(game, null);
        Example<Label> ex = new ArrayExample<>(
                new Label("UNKNOWN"),
                TrainingExample.FEATURE_NAMES,
                features.toFeatureArray()
        );

        // Use first available model
        Model<Label> model = models.values().iterator().next();
        return predictWithModel(model, ex);
    }

    public void reloadModels() throws Exception {
        models = trainer.loadAllModels();
    }

    // Legacy method
    public void reloadModel() throws Exception {
        reloadModels();
    }
}

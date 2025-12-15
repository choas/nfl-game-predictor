package com.nfl.predictor.ml;

import com.nfl.predictor.entity.Game;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.classification.Label;
import org.tribuo.impl.ArrayExample;

@ApplicationScoped
public class ModelInference {

    @Inject
    FeatureBuilder featureBuilder;

    @Inject
    ModelTrainer trainer;

    private Model<Label> model;

    private static final String[] FEATURE_NAMES = {
            "homeWinPct", "awayWinPct",
            "homeAvgScored", "awayAvgScored",
            "homeAvgAllowed", "awayAvgAllowed",
            "homeAdvantage"
    };

    private void ensureModelLoaded() throws Exception {
        if (model == null) {
            model = trainer.loadModel();
            if (model == null) {
                throw new IllegalStateException("Model not trained yet. Please train the model first via /api/admin/model/train");
            }
        }
    }

    public record PredictionResult(double homeWinProbability, boolean homeWinPredicted) {}

    public PredictionResult predict(Game game) throws Exception {
        ensureModelLoaded();

        var f = featureBuilder.fromGame(game);

        Example<Label> ex = new ArrayExample<>(
                new Label("UNKNOWN"), // Placeholder label for prediction
                FEATURE_NAMES,
                new double[]{
                        f.homeWinPct(), f.awayWinPct(),
                        f.homeAvgPointsScored(), f.awayAvgPointsScored(),
                        f.homeAvgPointsAllowed(), f.awayAvgPointsAllowed(),
                        f.homeAdvantage()
                }
        );

        var prediction = model.predict(ex);
        var scores = prediction.getOutputScores();

        // Get scores for both outcomes
        var homeScoreLabel = scores.get("HOME_WIN");
        var awayScoreLabel = scores.get("AWAY_WIN");

        double homeScore = homeScoreLabel != null ? homeScoreLabel.getScore() : 0.0;
        double awayScore = awayScoreLabel != null ? awayScoreLabel.getScore() : 0.0;

        // Normalize to get actual probability (softmax)
        double expHome = Math.exp(homeScore);
        double expAway = Math.exp(awayScore);
        double prob = expHome / (expHome + expAway);

        return new PredictionResult(prob, prob > 0.5);
    }

    public void reloadModel() throws Exception {
        model = trainer.loadModel();
    }
}

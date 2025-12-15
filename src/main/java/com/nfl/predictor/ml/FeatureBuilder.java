package com.nfl.predictor.ml;

import com.nfl.predictor.entity.Game;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class FeatureBuilder {

    public TrainingExample fromGame(Game g) {
        return new TrainingExample(
                g.homeTeam.getWinPercentage(),
                g.awayTeam.getWinPercentage(),
                g.homeTeam.getAveragePointsScored(),
                g.awayTeam.getAveragePointsScored(),
                g.homeTeam.getAveragePointsAllowed(),
                g.awayTeam.getAveragePointsAllowed(),
                1.0, // Home advantage factor
                g.wasHomeWin() ? "HOME_WIN" : "AWAY_WIN"
        );
    }

    public List<TrainingExample> buildTrainingSet(List<Game> completedGames) {
        return completedGames.stream()
                .filter(g -> g.homeTeam != null && g.awayTeam != null)
                .map(this::fromGame)
                .toList();
    }
}

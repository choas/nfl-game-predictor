package com.nfl.predictor.ml;

public record TrainingExample(
        double homeWinPct,
        double awayWinPct,
        double homeAvgPointsScored,
        double awayAvgPointsScored,
        double homeAvgPointsAllowed,
        double awayAvgPointsAllowed,
        double homeAdvantage,
        String label, // "HOME_WIN" or "AWAY_WIN"
        // Extended features
        double h2hWinRate,        // Head-to-head win rate
        double homeRecentForm,    // Home team's recent form (last 5 games)
        double awayRecentForm,    // Away team's recent form (last 5 games)
        double homePointDiff,     // Home team point differential
        double awayPointDiff      // Away team point differential
) {
    // Feature names for Tribuo
    public static final String[] FEATURE_NAMES = {
            "homeWinPct", "awayWinPct",
            "homeAvgScored", "awayAvgScored",
            "homeAvgAllowed", "awayAvgAllowed",
            "homeAdvantage",
            "h2hWinRate",
            "homeRecentForm", "awayRecentForm",
            "homePointDiff", "awayPointDiff"
    };

    public double[] toFeatureArray() {
        return new double[]{
                homeWinPct, awayWinPct,
                homeAvgPointsScored, awayAvgPointsScored,
                homeAvgPointsAllowed, awayAvgPointsAllowed,
                homeAdvantage,
                h2hWinRate,
                homeRecentForm, awayRecentForm,
                homePointDiff, awayPointDiff
        };
    }
}

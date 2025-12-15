package com.nfl.predictor.ml;

import com.nfl.predictor.entity.Game;
import com.nfl.predictor.entity.Team;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class FeatureBuilder {

    // Current season start (for weighting recent games more)
    private LocalDateTime getCurrentSeasonStart() {
        int year = LocalDate.now().getMonthValue() >= 9
                ? LocalDate.now().getYear()
                : LocalDate.now().getYear() - 1;
        return LocalDateTime.of(year, 9, 1, 0, 0);
    }

    public TrainingExample fromGame(Game g) {
        return fromGame(g, null);
    }

    public TrainingExample fromGame(Game g, List<Game> allGames) {
        // Basic team stats
        double homeWinPct = g.homeTeam.getWinPercentage();
        double awayWinPct = g.awayTeam.getWinPercentage();
        double homeAvgScored = g.homeTeam.getAveragePointsScored();
        double awayAvgScored = g.awayTeam.getAveragePointsScored();
        double homeAvgAllowed = g.homeTeam.getAveragePointsAllowed();
        double awayAvgAllowed = g.awayTeam.getAveragePointsAllowed();

        // Head-to-head record (home team wins against this opponent)
        double h2hWinRate = 0.5; // Default to neutral
        if (allGames != null) {
            h2hWinRate = calculateH2HWinRate(g.homeTeam, g.awayTeam, allGames, g);
        }

        // Current season form (weight recent games more)
        double homeRecentForm = 0.5;
        double awayRecentForm = 0.5;
        if (allGames != null) {
            homeRecentForm = calculateRecentForm(g.homeTeam, allGames, g, 5);
            awayRecentForm = calculateRecentForm(g.awayTeam, allGames, g, 5);
        }

        // Point differential (better indicator than raw points)
        double homePointDiff = homeAvgScored - homeAvgAllowed;
        double awayPointDiff = awayAvgScored - awayAvgAllowed;

        // Home advantage factor
        double homeAdvantage = 1.0;

        String label = g.completed && g.homeScore != null && g.awayScore != null
                ? (g.wasHomeWin() ? "HOME_WIN" : "AWAY_WIN")
                : "UNKNOWN";

        return new TrainingExample(
                homeWinPct,
                awayWinPct,
                homeAvgScored,
                awayAvgScored,
                homeAvgAllowed,
                awayAvgAllowed,
                homeAdvantage,
                label,
                // Extended features
                h2hWinRate,
                homeRecentForm,
                awayRecentForm,
                homePointDiff,
                awayPointDiff
        );
    }

    /**
     * Calculate head-to-head win rate for home team vs away team
     */
    private double calculateH2HWinRate(Team home, Team away, List<Game> allGames, Game excludeGame) {
        int h2hWins = 0;
        int h2hGames = 0;

        for (Game g : allGames) {
            if (g.equals(excludeGame) || !g.completed) continue;
            if (g.homeScore == null || g.awayScore == null) continue;

            // Games where these two teams played
            boolean isH2H = (g.homeTeam != null && g.awayTeam != null) &&
                    ((g.homeTeam.id.equals(home.id) && g.awayTeam.id.equals(away.id)) ||
                     (g.homeTeam.id.equals(away.id) && g.awayTeam.id.equals(home.id)));

            if (isH2H) {
                h2hGames++;
                // Count wins for 'home' team (regardless of where they played)
                if (g.homeTeam.id.equals(home.id) && g.homeScore > g.awayScore) {
                    h2hWins++;
                } else if (g.awayTeam.id.equals(home.id) && g.awayScore > g.homeScore) {
                    h2hWins++;
                }
            }
        }

        return h2hGames > 0 ? (double) h2hWins / h2hGames : 0.5;
    }

    /**
     * Calculate recent form (win rate in last N games)
     */
    private double calculateRecentForm(Team team, List<Game> allGames, Game excludeGame, int lastN) {
        // Get recent games for this team, sorted by date descending
        List<Game> recentGames = allGames.stream()
                .filter(g -> g.completed && !g.equals(excludeGame))
                .filter(g -> g.homeScore != null && g.awayScore != null)
                .filter(g -> (g.homeTeam != null && g.homeTeam.id.equals(team.id)) ||
                             (g.awayTeam != null && g.awayTeam.id.equals(team.id)))
                .filter(g -> g.gameDate != null && excludeGame.gameDate != null &&
                             g.gameDate.isBefore(excludeGame.gameDate))
                .sorted((a, b) -> b.gameDate.compareTo(a.gameDate))
                .limit(lastN)
                .toList();

        if (recentGames.isEmpty()) return 0.5;

        int wins = 0;
        for (Game g : recentGames) {
            boolean isHome = g.homeTeam != null && g.homeTeam.id.equals(team.id);
            if (isHome && g.homeScore > g.awayScore) wins++;
            else if (!isHome && g.awayScore > g.homeScore) wins++;
        }

        return (double) wins / recentGames.size();
    }

    public List<TrainingExample> buildTrainingSet(List<Game> completedGames) {
        return completedGames.stream()
                .filter(g -> g.homeTeam != null && g.awayTeam != null)
                .map(g -> fromGame(g, completedGames))
                .toList();
    }
}

package com.nfl.predictor.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "games")
public class Game extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "game_seq")
    @SequenceGenerator(name = "game_seq", sequenceName = "game_seq", initialValue = 100, allocationSize = 1)
    public Long id;

    @Column(unique = true)
    public String espnId;

    @ManyToOne
    public Team homeTeam;

    @ManyToOne
    public Team awayTeam;

    public LocalDateTime gameDate;

    public Integer homeScore;

    public Integer awayScore;

    public Boolean completed = false;

    public Double predictedHomeWinProbability;

    public Boolean predictedHomeWin;

    // Multi-model predictions (stored as JSON-like string for simplicity)
    public Double logRegProb;
    public Double randomForestProb;
    public Double xgboostProb;
    public Double consensusProb;

    // Transient field for template display
    @Transient
    public java.util.Map<String, Double> modelPredictions;

    public boolean wasHomeWin() {
        return completed && homeScore != null && awayScore != null && homeScore > awayScore;
    }

    // Helper methods for Qute templates
    public int getConfidencePercent() {
        Double prob = consensusProb != null ? consensusProb : predictedHomeWinProbability;
        if (prob == null) return 0;
        boolean homeWin = prob > 0.5;
        if (homeWin) {
            return (int) (prob * 100);
        } else {
            return (int) ((1 - prob) * 100);
        }
    }

    public String getPredictedWinnerName() {
        Double prob = consensusProb != null ? consensusProb : predictedHomeWinProbability;
        if (prob == null) return "Unknown";
        boolean homeWin = prob > 0.5;
        if (homeWin) {
            return homeTeam != null ? homeTeam.name : "Home Team";
        } else {
            return awayTeam != null ? awayTeam.name : "Away Team";
        }
    }

    // Multi-model helper methods
    public int getLogRegPercent() {
        return getWinnerPercent(logRegProb);
    }

    public int getRandomForestPercent() {
        return getWinnerPercent(randomForestProb);
    }

    public int getXgboostPercent() {
        return getWinnerPercent(xgboostProb);
    }

    public int getConsensusPercent() {
        return getWinnerPercent(consensusProb);
    }

    private int getWinnerPercent(Double prob) {
        if (prob == null) return 0;
        return prob > 0.5 ? (int)(prob * 100) : (int)((1 - prob) * 100);
    }

    public String getLogRegWinner() {
        return getWinnerName(logRegProb);
    }

    public String getRandomForestWinner() {
        return getWinnerName(randomForestProb);
    }

    public String getXgboostWinner() {
        return getWinnerName(xgboostProb);
    }

    public String getConsensusWinner() {
        return getWinnerName(consensusProb);
    }

    private String getWinnerName(Double prob) {
        if (prob == null) return "-";
        boolean homeWin = prob > 0.5;
        if (homeWin) {
            return homeTeam != null ? homeTeam.abbreviation : "HOME";
        } else {
            return awayTeam != null ? awayTeam.abbreviation : "AWAY";
        }
    }

    public boolean hasMultiModelPredictions() {
        return logRegProb != null || randomForestProb != null || xgboostProb != null;
    }

    public String getFormattedGameDate() {
        if (gameDate == null) return "";
        java.time.format.DateTimeFormatter formatter =
            java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a");
        return gameDate.format(formatter);
    }

    public static Game findByEspnId(String espnId) {
        return find("espnId", espnId).firstResult();
    }

    public static List<Game> findCompleted() {
        return list("completed = true");
    }

    public static List<Game> findUpcoming() {
        return list("completed = false and gameDate > ?1 order by gameDate", LocalDateTime.now());
    }

    public static List<Game> findRecentCompleted(int limit) {
        return find("completed = true order by gameDate desc").page(0, limit).list();
    }

    // Helper for results page - actual winner name
    public String getActualWinnerName() {
        if (!completed || homeScore == null || awayScore == null) return "TBD";
        if (homeScore > awayScore) {
            return homeTeam != null ? homeTeam.name : "Home Team";
        } else if (awayScore > homeScore) {
            return awayTeam != null ? awayTeam.name : "Away Team";
        }
        return "Tie";
    }

    // Helper - was prediction correct?
    public boolean wasPredictionCorrect() {
        if (!completed || predictedHomeWin == null || homeScore == null || awayScore == null) {
            return false;
        }
        boolean actualHomeWin = homeScore > awayScore;
        return predictedHomeWin == actualHomeWin;
    }

    // Per-model prediction correctness helpers
    private boolean wasModelCorrect(Double prob) {
        if (!completed || prob == null || homeScore == null || awayScore == null) {
            return false;
        }
        boolean predictedHomeWin = prob > 0.5;
        boolean actualHomeWin = homeScore > awayScore;
        return predictedHomeWin == actualHomeWin;
    }

    public boolean wasLogRegCorrect() {
        return wasModelCorrect(logRegProb);
    }

    public boolean wasRandomForestCorrect() {
        return wasModelCorrect(randomForestProb);
    }

    public boolean wasXgboostCorrect() {
        return wasModelCorrect(xgboostProb);
    }

    public boolean wasConsensusCorrect() {
        return wasModelCorrect(consensusProb);
    }

    // Actual winner abbreviation for highlighting
    public String getActualWinnerAbbrev() {
        if (!completed || homeScore == null || awayScore == null) return "";
        if (homeScore > awayScore) {
            return homeTeam != null ? homeTeam.abbreviation : "HOME";
        } else if (awayScore > homeScore) {
            return awayTeam != null ? awayTeam.abbreviation : "AWAY";
        }
        return "TIE";
    }

    public boolean isHomeWinner() {
        return completed && homeScore != null && awayScore != null && homeScore > awayScore;
    }

    public boolean isAwayWinner() {
        return completed && homeScore != null && awayScore != null && awayScore > homeScore;
    }

    // Helper - score display like "24-17"
    public String getScoreDisplay() {
        if (homeScore == null || awayScore == null) return "-";
        return homeScore + "-" + awayScore;
    }

    // Helper - formatted short date for results
    public String getShortDate() {
        if (gameDate == null) return "";
        java.time.format.DateTimeFormatter formatter =
            java.time.format.DateTimeFormatter.ofPattern("MMM d");
        return gameDate.format(formatter);
    }
}

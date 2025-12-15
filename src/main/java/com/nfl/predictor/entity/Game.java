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

    public boolean wasHomeWin() {
        return completed && homeScore != null && awayScore != null && homeScore > awayScore;
    }

    // Helper methods for Qute templates
    public int getConfidencePercent() {
        if (predictedHomeWinProbability == null) return 0;
        if (predictedHomeWin != null && predictedHomeWin) {
            return (int) (predictedHomeWinProbability * 100);
        } else {
            return (int) ((1 - predictedHomeWinProbability) * 100);
        }
    }

    public String getPredictedWinnerName() {
        if (predictedHomeWin != null && predictedHomeWin) {
            return homeTeam != null ? homeTeam.name : "Home Team";
        } else {
            return awayTeam != null ? awayTeam.name : "Away Team";
        }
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
}

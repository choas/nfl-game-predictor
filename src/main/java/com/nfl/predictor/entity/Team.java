package com.nfl.predictor.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table(name = "teams")
public class Team extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "team_seq")
    @SequenceGenerator(name = "team_seq", sequenceName = "team_seq", initialValue = 100, allocationSize = 1)
    public Long id;

    @Column(unique = true)
    public String espnId;

    public String name;

    public String abbreviation;

    public String conference; // AFC or NFC

    public String division;   // East, North, South, West

    public Integer wins = 0;

    public Integer losses = 0;

    public Integer pointsScored = 0;

    public Integer pointsAllowed = 0;

    public double getWinPercentage() {
        int played = wins + losses;
        return played > 0 ? (double) wins / played : 0.5;
    }

    public double getAveragePointsScored() {
        int played = wins + losses;
        return played > 0 ? (double) pointsScored / played : 21.0;
    }

    public double getAveragePointsAllowed() {
        int played = wins + losses;
        return played > 0 ? (double) pointsAllowed / played : 21.0;
    }

    // Helper method for Qute templates - returns integer PPG
    public int getPpg() {
        int played = wins + losses;
        return played > 0 ? pointsScored / played : 21;
    }

    // Returns record as "W-L" format for display
    public String getRecord() {
        return wins + "-" + losses;
    }

    public static Team findByEspnId(String espnId) {
        return find("espnId", espnId).firstResult();
    }

    public static java.util.List<Team> findByConference(String conference) {
        return list("conference", conference);
    }

    public static java.util.List<Team> findByDivision(String conference, String division) {
        return list("conference = ?1 and division = ?2", conference, division);
    }
}

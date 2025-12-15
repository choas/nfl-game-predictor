package com.nfl.predictor.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "teams")
public class Team extends PanacheEntity {

    @Column(unique = true)
    public String espnId;

    public String name;

    public String abbreviation;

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

    public static Team findByEspnId(String espnId) {
        return find("espnId", espnId).firstResult();
    }
}

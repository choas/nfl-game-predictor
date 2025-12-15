package com.nfl.predictor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ESPNScoreboardResponse {
    public List<ESPNEvent> events;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNEvent {
        public String id;
        public String date;
        public String name;
        public List<ESPNCompetition> competitions;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNCompetition {
        public String id;
        public String date;
        public List<ESPNCompetitor> competitors;
        public ESPNStatus status;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNCompetitor {
        public String id;
        public String homeAway;
        public ESPNTeamInfo team;
        public String score;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNTeamInfo {
        public String id;
        public String name;
        public String abbreviation;
        public String displayName;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNStatus {
        public ESPNStatusType type;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNStatusType {
        public String id;
        public String name;
        public String state;
        public boolean completed;
    }
}

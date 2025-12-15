package com.nfl.predictor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ESPNTeamsResponse {
    public List<ESPNSport> sports;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNSport {
        public List<ESPNLeague> leagues;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNLeague {
        public List<ESPNTeam> teams;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNTeam {
        public ESPNTeamDetails team;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ESPNTeamDetails {
        public String id;
        public String name;
        public String abbreviation;
        public String displayName;
    }
}

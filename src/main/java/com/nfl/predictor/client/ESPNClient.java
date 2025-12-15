package com.nfl.predictor.client;

import com.nfl.predictor.dto.ESPNScoreboardResponse;
import com.nfl.predictor.dto.ESPNTeamsResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "espn-api")
@Path("/sports/football/nfl")
public interface ESPNClient {

    @GET
    @Path("/scoreboard")
    ESPNScoreboardResponse getScoreboard(@QueryParam("dates") String dates);

    @GET
    @Path("/teams")
    ESPNTeamsResponse getTeams();

    @GET
    @Path("/teams/{id}")
    ESPNTeamsResponse.ESPNSingleTeamResponse getTeam(@jakarta.ws.rs.PathParam("id") String teamId);
}

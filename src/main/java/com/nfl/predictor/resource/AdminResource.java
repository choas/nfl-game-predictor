package com.nfl.predictor.resource;

import com.nfl.predictor.entity.Game;
import com.nfl.predictor.entity.Team;
import com.nfl.predictor.ml.ModelInference;
import com.nfl.predictor.ml.ModelTrainer;
import com.nfl.predictor.service.DataLoaderService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/api/admin")
public class AdminResource {

    @Inject
    ModelTrainer modelTrainer;

    @Inject
    ModelInference modelInference;

    @Inject
    DataLoaderService dataLoaderService;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "NFL Game Predictor API";
    }

    @GET
    @Path("/teams")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Team> getTeams() {
        return Team.listAll();
    }

    @GET
    @Path("/games")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Game> getGames() {
        return Game.listAll();
    }

    @GET
    @Path("/games/completed")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Game> getCompletedGames() {
        return Game.findCompleted();
    }

    @GET
    @Path("/games/upcoming")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Game> getUpcomingGames() {
        return Game.findUpcoming();
    }

    @GET
    @Path("/model/train")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response trainModel() {
        try {
            List<Game> completedGames = Game.findCompleted();
            if (completedGames.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "No completed games available for training"))
                        .build();
            }

            var result = modelTrainer.trainAllModels(completedGames);
            modelInference.reloadModels();

            // Build accuracy map for response
            Map<String, String> accuracies = new HashMap<>();
            for (var entry : result.accuracies().entrySet()) {
                accuracies.put(entry.getKey().displayName, String.format("%.1f%%", entry.getValue() * 100));
            }

            return Response.ok(Map.of(
                    "status", "success",
                    "message", "All models trained successfully",
                    "trainingGames", result.trainingGames(),
                    "modelsCount", result.models().size(),
                    "accuracies", accuracies
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/model/status")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getModelStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("modelExists", modelTrainer.modelExists());
        status.put("completedGames", Game.findCompleted().size());
        status.put("upcomingGames", Game.findUpcoming().size());
        status.put("totalTeams", Team.count());
        return Response.ok(status).build();
    }

    @GET
    @Path("/predictions")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response getPredictions() {
        try {
            List<Game> upcoming = Game.findUpcoming();
            List<Map<String, Object>> predictions = new java.util.ArrayList<>();

            for (Game g : upcoming) {
                if (g.predictedHomeWinProbability == null) {
                    try {
                        var result = modelInference.predict(g);
                        g.predictedHomeWinProbability = result.homeWinProbability();
                        g.predictedHomeWin = result.homeWinPredicted();
                        g.persist();
                    } catch (Exception e) {
                        // Skip games where prediction fails
                        continue;
                    }
                }

                Map<String, Object> prediction = new HashMap<>();
                prediction.put("gameId", g.id);
                prediction.put("espnId", g.espnId);
                prediction.put("homeTeam", g.homeTeam != null ? g.homeTeam.name : "Unknown");
                prediction.put("awayTeam", g.awayTeam != null ? g.awayTeam.name : "Unknown");
                prediction.put("gameDate", g.gameDate);
                prediction.put("homeWinProbability", g.predictedHomeWinProbability);
                prediction.put("predictedWinner", g.predictedHomeWin != null && g.predictedHomeWin
                        ? (g.homeTeam != null ? g.homeTeam.name : "Home")
                        : (g.awayTeam != null ? g.awayTeam.name : "Away"));
                predictions.add(prediction);
            }

            return Response.ok(predictions).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/load/teams")
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadTeamsFromESPN() {
        try {
            dataLoaderService.loadTeamsFromESPN();
            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Teams loaded from ESPN",
                    "totalTeams", Team.count()
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/load/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadGamesFromESPN(@QueryParam("dates") String dates) {
        try {
            if (dates == null || dates.isEmpty()) {
                // Default to current season
                dates = dataLoaderService.getSeasonDateRange(2024);
            }
            dataLoaderService.loadGamesFromESPN(dates);
            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Games loaded from ESPN",
                    "dateRange", dates,
                    "totalGames", Game.count()
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/recalculate-stats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response recalculateStats() {
        try {
            dataLoaderService.recalculateTeamStats();
            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Team statistics recalculated"
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/sync-records")
    @Produces(MediaType.APPLICATION_JSON)
    public Response syncTeamRecords() {
        try {
            dataLoaderService.syncTeamRecordsFromESPN();
            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Team records synced from ESPN",
                    "totalTeams", Team.count()
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/refresh-games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response refreshUpcomingGames() {
        try {
            int upcomingCount = dataLoaderService.refreshUpcomingGames();
            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Upcoming games refreshed from ESPN",
                    "upcomingGames", upcomingCount,
                    "completedGames", Game.findCompleted().size()
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/load/season")
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadSingleSeason(@QueryParam("year") int year) {
        try {
            int gamesLoaded = dataLoaderService.loadSingleSeason(year);
            return Response.ok(Map.of(
                    "status", "success",
                    "message", String.format("Season %d-%d loaded", year, year + 1),
                    "gamesLoaded", gamesLoaded,
                    "totalCompletedGames", Game.findCompleted().size()
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/load/historical")
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadHistoricalData(
            @QueryParam("startYear") Integer startYear,
            @QueryParam("endYear") Integer endYear,
            @QueryParam("clear") @DefaultValue("false") boolean clearFirst) {
        try {
            // Default: 10 years of data ending with current season
            // NFL season year = current year if Sep-Dec, previous year if Jan-Aug
            int currentSeasonYear = java.time.LocalDate.now().getMonthValue() >= 9
                    ? java.time.LocalDate.now().getYear()
                    : java.time.LocalDate.now().getYear() - 1;

            int effectiveEndYear = endYear != null ? endYear : currentSeasonYear;
            int effectiveStartYear = startYear != null ? startYear : effectiveEndYear - 9;

            if (clearFirst) {
                dataLoaderService.clearAllGames();
            }
            int gamesLoaded = dataLoaderService.loadHistoricalSeasons(effectiveStartYear, effectiveEndYear);
            return Response.ok(Map.of(
                    "status", "success",
                    "message", String.format("Historical data loaded from %d to %d", effectiveStartYear, effectiveEndYear),
                    "newGamesLoaded", gamesLoaded,
                    "totalCompletedGames", Game.findCompleted().size()
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/assign-divisions")
    @Produces(MediaType.APPLICATION_JSON)
    public Response assignDivisions() {
        try {
            dataLoaderService.assignTeamDivisions();
            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Team divisions assigned",
                    "teamsWithDivisions", Team.count("conference is not null")
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/backfill-predictions")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response backfillPredictions() {
        try {
            List<Game> completed = Game.findCompleted();
            List<Game> allGames = Game.listAll();
            int updated = 0;
            int correct = 0;

            for (Game g : completed) {
                // Update all games that don't have multi-model predictions
                if (g.logRegProb == null && g.homeTeam != null && g.awayTeam != null) {
                    try {
                        var multiResult = modelInference.predictAll(g, allGames);

                        // Save consensus prediction
                        g.predictedHomeWinProbability = multiResult.consensus().homeWinProbability();
                        g.predictedHomeWin = multiResult.consensus().homeWinPredicted();
                        g.consensusProb = multiResult.consensus().homeWinProbability();

                        // Save individual model predictions
                        var predictions = multiResult.predictions();
                        if (predictions.containsKey("Logistic Regression")) {
                            g.logRegProb = predictions.get("Logistic Regression").homeWinProbability();
                        }
                        if (predictions.containsKey("Random Forest")) {
                            g.randomForestProb = predictions.get("Random Forest").homeWinProbability();
                        }
                        if (predictions.containsKey("XGBoost")) {
                            g.xgboostProb = predictions.get("XGBoost").homeWinProbability();
                        }

                        g.persist();
                        updated++;

                        if (g.wasPredictionCorrect()) {
                            correct++;
                        }
                    } catch (Exception e) {
                        // Skip games where prediction fails
                    }
                }
            }

            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Multi-model predictions backfilled for completed games",
                    "gamesUpdated", updated,
                    "correctPredictions", correct,
                    "accuracy", updated > 0 ? String.format("%.1f%%", (double) correct / updated * 100) : "N/A"
            )).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}

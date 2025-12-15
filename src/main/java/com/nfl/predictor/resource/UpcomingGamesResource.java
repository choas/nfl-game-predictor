package com.nfl.predictor.resource;

import com.nfl.predictor.entity.Game;
import com.nfl.predictor.ml.ModelInference;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.time.LocalDateTime;
import java.util.List;

@Path("/upcoming-games")
public class UpcomingGamesResource {

    @Inject
    ModelInference inference;

    @Inject
    @Location("upcoming-games.html")
    Template template;

    private static final int PAGE_SIZE = 10;

    @GET
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public TemplateInstance get(@QueryParam("page") @DefaultValue("0") int page) {
        List<Game> upcoming = Game.find(
                "completed = false and gameDate > ?1 order by gameDate",
                LocalDateTime.now()
        ).list();

        // Get all completed games for H2H and recent form calculations
        List<Game> allGames = Game.findCompleted();

        // Generate multi-model predictions for games that don't have them yet
        for (var g : upcoming) {
            if (!g.hasMultiModelPredictions() && g.homeTeam != null && g.awayTeam != null) {
                try {
                    var result = inference.predictAll(g, allGames);

                    // Store individual model predictions
                    var preds = result.predictions();
                    if (preds.containsKey("Logistic Regression")) {
                        g.logRegProb = preds.get("Logistic Regression").homeWinProbability();
                    }
                    if (preds.containsKey("Random Forest")) {
                        g.randomForestProb = preds.get("Random Forest").homeWinProbability();
                    }
                    if (preds.containsKey("XGBoost")) {
                        g.xgboostProb = preds.get("XGBoost").homeWinProbability();
                    }

                    // Store consensus
                    g.consensusProb = result.consensus().homeWinProbability();
                    g.predictedHomeWinProbability = g.consensusProb;
                    g.predictedHomeWin = result.consensus().homeWinPredicted();

                    g.persist();
                } catch (Exception e) {
                    // Model might not be trained yet, skip prediction
                }
            }
        }

        // Pagination
        int totalGames = upcoming.size();
        int totalPages = (int) Math.ceil((double) totalGames / PAGE_SIZE);
        int fromIndex = page * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalGames);

        List<Game> gamesForPage = fromIndex < totalGames
                ? upcoming.subList(fromIndex, toIndex)
                : List.of();

        return template
                .data("games", gamesForPage)
                .data("currentPage", page)
                .data("totalPages", totalPages)
                .data("totalGames", totalGames)
                .data("hasPrevious", page > 0)
                .data("hasNext", page < totalPages - 1);
    }
}

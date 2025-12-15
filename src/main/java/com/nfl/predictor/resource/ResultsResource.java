package com.nfl.predictor.resource;

import com.nfl.predictor.entity.Game;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Path("/results")
public class ResultsResource {

    @Inject
    @Location("results.html")
    Template template;

    private static final int PAGE_SIZE = 20;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@QueryParam("page") @DefaultValue("0") int page) {
        // Calculate current season start date
        // NFL season starts in September, so if we're Jan-Aug, it's previous year's season
        int currentSeasonYear = LocalDate.now().getMonthValue() >= 9
                ? LocalDate.now().getYear()
                : LocalDate.now().getYear() - 1;
        LocalDateTime seasonStart = LocalDateTime.of(currentSeasonYear, 9, 1, 0, 0);

        // Get current season completed games only, sorted latest first
        List<Game> allCompleted = Game.find(
                "completed = true and gameDate >= ?1 order by gameDate desc",
                seasonStart
        ).list();

        // Calculate accuracy stats
        long gamesWithPredictions = allCompleted.stream()
                .filter(g -> g.predictedHomeWin != null)
                .count();
        long correctPredictions = allCompleted.stream()
                .filter(Game::wasPredictionCorrect)
                .count();
        double accuracy = gamesWithPredictions > 0
                ? (double) correctPredictions / gamesWithPredictions * 100
                : 0;

        // Pagination
        int totalGames = allCompleted.size();
        int totalPages = (int) Math.ceil((double) totalGames / PAGE_SIZE);
        int fromIndex = page * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalGames);

        List<Game> gamesForPage = fromIndex < totalGames
                ? allCompleted.subList(fromIndex, toIndex)
                : List.of();

        String seasonLabel = currentSeasonYear + "-" + (currentSeasonYear + 1);

        return template
                .data("games", gamesForPage)
                .data("currentPage", page)
                .data("totalPages", totalPages)
                .data("totalGames", totalGames)
                .data("hasPrevious", page > 0)
                .data("hasNext", page < totalPages - 1)
                .data("gamesWithPredictions", gamesWithPredictions)
                .data("correctPredictions", correctPredictions)
                .data("accuracy", String.format("%.1f", accuracy))
                .data("season", seasonLabel);
    }
}

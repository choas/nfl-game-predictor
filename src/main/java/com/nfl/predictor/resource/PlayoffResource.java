package com.nfl.predictor.resource;

import com.nfl.predictor.entity.Team;
import com.nfl.predictor.service.DataLoaderService;
import com.nfl.predictor.service.PlayoffService;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/playoffs")
public class PlayoffResource {

    @Inject
    @Location("playoffs.html")
    Template template;

    @Inject
    PlayoffService playoffService;

    @Inject
    DataLoaderService dataLoaderService;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        // Ensure teams have division data
        long teamsWithDivision = Team.count("conference is not null");
        if (teamsWithDivision == 0) {
            dataLoaderService.assignTeamDivisions();
        }

        // Simulate playoffs
        PlayoffService.PlayoffBracket bracket = playoffService.simulatePlayoffs();

        // Get current season label
        int currentSeasonYear = LocalDate.now().getMonthValue() >= 9
                ? LocalDate.now().getYear()
                : LocalDate.now().getYear() - 1;
        String seasonLabel = currentSeasonYear + "-" + (currentSeasonYear + 1);

        // Get standings by division for display
        Map<String, List<Team>> afcByDivision = getStandingsByDivision("AFC");
        Map<String, List<Team>> nfcByDivision = getStandingsByDivision("NFC");

        return template
                .data("season", seasonLabel)
                .data("bracket", bracket)
                .data("afcSeeds", bracket.afc().seeds())
                .data("nfcSeeds", bracket.nfc().seeds())
                .data("afcWildCard", bracket.afc().wildCardRound())
                .data("nfcWildCard", bracket.nfc().wildCardRound())
                .data("afcDivisional", bracket.afc().divisionalRound())
                .data("nfcDivisional", bracket.nfc().divisionalRound())
                .data("afcChampionship", bracket.afc().conferenceChampionship())
                .data("nfcChampionship", bracket.nfc().conferenceChampionship())
                .data("superBowl", bracket.superBowl())
                .data("champion", bracket.superBowlChampion())
                .data("championConfidence", String.format("%.1f", bracket.championConfidence() * 100))
                .data("afcByDivision", afcByDivision)
                .data("nfcByDivision", nfcByDivision);
    }

    private Map<String, List<Team>> getStandingsByDivision(String conference) {
        List<Team> teams = Team.findByConference(conference);
        return teams.stream()
                .filter(t -> t.division != null)
                .sorted((a, b) -> {
                    // Sort by win percentage descending
                    int cmp = Double.compare(b.getWinPercentage(), a.getWinPercentage());
                    if (cmp == 0) {
                        cmp = Integer.compare(b.wins, a.wins);
                    }
                    return cmp;
                })
                .collect(Collectors.groupingBy(
                        t -> t.division,
                        Collectors.toList()
                ));
    }
}

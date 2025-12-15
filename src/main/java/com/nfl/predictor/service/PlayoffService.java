package com.nfl.predictor.service;

import com.nfl.predictor.entity.Game;
import com.nfl.predictor.entity.Team;
import com.nfl.predictor.ml.ModelInference;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class PlayoffService {

    private static final Logger LOG = Logger.getLogger(PlayoffService.class);

    @Inject
    ModelInference modelInference;

    public record PlayoffTeam(
            int seed,
            Team team,
            String record,
            double winPct,
            boolean divisionWinner
    ) {}

    public record PlayoffMatchup(
            PlayoffTeam higher,
            PlayoffTeam lower,
            Team predictedWinner,
            double confidence,
            String round
    ) {
        public int confidencePercent() {
            return (int) (confidence * 100);
        }
    }

    public record ConferencePlayoffs(
            String conference,
            List<PlayoffTeam> seeds,
            List<PlayoffMatchup> wildCardRound,
            List<PlayoffMatchup> divisionalRound,
            PlayoffMatchup conferenceChampionship,
            Team conferenceChampion
    ) {}

    public record PlayoffBracket(
            ConferencePlayoffs afc,
            ConferencePlayoffs nfc,
            PlayoffMatchup superBowl,
            Team superBowlChampion,
            double championConfidence
    ) {}

    public PlayoffBracket simulatePlayoffs() {
        LOG.info("Simulating NFL Playoffs...");

        // Get playoff seeds for each conference
        List<PlayoffTeam> afcSeeds = calculatePlayoffSeeds("AFC");
        List<PlayoffTeam> nfcSeeds = calculatePlayoffSeeds("NFC");

        // Simulate AFC playoffs
        ConferencePlayoffs afc = simulateConference("AFC", afcSeeds);

        // Simulate NFC playoffs
        ConferencePlayoffs nfc = simulateConference("NFC", nfcSeeds);

        // Super Bowl
        PlayoffMatchup superBowl = simulateMatchup(
                new PlayoffTeam(1, afc.conferenceChampion, afc.conferenceChampion.getRecord(),
                        afc.conferenceChampion.getWinPercentage(), true),
                new PlayoffTeam(1, nfc.conferenceChampion, nfc.conferenceChampion.getRecord(),
                        nfc.conferenceChampion.getWinPercentage(), true),
                "Super Bowl"
        );

        LOG.infof("Super Bowl Prediction: %s vs %s -> %s wins (%.1f%%)",
                afc.conferenceChampion.abbreviation,
                nfc.conferenceChampion.abbreviation,
                superBowl.predictedWinner.abbreviation,
                superBowl.confidence * 100);

        return new PlayoffBracket(afc, nfc, superBowl, superBowl.predictedWinner, superBowl.confidence);
    }

    private List<PlayoffTeam> calculatePlayoffSeeds(String conference) {
        List<Team> confTeams = Team.findByConference(conference);

        if (confTeams.isEmpty()) {
            LOG.warnf("No teams found for conference: %s", conference);
            return List.of();
        }

        // Group by division
        Map<String, List<Team>> byDivision = confTeams.stream()
                .filter(t -> t.division != null)
                .collect(Collectors.groupingBy(t -> t.division));

        List<PlayoffTeam> playoffTeams = new ArrayList<>();

        // Seeds 1-4: Division winners (sorted by record)
        List<Team> divisionWinners = new ArrayList<>();
        for (String div : List.of("East", "North", "South", "West")) {
            List<Team> divTeams = byDivision.getOrDefault(div, List.of());
            if (!divTeams.isEmpty()) {
                Team winner = divTeams.stream()
                        .max(Comparator.comparingDouble(Team::getWinPercentage)
                                .thenComparing(t -> t.wins))
                        .orElse(divTeams.get(0));
                divisionWinners.add(winner);
            }
        }

        // Sort division winners by record for seeds 1-4
        divisionWinners.sort(Comparator.comparingDouble(Team::getWinPercentage)
                .thenComparing(t -> t.wins)
                .reversed());

        int seed = 1;
        for (Team winner : divisionWinners) {
            playoffTeams.add(new PlayoffTeam(seed++, winner, winner.getRecord(),
                    winner.getWinPercentage(), true));
        }

        // Seeds 5-7: Wild cards (best remaining teams not division winners)
        Set<Long> divWinnerIds = divisionWinners.stream()
                .map(t -> t.id)
                .collect(Collectors.toSet());

        List<Team> wildCards = confTeams.stream()
                .filter(t -> !divWinnerIds.contains(t.id))
                .sorted(Comparator.comparingDouble(Team::getWinPercentage)
                        .thenComparing(t -> t.wins)
                        .reversed())
                .limit(3)
                .toList();

        for (Team wc : wildCards) {
            playoffTeams.add(new PlayoffTeam(seed++, wc, wc.getRecord(),
                    wc.getWinPercentage(), false));
        }

        LOG.infof("%s Seeds: %s", conference,
                playoffTeams.stream()
                        .map(p -> p.seed + "." + p.team.abbreviation)
                        .collect(Collectors.joining(", ")));

        return playoffTeams;
    }

    private ConferencePlayoffs simulateConference(String conference, List<PlayoffTeam> seeds) {
        if (seeds.size() < 7) {
            LOG.warnf("Not enough teams for %s playoffs (found %d)", conference, seeds.size());
            return new ConferencePlayoffs(conference, seeds, List.of(), List.of(), null, null);
        }

        // Wild Card Round (1 seed has bye)
        // #2 vs #7, #3 vs #6, #4 vs #5
        PlayoffMatchup wc1 = simulateMatchup(seeds.get(1), seeds.get(6), "Wild Card");
        PlayoffMatchup wc2 = simulateMatchup(seeds.get(2), seeds.get(5), "Wild Card");
        PlayoffMatchup wc3 = simulateMatchup(seeds.get(3), seeds.get(4), "Wild Card");

        List<PlayoffMatchup> wildCardRound = List.of(wc1, wc2, wc3);

        // Get wild card winners and re-seed for divisional
        List<Team> divRoundTeams = new ArrayList<>();
        divRoundTeams.add(seeds.get(0).team); // #1 seed
        divRoundTeams.add(wc1.predictedWinner);
        divRoundTeams.add(wc2.predictedWinner);
        divRoundTeams.add(wc3.predictedWinner);

        // Re-seed: #1 plays lowest remaining seed
        divRoundTeams.sort(Comparator.comparingDouble(Team::getWinPercentage)
                .thenComparing(t -> t.wins)
                .reversed());

        // Divisional Round
        PlayoffTeam div1Higher = createPlayoffTeam(1, divRoundTeams.get(0));
        PlayoffTeam div1Lower = createPlayoffTeam(4, divRoundTeams.get(3));
        PlayoffTeam div2Higher = createPlayoffTeam(2, divRoundTeams.get(1));
        PlayoffTeam div2Lower = createPlayoffTeam(3, divRoundTeams.get(2));

        PlayoffMatchup div1 = simulateMatchup(div1Higher, div1Lower, "Divisional");
        PlayoffMatchup div2 = simulateMatchup(div2Higher, div2Lower, "Divisional");

        List<PlayoffMatchup> divisionalRound = List.of(div1, div2);

        // Conference Championship
        PlayoffTeam ccHigher = createPlayoffTeam(1, div1.predictedWinner);
        PlayoffTeam ccLower = createPlayoffTeam(2, div2.predictedWinner);
        PlayoffMatchup confChamp = simulateMatchup(ccHigher, ccLower, conference + " Championship");

        return new ConferencePlayoffs(
                conference,
                seeds,
                wildCardRound,
                divisionalRound,
                confChamp,
                confChamp.predictedWinner
        );
    }

    private PlayoffTeam createPlayoffTeam(int seed, Team team) {
        return new PlayoffTeam(seed, team, team.getRecord(), team.getWinPercentage(), false);
    }

    private PlayoffMatchup simulateMatchup(PlayoffTeam higher, PlayoffTeam lower, String round) {
        try {
            // Create a virtual game for prediction
            // Higher seed is home team (playoff games favor higher seed for home field)
            Game virtualGame = new Game();
            virtualGame.homeTeam = higher.team;
            virtualGame.awayTeam = lower.team;

            List<Game> allGames = Game.findCompleted();
            var prediction = modelInference.predictAll(virtualGame, allGames);

            boolean homeWins = prediction.consensus().homeWinPredicted();
            double confidence = prediction.consensus().homeWinProbability();

            Team winner = homeWins ? higher.team : lower.team;
            double winnerConfidence = homeWins ? confidence : (1 - confidence);

            LOG.infof("%s: %s vs %s -> %s (%.1f%%)",
                    round, higher.team.abbreviation, lower.team.abbreviation,
                    winner.abbreviation, winnerConfidence * 100);

            return new PlayoffMatchup(higher, lower, winner, winnerConfidence, round);

        } catch (Exception e) {
            LOG.warnf("Prediction failed for %s vs %s, using win percentage",
                    higher.team.abbreviation, lower.team.abbreviation);

            // Fallback to win percentage
            Team winner = higher.winPct >= lower.winPct ? higher.team : lower.team;
            double confidence = Math.max(higher.winPct, lower.winPct);

            return new PlayoffMatchup(higher, lower, winner, confidence, round);
        }
    }
}

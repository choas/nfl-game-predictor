package com.nfl.predictor.service;

import com.nfl.predictor.client.ESPNClient;
import com.nfl.predictor.dto.ESPNScoreboardResponse;
import com.nfl.predictor.dto.ESPNTeamsResponse;
import com.nfl.predictor.entity.Game;
import com.nfl.predictor.entity.Team;
import com.nfl.predictor.ml.ModelTrainer;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class DataLoaderService {

    private static final Logger LOG = Logger.getLogger(DataLoaderService.class);

    @Inject
    @RestClient
    ESPNClient espnClient;

    @Inject
    ModelTrainer modelTrainer;

    void onStart(@Observes StartupEvent ev) {
        LOG.info("NFL Game Predictor starting up...");
        // Data is loaded via import.sql, so we just log status
        LOG.infof("Teams in database: %d", Team.count());
        LOG.infof("Games in database: %d", Game.count());
        LOG.infof("Completed games: %d", Game.findCompleted().size());
        LOG.infof("Upcoming games: %d", Game.findUpcoming().size());
    }

    @Transactional
    public void loadTeamsFromESPN() {
        LOG.info("Loading teams from ESPN API...");
        try {
            ESPNTeamsResponse response = espnClient.getTeams();
            if (response.sports != null && !response.sports.isEmpty()) {
                var league = response.sports.get(0).leagues.get(0);
                for (var teamWrapper : league.teams) {
                    var teamDetails = teamWrapper.team;
                    Team existing = Team.findByEspnId(teamDetails.id);
                    Team team = existing != null ? existing : new Team();

                    team.espnId = teamDetails.id;
                    team.name = teamDetails.displayName != null ? teamDetails.displayName : teamDetails.name;
                    team.abbreviation = teamDetails.abbreviation;

                    // Load record from ESPN team details
                    if (teamDetails.record != null && teamDetails.record.items != null && !teamDetails.record.items.isEmpty()) {
                        var totalRecord = teamDetails.record.items.get(0);
                        if (totalRecord.stats != null) {
                            for (var stat : totalRecord.stats) {
                                if ("wins".equals(stat.name)) {
                                    team.wins = (int) stat.value;
                                } else if ("losses".equals(stat.name)) {
                                    team.losses = (int) stat.value;
                                } else if ("pointsFor".equals(stat.name)) {
                                    team.pointsScored = (int) stat.value;
                                } else if ("pointsAgainst".equals(stat.name)) {
                                    team.pointsAllowed = (int) stat.value;
                                }
                            }
                        }
                    }

                    team.persist();
                    LOG.infof("Loaded team: %s (%d-%d)", team.name, team.wins, team.losses);
                }
            }
            LOG.infof("Teams loaded. Total: %d", Team.count());
        } catch (Exception e) {
            LOG.errorf("Error loading teams from ESPN: %s", e.getMessage());
        }
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void loadGamesFromESPN(String dateRange) {
        LOG.infof("Loading games from ESPN API for date range: %s", dateRange);
        try {
            ESPNScoreboardResponse response = espnClient.getScoreboard(dateRange);
            if (response.events != null) {
                for (var event : response.events) {
                    processGame(event);
                }
            }
            LOG.infof("Games loaded. Total: %d", Game.count());
        } catch (Exception e) {
            LOG.errorf("Error loading games from ESPN: %s", e.getMessage());
        }
    }

    private void processGame(ESPNScoreboardResponse.ESPNEvent event) {
        try {
            Game existing = Game.findByEspnId(event.id);
            if (existing != null) {
                // Update existing game if completed
                updateGameIfNeeded(existing, event);
                return;
            }

            if (event.competitions == null || event.competitions.isEmpty()) {
                return;
            }

            var competition = event.competitions.get(0);
            if (competition.competitors == null || competition.competitors.size() < 2) {
                return;
            }

            Team homeTeam = null;
            Team awayTeam = null;
            String homeScore = null;
            String awayScore = null;

            for (var competitor : competition.competitors) {
                Team team = Team.findByEspnId(competitor.team.id);
                if (team == null) {
                    // Create team if not exists
                    team = new Team();
                    team.espnId = competitor.team.id;
                    team.name = competitor.team.displayName != null ? competitor.team.displayName : competitor.team.name;
                    team.abbreviation = competitor.team.abbreviation;
                    team.persist();
                }

                if ("home".equalsIgnoreCase(competitor.homeAway)) {
                    homeTeam = team;
                    homeScore = competitor.score;
                } else {
                    awayTeam = team;
                    awayScore = competitor.score;
                }
            }

            if (homeTeam == null || awayTeam == null) {
                return;
            }

            Game game = new Game();
            game.espnId = event.id;
            game.homeTeam = homeTeam;
            game.awayTeam = awayTeam;

            // Parse date
            if (event.date != null) {
                game.gameDate = parseESPNDate(event.date);
            }

            // Set scores and completion status
            boolean completed = competition.status != null &&
                    competition.status.type != null &&
                    competition.status.type.completed;

            game.completed = completed;
            if (completed && homeScore != null && awayScore != null) {
                game.homeScore = Integer.parseInt(homeScore);
                game.awayScore = Integer.parseInt(awayScore);
            }

            game.persist();
            LOG.debugf("Added game: %s vs %s", awayTeam.name, homeTeam.name);

        } catch (Exception e) {
            LOG.warnf("Error processing game %s: %s", event.id, e.getMessage());
        }
    }

    private void updateGameIfNeeded(Game game, ESPNScoreboardResponse.ESPNEvent event) {
        if (game.completed) {
            return;
        }

        var competition = event.competitions.get(0);
        boolean nowCompleted = competition.status != null &&
                competition.status.type != null &&
                competition.status.type.completed;

        if (nowCompleted) {
            for (var competitor : competition.competitors) {
                if ("home".equalsIgnoreCase(competitor.homeAway) && competitor.score != null) {
                    game.homeScore = Integer.parseInt(competitor.score);
                } else if (competitor.score != null) {
                    game.awayScore = Integer.parseInt(competitor.score);
                }
            }
            game.completed = true;
            game.persist();
            LOG.infof("Updated completed game: %s vs %s", game.awayTeam.name, game.homeTeam.name);
        }
    }

    private LocalDateTime parseESPNDate(String dateStr) {
        try {
            // ESPN dates are typically in ISO format: 2024-09-05T00:20Z
            return LocalDateTime.parse(dateStr.replace("Z", ""),
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    @Transactional
    public void syncTeamRecordsFromESPN() {
        LOG.info("Syncing team records from ESPN API...");
        List<Team> teams = Team.listAll();
        for (Team team : teams) {
            try {
                var response = espnClient.getTeam(team.espnId);
                if (response != null && response.team != null && response.team.record != null) {
                    var record = response.team.record;
                    if (record.items != null && !record.items.isEmpty()) {
                        var totalRecord = record.items.get(0);
                        if (totalRecord.stats != null) {
                            for (var stat : totalRecord.stats) {
                                if ("wins".equals(stat.name)) {
                                    team.wins = (int) stat.value;
                                } else if ("losses".equals(stat.name)) {
                                    team.losses = (int) stat.value;
                                } else if ("pointsFor".equals(stat.name)) {
                                    team.pointsScored = (int) stat.value;
                                } else if ("pointsAgainst".equals(stat.name)) {
                                    team.pointsAllowed = (int) stat.value;
                                }
                            }
                        }
                    }
                    team.persist();
                    LOG.infof("Updated: %s (%d-%d)", team.name, team.wins, team.losses);
                }
            } catch (Exception e) {
                LOG.warnf("Error fetching record for %s: %s", team.name, e.getMessage());
            }
        }
        LOG.info("Team records synced from ESPN.");
    }

    @Transactional
    public void recalculateTeamStats() {
        LOG.info("Recalculating team statistics...");
        List<Team> teams = Team.listAll();
        for (Team team : teams) {
            team.wins = 0;
            team.losses = 0;
            team.pointsScored = 0;
            team.pointsAllowed = 0;
        }

        List<Game> completedGames = Game.findCompleted();
        for (Game game : completedGames) {
            if (game.homeTeam != null && game.awayTeam != null &&
                    game.homeScore != null && game.awayScore != null) {

                // Update home team
                game.homeTeam.pointsScored += game.homeScore;
                game.homeTeam.pointsAllowed += game.awayScore;
                if (game.homeScore > game.awayScore) {
                    game.homeTeam.wins++;
                } else {
                    game.homeTeam.losses++;
                }

                // Update away team
                game.awayTeam.pointsScored += game.awayScore;
                game.awayTeam.pointsAllowed += game.homeScore;
                if (game.awayScore > game.homeScore) {
                    game.awayTeam.wins++;
                } else {
                    game.awayTeam.losses++;
                }
            }
        }

        for (Team team : teams) {
            team.persist();
        }
        LOG.info("Team statistics recalculated.");
    }

    public void trainModelOnStartup() {
        try {
            List<Game> completedGames = Game.findCompleted();
            if (completedGames.size() >= 10) {
                LOG.info("Training model with " + completedGames.size() + " completed games...");
                modelTrainer.train(completedGames);
                LOG.info("Model trained successfully.");
            } else {
                LOG.warn("Not enough completed games to train model. Need at least 10.");
            }
        } catch (Exception e) {
            LOG.errorf("Error training model: %s", e.getMessage());
        }
    }

    public String getSeasonDateRange(int year) {
        // NFL season typically runs September through February
        return String.format("%d0901-%d0228", year, year + 1);
    }

    @Transactional
    public void clearAllGames() {
        long deleted = Game.deleteAll();
        LOG.infof("Cleared %d games from database", deleted);
    }

    public int loadSingleSeason(int year) {
        LOG.infof("Loading %d-%d season...", year, year + 1);
        int gamesBeforeLoad = (int) Game.count();

        // Load season week by week (ESPN API limits results for large date ranges)
        // NFL season: early September to early February (~24 weeks including playoffs)
        LocalDate startDate = LocalDate.of(year, 9, 1);
        LocalDate endDate = LocalDate.of(year + 1, 2, 15);

        LocalDate currentWeekStart = startDate;
        while (currentWeekStart.isBefore(endDate)) {
            LocalDate weekEnd = currentWeekStart.plusDays(6);
            if (weekEnd.isAfter(endDate)) {
                weekEnd = endDate;
            }

            String dateRange = String.format("%s-%s",
                    currentWeekStart.format(DateTimeFormatter.BASIC_ISO_DATE),
                    weekEnd.format(DateTimeFormatter.BASIC_ISO_DATE));

            try {
                loadGamesFromESPN(dateRange);
            } catch (Exception e) {
                LOG.warnf("Error loading week %s: %s", dateRange, e.getMessage());
            }

            currentWeekStart = currentWeekStart.plusDays(7);
        }

        int gamesLoaded = (int) Game.count() - gamesBeforeLoad;
        LOG.infof("Season %d-%d: loaded %d games", year, year + 1, gamesLoaded);
        return gamesLoaded;
    }

    public int loadHistoricalSeasons(int startYear, int endYear) {
        LOG.infof("Loading historical data from %d to %d seasons...", startYear, endYear);
        int totalGamesLoaded = 0;

        for (int year = startYear; year <= endYear; year++) {
            totalGamesLoaded += loadSingleSeason(year);
        }

        LOG.infof("Historical data load complete. Total new games: %d", totalGamesLoaded);
        return totalGamesLoaded;
    }

    @Transactional
    public int refreshUpcomingGames() {
        LOG.info("Refreshing upcoming games from ESPN...");

        // Delete all non-completed games
        long deleted = Game.delete("completed = false");
        LOG.infof("Deleted %d upcoming games", deleted);

        // Load games for today only (ESPN scoreboard returns all games for specified date)
        LocalDate today = LocalDate.now();
        String dateRange = today.format(DateTimeFormatter.BASIC_ISO_DATE);

        LOG.infof("Loading games for date: %s", dateRange);
        loadGamesForDate(dateRange);

        // Also load next week's games
        for (int i = 1; i <= 7; i++) {
            LocalDate futureDate = today.plusDays(i);
            String futureDateStr = futureDate.format(DateTimeFormatter.BASIC_ISO_DATE);
            loadGamesForDate(futureDateStr);
        }

        int upcomingCount = Game.findUpcoming().size();
        LOG.infof("Upcoming games loaded: %d", upcomingCount);
        return upcomingCount;
    }

    private void loadGamesForDate(String date) {
        try {
            ESPNScoreboardResponse response = espnClient.getScoreboard(date);
            if (response.events != null) {
                for (var event : response.events) {
                    // Only add games that haven't been played yet
                    if (event.competitions != null && !event.competitions.isEmpty()) {
                        var competition = event.competitions.get(0);
                        boolean completed = competition.status != null &&
                                competition.status.type != null &&
                                competition.status.type.completed;
                        if (!completed) {
                            processGame(event);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOG.warnf("Error loading games for date %s: %s", date, e.getMessage());
        }
    }

    // NFL Team Division Mapping (ESPN Team ID -> Conference, Division)
    private static final Map<String, String[]> TEAM_DIVISIONS = Map.ofEntries(
            // AFC East
            Map.entry("2", new String[]{"AFC", "East"}),   // Buffalo Bills
            Map.entry("15", new String[]{"AFC", "East"}),  // Miami Dolphins
            Map.entry("17", new String[]{"AFC", "East"}),  // New England Patriots
            Map.entry("20", new String[]{"AFC", "East"}),  // New York Jets
            // AFC North
            Map.entry("33", new String[]{"AFC", "North"}), // Baltimore Ravens
            Map.entry("4", new String[]{"AFC", "North"}),  // Cincinnati Bengals
            Map.entry("5", new String[]{"AFC", "North"}),  // Cleveland Browns
            Map.entry("23", new String[]{"AFC", "North"}), // Pittsburgh Steelers
            // AFC South
            Map.entry("34", new String[]{"AFC", "South"}), // Houston Texans
            Map.entry("11", new String[]{"AFC", "South"}), // Indianapolis Colts
            Map.entry("30", new String[]{"AFC", "South"}), // Jacksonville Jaguars
            Map.entry("10", new String[]{"AFC", "South"}), // Tennessee Titans
            // AFC West
            Map.entry("7", new String[]{"AFC", "West"}),   // Denver Broncos
            Map.entry("12", new String[]{"AFC", "West"}),  // Kansas City Chiefs
            Map.entry("13", new String[]{"AFC", "West"}),  // Las Vegas Raiders
            Map.entry("24", new String[]{"AFC", "West"}),  // Los Angeles Chargers
            // NFC East
            Map.entry("6", new String[]{"NFC", "East"}),   // Dallas Cowboys
            Map.entry("19", new String[]{"NFC", "East"}),  // New York Giants
            Map.entry("21", new String[]{"NFC", "East"}),  // Philadelphia Eagles
            Map.entry("28", new String[]{"NFC", "East"}),  // Washington Commanders
            // NFC North
            Map.entry("3", new String[]{"NFC", "North"}),  // Chicago Bears
            Map.entry("8", new String[]{"NFC", "North"}),  // Detroit Lions
            Map.entry("9", new String[]{"NFC", "North"}),  // Green Bay Packers
            Map.entry("16", new String[]{"NFC", "North"}), // Minnesota Vikings
            // NFC South
            Map.entry("1", new String[]{"NFC", "South"}),  // Atlanta Falcons
            Map.entry("29", new String[]{"NFC", "South"}), // Carolina Panthers
            Map.entry("18", new String[]{"NFC", "South"}), // New Orleans Saints
            Map.entry("27", new String[]{"NFC", "South"}), // Tampa Bay Buccaneers
            // NFC West
            Map.entry("22", new String[]{"NFC", "West"}),  // Arizona Cardinals
            Map.entry("14", new String[]{"NFC", "West"}),  // Los Angeles Rams
            Map.entry("25", new String[]{"NFC", "West"}),  // San Francisco 49ers
            Map.entry("26", new String[]{"NFC", "West"})   // Seattle Seahawks
    );

    @Transactional
    public void assignTeamDivisions() {
        LOG.info("Assigning conference and division data to teams...");
        List<Team> teams = Team.listAll();

        // Additional mapping by abbreviation for any IDs we might miss
        Map<String, String[]> TEAM_DIVISIONS_BY_ABBR = Map.ofEntries(
                Map.entry("BUF", new String[]{"AFC", "East"}),
                Map.entry("MIA", new String[]{"AFC", "East"}),
                Map.entry("NE", new String[]{"AFC", "East"}),
                Map.entry("NYJ", new String[]{"AFC", "East"}),
                Map.entry("BAL", new String[]{"AFC", "North"}),
                Map.entry("CIN", new String[]{"AFC", "North"}),
                Map.entry("CLE", new String[]{"AFC", "North"}),
                Map.entry("PIT", new String[]{"AFC", "North"}),
                Map.entry("HOU", new String[]{"AFC", "South"}),
                Map.entry("IND", new String[]{"AFC", "South"}),
                Map.entry("JAX", new String[]{"AFC", "South"}),
                Map.entry("TEN", new String[]{"AFC", "South"}),
                Map.entry("DEN", new String[]{"AFC", "West"}),
                Map.entry("KC", new String[]{"AFC", "West"}),
                Map.entry("LV", new String[]{"AFC", "West"}),
                Map.entry("LAC", new String[]{"AFC", "West"}),
                Map.entry("DAL", new String[]{"NFC", "East"}),
                Map.entry("NYG", new String[]{"NFC", "East"}),
                Map.entry("PHI", new String[]{"NFC", "East"}),
                Map.entry("WSH", new String[]{"NFC", "East"}),
                Map.entry("CHI", new String[]{"NFC", "North"}),
                Map.entry("DET", new String[]{"NFC", "North"}),
                Map.entry("GB", new String[]{"NFC", "North"}),
                Map.entry("MIN", new String[]{"NFC", "North"}),
                Map.entry("ATL", new String[]{"NFC", "South"}),
                Map.entry("CAR", new String[]{"NFC", "South"}),
                Map.entry("NO", new String[]{"NFC", "South"}),
                Map.entry("TB", new String[]{"NFC", "South"}),
                Map.entry("ARI", new String[]{"NFC", "West"}),
                Map.entry("LAR", new String[]{"NFC", "West"}),
                Map.entry("SF", new String[]{"NFC", "West"}),
                Map.entry("SEA", new String[]{"NFC", "West"})
        );

        for (Team team : teams) {
            String[] divInfo = TEAM_DIVISIONS.get(team.espnId);
            if (divInfo == null) {
                // Try by abbreviation
                divInfo = TEAM_DIVISIONS_BY_ABBR.get(team.abbreviation);
            }

            if (divInfo != null) {
                team.conference = divInfo[0];
                team.division = divInfo[1];
                team.persist();
                LOG.infof("Assigned %s to %s %s", team.abbreviation, team.conference, team.division);
            } else {
                LOG.warnf("No division mapping for team: %s (ESPN ID: %s, Abbr: %s)",
                        team.name, team.espnId, team.abbreviation);
            }
        }
        LOG.info("Team divisions assigned.");
    }
}

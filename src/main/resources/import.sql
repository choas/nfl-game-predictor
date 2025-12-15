-- NFL Teams (all 32 teams)
-- AFC East
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (1, '2', 'Buffalo Bills', 'BUF', 11, 3, 448, 294);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (2, '20', 'Miami Dolphins', 'MIA', 6, 8, 294, 336);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (3, '17', 'New England Patriots', 'NE', 3, 11, 224, 364);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (4, '20', 'New York Jets', 'NYJ', 4, 10, 252, 350);

-- AFC North
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (5, '33', 'Baltimore Ravens', 'BAL', 9, 5, 392, 294);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (6, '4', 'Cincinnati Bengals', 'CIN', 6, 8, 322, 364);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (7, '5', 'Cleveland Browns', 'CLE', 3, 11, 238, 392);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (8, '23', 'Pittsburgh Steelers', 'PIT', 10, 4, 336, 280);

-- AFC South
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (9, '34', 'Houston Texans', 'HOU', 9, 5, 378, 308);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (10, '11', 'Indianapolis Colts', 'IND', 6, 8, 308, 350);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (11, '30', 'Jacksonville Jaguars', 'JAX', 3, 11, 252, 392);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (12, '10', 'Tennessee Titans', 'TEN', 3, 11, 238, 378);

-- AFC West
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (13, '7', 'Denver Broncos', 'DEN', 9, 5, 350, 280);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (14, '12', 'Kansas City Chiefs', 'KC', 13, 1, 420, 266);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (15, '13', 'Las Vegas Raiders', 'LV', 2, 12, 224, 392);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (16, '24', 'Los Angeles Chargers', 'LAC', 9, 5, 364, 280);

-- NFC East
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (17, '6', 'Dallas Cowboys', 'DAL', 6, 8, 308, 350);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (18, '19', 'New York Giants', 'NYG', 2, 12, 210, 378);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (19, '21', 'Philadelphia Eagles', 'PHI', 12, 2, 406, 252);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (20, '28', 'Washington Commanders', 'WAS', 9, 5, 364, 294);

-- NFC North
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (21, '3', 'Chicago Bears', 'CHI', 4, 10, 266, 378);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (22, '8', 'Detroit Lions', 'DET', 12, 2, 462, 294);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (23, '9', 'Green Bay Packers', 'GB', 10, 4, 378, 294);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (24, '16', 'Minnesota Vikings', 'MIN', 12, 2, 434, 280);

-- NFC South
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (25, '1', 'Atlanta Falcons', 'ATL', 7, 7, 336, 350);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (26, '29', 'Carolina Panthers', 'CAR', 3, 11, 238, 392);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (27, '18', 'New Orleans Saints', 'NO', 5, 9, 280, 364);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (28, '27', 'Tampa Bay Buccaneers', 'TB', 8, 6, 350, 322);

-- NFC West
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (29, '22', 'Arizona Cardinals', 'ARI', 7, 7, 322, 336);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (30, '14', 'Los Angeles Rams', 'LAR', 8, 6, 350, 322);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (31, '25', 'San Francisco 49ers', 'SF', 6, 8, 308, 336);
INSERT INTO teams (id, espnId, name, abbreviation, wins, losses, pointsScored, pointsAllowed) VALUES (32, '26', 'Seattle Seahawks', 'SEA', 8, 6, 336, 322);

-- Completed Games (for training data) - 2024 Season Sample
-- Week 1
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (1, '401671789', 14, 5, '2024-09-05 20:20:00', 27, 20, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (2, '401671790', 19, 23, '2024-09-06 20:15:00', 34, 29, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (3, '401671791', 25, 8, '2024-09-08 13:00:00', 10, 21, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (4, '401671792', 1, 29, '2024-09-08 13:00:00', 34, 28, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (5, '401671793', 6, 3, '2024-09-08 13:00:00', 16, 10, true);

-- Week 2
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (6, '401671794', 1, 2, '2024-09-12 20:15:00', 31, 10, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (7, '401671795', 17, 27, '2024-09-15 13:00:00', 19, 44, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (8, '401671796', 22, 28, '2024-09-15 13:00:00', 20, 16, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (9, '401671797', 14, 6, '2024-09-15 16:25:00', 26, 25, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (10, '401671798', 24, 31, '2024-09-15 13:00:00', 23, 17, true);

-- Week 3
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (11, '401671799', 4, 3, '2024-09-19 20:15:00', 24, 3, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (12, '401671800', 5, 17, '2024-09-22 13:00:00', 28, 25, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (13, '401671801', 9, 24, '2024-09-22 13:00:00', 34, 7, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (14, '401671802', 23, 12, '2024-09-22 13:00:00', 30, 14, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (15, '401671803', 19, 27, '2024-09-22 13:00:00', 15, 12, true);

-- Week 4
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (16, '401671804', 17, 18, '2024-09-26 20:15:00', 20, 15, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (17, '401671805', 1, 5, '2024-09-29 20:20:00', 35, 10, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (18, '401671806', 22, 32, '2024-09-30 20:15:00', 42, 29, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (19, '401671807', 14, 16, '2024-09-29 16:25:00', 17, 10, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (20, '401671808', 24, 23, '2024-09-29 13:00:00', 31, 29, true);

-- Week 5-8 (more training data)
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (21, '401671809', 8, 17, '2024-10-06 16:25:00', 20, 17, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (22, '401671810', 19, 7, '2024-10-06 13:00:00', 20, 16, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (23, '401671811', 22, 24, '2024-10-06 20:20:00', 31, 29, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (24, '401671812', 14, 27, '2024-10-07 20:15:00', 26, 13, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (25, '401671813', 31, 29, '2024-10-06 16:05:00', 24, 23, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (26, '401671814', 22, 17, '2024-10-13 13:00:00', 47, 9, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (27, '401671815', 1, 4, '2024-10-14 20:15:00', 23, 20, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (28, '401671816', 5, 20, '2024-10-13 13:00:00', 30, 23, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (29, '401671817', 8, 15, '2024-10-13 13:00:00', 32, 13, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (30, '401671818', 9, 3, '2024-10-13 13:00:00', 41, 21, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (31, '401671819', 14, 31, '2024-10-20 16:25:00', 28, 18, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (32, '401671820', 24, 22, '2024-10-20 13:00:00', 29, 31, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (33, '401671821', 19, 18, '2024-10-20 13:00:00', 28, 3, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (34, '401671822', 1, 12, '2024-10-20 13:00:00', 34, 10, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (35, '401671823', 13, 27, '2024-10-17 20:15:00', 33, 10, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (36, '401671824', 5, 7, '2024-10-27 13:00:00', 29, 24, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (37, '401671825', 22, 12, '2024-10-27 13:00:00', 52, 14, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (38, '401671826', 23, 11, '2024-10-27 13:00:00', 30, 20, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (39, '401671827', 14, 15, '2024-10-27 16:25:00', 27, 20, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (40, '401671828', 24, 10, '2024-10-27 13:00:00', 21, 13, true);

-- Week 9-12 (more recent games)
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (41, '401671829', 9, 4, '2024-10-31 20:15:00', 21, 13, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (42, '401671830', 14, 28, '2024-11-04 20:15:00', 30, 24, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (43, '401671831', 22, 23, '2024-11-03 16:25:00', 24, 14, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (44, '401671832', 1, 2, '2024-11-03 13:00:00', 30, 27, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (45, '401671833', 19, 11, '2024-11-03 16:25:00', 37, 17, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (46, '401671834', 5, 6, '2024-11-07 20:15:00', 35, 34, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (47, '401671835', 22, 9, '2024-11-10 20:20:00', 26, 23, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (48, '401671836', 8, 20, '2024-11-10 13:00:00', 28, 27, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (49, '401671837', 14, 13, '2024-11-10 13:00:00', 16, 14, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (50, '401671838', 24, 11, '2024-11-10 13:00:00', 21, 13, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (51, '401671839', 19, 20, '2024-11-14 20:15:00', 26, 18, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (52, '401671840', 1, 14, '2024-11-17 16:25:00', 30, 21, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (53, '401671841', 22, 11, '2024-11-17 13:00:00', 24, 6, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (54, '401671842', 16, 6, '2024-11-17 16:05:00', 34, 27, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (55, '401671843', 23, 21, '2024-11-17 13:00:00', 20, 19, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (56, '401671844', 8, 7, '2024-11-21 20:15:00', 27, 14, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (57, '401671845', 17, 20, '2024-11-24 16:25:00', 20, 34, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (58, '401671846', 24, 21, '2024-11-24 13:00:00', 30, 27, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (59, '401671847', 22, 10, '2024-11-24 13:00:00', 24, 6, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (60, '401671848', 19, 30, '2024-11-24 20:20:00', 37, 20, true);

-- Week 13-14 (recent completed)
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (61, '401671849', 17, 18, '2024-11-28 16:30:00', 27, 20, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (62, '401671850', 22, 21, '2024-11-28 12:30:00', 23, 20, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (63, '401671851', 23, 2, '2024-11-28 20:20:00', 30, 17, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (64, '401671852', 14, 15, '2024-11-29 15:00:00', 19, 17, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (65, '401671853', 5, 19, '2024-12-01 16:25:00', 24, 19, true);

INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (66, '401671854', 1, 31, '2024-12-01 20:20:00', 35, 10, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (67, '401671855', 8, 6, '2024-12-01 13:00:00', 44, 38, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (68, '401671856', 24, 29, '2024-12-01 13:00:00', 23, 22, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (69, '401671857', 16, 25, '2024-12-01 16:05:00', 17, 13, true);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (70, '401671858', 9, 11, '2024-12-01 13:00:00', 23, 20, true);

-- Week 15 (Upcoming games for predictions)
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (71, '401671859', 30, 1, '2024-12-15 16:25:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (72, '401671860', 8, 19, '2024-12-15 16:25:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (73, '401671861', 22, 1, '2024-12-15 16:25:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (74, '401671862', 14, 7, '2024-12-15 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (75, '401671863', 24, 21, '2024-12-16 20:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (76, '401671864', 25, 18, '2024-12-15 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (77, '401671865', 6, 12, '2024-12-15 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (78, '401671866', 28, 16, '2024-12-15 13:00:00', null, null, false);

-- Week 16 (More future games)
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (79, '401671867', 14, 9, '2024-12-21 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (80, '401671868', 19, 20, '2024-12-22 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (81, '401671869', 22, 21, '2024-12-22 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (82, '401671870', 5, 8, '2024-12-21 16:30:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (83, '401671871', 24, 32, '2024-12-22 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (84, '401671872', 13, 6, '2024-12-21 16:05:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (85, '401671873', 1, 3, '2024-12-22 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (86, '401671874', 23, 27, '2024-12-23 20:15:00', null, null, false);

-- Week 17 (Christmas games and beyond)
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (87, '401671875', 14, 8, '2024-12-25 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (88, '401671876', 5, 9, '2024-12-25 16:30:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (89, '401671877', 22, 31, '2024-12-29 13:00:00', null, null, false);
INSERT INTO games (id, espnId, homeTeam_id, awayTeam_id, gameDate, homeScore, awayScore, completed) VALUES (90, '401671878', 24, 23, '2024-12-29 13:00:00', null, null, false);

-- Note: Sequence values are automatically managed by Hibernate

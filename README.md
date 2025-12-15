# NFL Game Predictor

An ML-powered NFL game prediction application built with Java 21, Quarkus, and Tribuo. Features multiple machine learning models, live ESPN data integration, and playoff bracket simulation.

## Attribution

This project is based on the tutorial ["Build an NFL Game Outcome Predictor with Java 21, Quarkus, and Tribuo"](https://www.the-main-thread.com/p/nfl-game-prediction-java-quarkus-tribuo-tutorial) by [Markus Eisele](https://github.com/myfear).

Original source code: https://github.com/myfear/ejq_substack_articles/tree/main/nfl-game-predictor

## Enhancements Over Original

This version includes significant enhancements:

- **Multi-Model ML**: Logistic Regression, Random Forest, and XGBoost (when available)
- **Live ESPN Integration**: Real-time team records, game schedules, and results via ESPN API
- **Extended Features**: Head-to-head records, recent form (last 5 games), point differential
- **Playoff Predictions**: Full bracket simulation with Super Bowl winner prediction
- **Enhanced UI**: Multi-model prediction display with per-model accuracy indicators
- **Persistent Storage**: H2 file-based database (no Docker required)
- **Historical Data**: Load 10+ years of NFL game data for training

## Features

### Prediction Models
- **Logistic Regression**: Fast, interpretable baseline model
- **Random Forest**: Ensemble model with 100 trees for robust predictions
- **XGBoost**: Gradient boosting (platform-dependent, may not be available on all systems)
- **Consensus**: Weighted average of all available models

### Pages
- `/upcoming-games` - View upcoming games with AI predictions from all models
- `/results` - Past game results with prediction accuracy (✓/✗) per model
- `/playoffs` - Playoff bracket simulation and Super Bowl prediction

### Training Features
- Team win percentage (home/away)
- Points scored/allowed averages
- Home field advantage
- Head-to-head historical record
- Recent form (last 5 games)
- Point differential

## Requirements

- Java 21+
- Maven 3.8+

No Docker required - uses embedded H2 database.

## Running the Application

```bash
# Development mode with live reload
./mvnw quarkus:dev

# Access the application
open http://localhost:8080/upcoming-games
```

## Initial Setup

After starting the application, load data from ESPN:

```bash
# 1. Load teams
curl http://localhost:8080/api/admin/load/teams

# 2. Assign conference/division data
curl http://localhost:8080/api/admin/assign-divisions

# 3. Load historical seasons (for training)
curl "http://localhost:8080/api/admin/load/historical?startYear=2020&endYear=2024"

# 4. Sync current team records
curl http://localhost:8080/api/admin/sync-records

# 5. Train all models
curl http://localhost:8080/api/admin/model/train

# 6. Load upcoming games
curl http://localhost:8080/api/admin/refresh-games

# 7. Backfill predictions for completed games
curl http://localhost:8080/api/admin/backfill-predictions
```

## API Endpoints

| Endpoint | Description |
|----------|-------------|
| `GET /api/admin/load/teams` | Load teams from ESPN |
| `GET /api/admin/assign-divisions` | Assign conference/division to teams |
| `GET /api/admin/sync-records` | Sync current season records from ESPN |
| `GET /api/admin/load/historical` | Load historical seasons |
| `GET /api/admin/model/train` | Train all ML models |
| `GET /api/admin/refresh-games` | Load upcoming games from ESPN |
| `GET /api/admin/backfill-predictions` | Add predictions to completed games |
| `GET /api/admin/model/status` | Check model and data status |

## Tech Stack

- **Framework**: Quarkus 3.x
- **ML Library**: Tribuo 4.3.2
- **Database**: H2 (file-based persistence)
- **Template Engine**: Qute
- **Data Source**: ESPN public API

## Building for Production

```bash
# Build uber-jar
./mvnw package -Dquarkus.package.jar.type=uber-jar

# Run
java -jar target/nfl-game-predictor-1.0.0-SNAPSHOT-runner.jar
```

## License

Apache License 2.0 - See [LICENSE](LICENSE) file.

## Acknowledgments

- [Markus Eisele](https://github.com/myfear) for the original tutorial and codebase
- [Tribuo](https://tribuo.org/) for the ML library
- [Quarkus](https://quarkus.io/) for the framework
- ESPN for the public API

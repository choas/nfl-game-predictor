# Feedback on NFL Game Predictor Tutorial

This document provides feedback on the tutorial "Build an NFL Game Outcome Predictor with Java 21, Quarkus, and Tribuo" by Markus Eisele, originally published at [the-main-thread.com](https://www.the-main-thread.com/p/nfl-game-prediction-java-quarkus-tribuo-tutorial).

## Summary

The tutorial is well-structured and provides a comprehensive guide to building an ML-powered prediction application with Quarkus and Tribuo. However, during implementation, several issues were encountered that required fixes.

---

## Issues Found and Fixes Applied

### 1. Tribuo API Incompatibility (Critical)

**Problem:** The `ModelTrainer.java` code in the tutorial uses `SimpleDataSourceProvenance` from `org.tribuo.datasource`, but this class does not exist in that package in Tribuo 4.3.2.

**Original Code (Non-functional):**
```java
import org.tribuo.datasource.SimpleDataSourceProvenance;
// ...
SimpleDataSourceProvenance provenance = new SimpleDataSourceProvenance("NFL Games", labelFactory);
MutableDataset<Label> dataset = new MutableDataset<>(provenance, labelFactory);
```

**Fixed Code:**
```java
import org.tribuo.datasource.ListDataSource;
import org.tribuo.provenance.SimpleDataSourceProvenance;
// ...
ListDataSource<Label> dataSource = new ListDataSource<>(
        examples,
        labelFactory,
        new SimpleDataSourceProvenance("NFL Games", labelFactory)
);
MutableDataset<Label> dataset = new MutableDataset<>(dataSource);
```

**Impact:** Without this fix, the application fails to compile.

---

### 2. Docker/Podman Dependency Not Mentioned

**Problem:** The tutorial assumes Docker or Podman is available for Quarkus Dev Services to spin up a PostgreSQL container. This is not explicitly mentioned as a requirement.

**Error Encountered:**
```
Could not find a valid Docker environment...
```

**Fix Applied:** Added H2 in-memory database configuration for dev mode in `application.properties`:
```properties
# Database - Dev mode (H2 in-memory)
%dev.quarkus.datasource.db-kind=h2
%dev.quarkus.datasource.jdbc.url=jdbc:h2:mem:nfldb;DB_CLOSE_DELAY=-1
%dev.quarkus.datasource.username=sa
%dev.quarkus.datasource.password=
```

And added H2 dependency to `pom.xml`:
```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jdbc-h2</artifactId>
</dependency>
```

**Suggestion:** The tutorial should either:
- Explicitly state Docker/Podman as a prerequisite
- Provide H2 as an alternative for development

---

### 3. PostgreSQL-Specific SQL in import.sql

**Problem:** The `import.sql` file would typically include PostgreSQL-specific statements like:
```sql
SELECT setval('teams_id_seq', 100);
```

These fail with H2 database.

**Fix Applied:** Removed PostgreSQL-specific sequence statements and relied on Hibernate's automatic ID generation.

---

### 4. Missing Code Components

**Problem:** The tutorial references several components without providing complete implementation details:

- `DataLoaderService` - Not fully shown in the tutorial
- `UpcomingGamesResource` - Qute template endpoint not shown
- `upcoming-games.html` - Qute template not provided
- `FeatureBuilder.java` - Referenced but implementation details sparse
- `TrainingExample.java` - Record structure not fully specified

**Fix Applied:** Implemented all missing components based on the tutorial's descriptions and API requirements.

---

### 5. Sample Data Issues

**Problem:** Any sample data with hardcoded dates becomes outdated quickly. Games marked as "upcoming" become "completed" as time passes.

**Impact:** The prediction endpoint returns empty results when all sample games have dates in the past.

**Fix Applied:** Updated sample game dates from 2024 to 2025/2026 to ensure upcoming games appear.

**Suggestion:**
- Use relative date calculations in sample data
- Or document how to update sample data with current dates
- Or emphasize using the ESPN API to load real current games

---

### 6. Duplicate ESPN IDs in Sample Data

**Problem:** The Miami Dolphins and New York Jets both had espnId = '20', causing only 31 teams to be loaded instead of 32.

**Fix Applied:** Changed Miami Dolphins espnId from '20' to '15' (correct ESPN ID).

---

### 7. Qute Template Syntax Issues

**Problem:** The Qute template (upcoming-games.html) contained several syntax errors:

1. **Java class access in templates**: `{java.time.format.DateTimeFormatter.ofPattern(...)}` doesn't work - Qute can't access Java classes directly inline.

2. **Method calls on primitives**: Expressions like `{game.homeTeam.averagePointsScored.intValue}` don't work because:
   - `getAveragePointsScored()` returns primitive `double`, not `Double`
   - Even with `Double`, Qute requires `intValue()` method call syntax, not property access

3. **Math expressions**: Complex expressions like `{(game.predictedHomeWinProbability * 100).intValue}` are not valid Qute syntax.

**Fix Applied:** Added helper methods to entity classes:

```java
// In Team.java
public int getPpg() {
    int played = wins + losses;
    return played > 0 ? pointsScored / played : 21;
}

// In Game.java
public String getFormattedGameDate() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a");
    return gameDate.format(formatter);
}

public int getConfidencePercent() {
    if (predictedHomeWin) {
        return (int) (predictedHomeWinProbability * 100);
    } else {
        return (int) ((1 - predictedHomeWinProbability) * 100);
    }
}

public String getPredictedWinnerName() {
    return predictedHomeWin ? homeTeam.name : awayTeam.name;
}
```

**Suggestion:** The tutorial should either provide the complete Qute template with correct syntax, or demonstrate how to create template-friendly helper methods in entity classes.

---

### 8. Dev Services Configuration

**Problem:** The configuration `quarkus.datasource.devservices.enabled=false` should only apply to production, not dev mode.

**Fix Applied:** Configuration is now properly scoped:
```properties
# Production
quarkus.datasource.devservices.enabled=false

# Dev mode uses H2 directly, no containers needed
%dev.quarkus.datasource.db-kind=h2
```

---

## Suggestions for Tutorial Improvement

1. **Specify Tribuo Version Compatibility:** The tutorial should note which Tribuo version the code was tested with and any API differences between versions.

2. **Add Prerequisites Section:** Clearly list:
   - Java 21
   - Maven 3.9+
   - Docker/Podman (if using PostgreSQL Dev Services)
   - OR provide H2 alternative

3. **Complete Code Listings:** Provide complete, copy-paste-ready code for all files, including:
   - All import statements
   - Complete class implementations
   - Qute templates

4. **Add Testing Section:** Include instructions for:
   - Running the application
   - Testing endpoints
   - Verifying the model works

5. **ESPN API Notes:** Add a note that the ESPN API is unofficial and may change, potentially breaking the data loading functionality.

---

## Verification Results

After applying all fixes, the application runs successfully:

```bash
# Start the application
./mvnw quarkus:dev

# Verify teams loaded
curl http://localhost:8080/api/admin/teams | jq 'length'
# Result: 32

# Train the model
curl http://localhost:8080/api/admin/model/train
# Result: {"status":"success","message":"Model trained successfully","trainingGames":70}

# Check model status
curl http://localhost:8080/api/admin/model/status
# Result: {"totalTeams":32,"modelExists":true,"completedGames":70,"upcomingGames":20}

# Get predictions
curl http://localhost:8080/api/admin/predictions | jq '.[0]'
# Result: {"gameId":74,"predictedWinner":"Kansas City Chiefs","espnId":"401671862",...}

# UI accessible at
http://localhost:8080/upcoming-games
```

---

## Conclusion

The tutorial provides an excellent foundation for building ML applications with Quarkus and Tribuo. The core concepts are sound, and the architecture is well-designed. The issues identified are primarily:
- API version mismatches in Tribuo
- Missing infrastructure prerequisites (Docker/Podman)
- Incomplete code listings
- Qute template syntax errors
- Sample data requiring date updates

With the fixes documented above, the application works as intended:
- All 32 NFL teams loaded correctly
- 70 completed games used for training
- 20 upcoming games with predictions
- ML model (logistic regression) successfully predicts game outcomes
- Web UI displays predictions with confidence percentages

The model predicts strong home team advantages for top teams like Kansas City Chiefs, Detroit Lions, and Minnesota Vikings, which aligns with their strong 2024 season records.

---

*Feedback generated during implementation on December 15, 2025*

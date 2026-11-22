# GymSync

Java Swing desktop app for a gym: members, trainers and an admin. SDA semester project.

## Requirements
- JDK 17 or newer
- Maven 3.9+ (or the Maven built into Eclipse / IntelliJ)

## Run
```
mvn compile                 # build
mvn test                    # run tests
mvn exec:java               # run the app (main class com.gymsync.App)
mvn package                 # build target/gymsync.jar
java -jar target/gymsync.jar
```

## Data
- Database: `data/gymsync.db` (SQLite, created on first run). Delete it to reset the demo data.
- Report exports go to `exports/`.

## Docs
- `docs/prd.md` (requirements), `docs/architecture.md` (design and how it maps to code), `docs/plan.md` (build phases), `docs/memory.md` (project rules)

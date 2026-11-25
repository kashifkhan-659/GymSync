# 01 - Overview

## Project

| | |
|---|---|
| Name | **GymSync** — a gym management information system (desktop application) |
| Course | Software Design and Analysis (SDA), Semester 3, FAST-NUCES |
| Team | Huzaifa Raheem (i250574), Kashif Khan (i250812), Section F |
| Repository | git, branch `master`, 11 commits (see `08-project-stats-and-history.md`) |

**Purpose.** GymSync tracks gym members, their memberships, fitness goals, workouts and meals, and supports trainers (plans, feedback) and the front-desk administrator (attendance, trainer assignment, memberships, timetable, reports). It implements the 12 use cases of the D3/D4/D5 deliverables (`docs/prd.md` §4).

## Users and roles

| Role | Logs in | Use cases | Home screen (`src/main/java/com/gymsync/ui/...`) |
|---|---|---|---|
| Member | yes | UC-01 Register and Purchase Membership, UC-02 Set Fitness Goal, UC-03 Log Workout, UC-04 Log Meals, UC-05 View Member Progress, own inbox | `member/MemberHome.java` |
| Trainer | yes | UC-06 Assign Workout and Nutrition Plan, UC-07 Send Feedback, UC-05 (1a) progress of assigned members, own inbox | `trainer/TrainerHome.java` |
| Admin (front desk) | yes | UC-08 Assign Trainer, UC-09 Manage Memberships, UC-10 Manage Schedules, UC-11 Generate Reports, UC-12 Record Attendance | `admin/AdminHome.java` |
| Payment Gateway | external, simulated | approves/declines payments and refunds | `bl/service/PaymentGatewayAdapter.java` |
| Notification Service | external, simulated | delivers messages to the in-app inbox | `bl/service/NotificationAdapter.java` |

A new user reaches UC-01 from the login screen ("Register as new member"); every other use case needs a login. The home screen is chosen from a map keyed by `User.getRole()` (`ui/MainFrame.java`).

## Tech stack (exact versions from `pom.xml`)

| Part | Technology | Version |
|---|---|---|
| Language | Java | source/target **17** (`maven.compiler.release` = 17). Built and tested with OpenJDK 25.0.5 (Temurin); the jar's classes are Java 17 bytecode (class file major version 61, checked with `javap`). |
| UI | Swing (part of the JDK) + FlatLaf look-and-feel | `com.formdev:flatlaf` **3.8** |
| Database | SQLite through JDBC | `org.xerial:sqlite-jdbc` **3.54.1.0** (database file `data/gymsync.db`) |
| Tests | JUnit 5 platform (Jupiter API) | `org.junit.jupiter:junit-jupiter` **6.1.3** |
| Build | Maven | project built with Apache Maven **3.9.16**; plugins: maven-compiler-plugin 3.16.0, maven-surefire-plugin 3.6.1, exec-maven-plugin 3.7.0, maven-shade-plugin 3.6.2 |

No other libraries are used (no Spring, Hibernate, JavaFX, Lombok or chart library). Charts are drawn by a custom Swing panel (`ui/BarChartPanel.java`).

## Technology choices and why

| Choice | Why (sources: `docs/architecture.md` §1, decision log in `docs/memory.md`) |
|---|---|
| **Swing** instead of JavaFX | Ships with the JDK, so no extra SDK or module-path setup. FlatLaf gives a modern look with one jar. |
| **SQLite** instead of a database server (the proposal mentioned Oracle) | No server, no installation, no accounts: one file. It is still JDBC and SQL. In D5 the database is hidden behind the registry classes, so the design does not change. |
| **Maven** | Downloads the two libraries and opens in Eclipse, IntelliJ or VS Code. |
| **JUnit 5** | Unit tests for the domain rules and one flow test per use case. |

The team reports that the instructor approved Swing and SQLite in class comments (this approval is not recorded in the repository).

## Folder tree (2 levels; `target/`, `data/`, `exports/` and `.git/` left out)

```
CLAUDE.md
deliverables/
    Deliverable 4/
    Deliverable 5/
    i250574_i250812_F.docx.pdf
    I250812_I250574_F (1).pdf
docs/
    architecture.md
    consistency-report.md
    memory.md
    plan.md
    prd.md
    report-material/          (this folder)
    report-material.zip
pom.xml
README.md
src/
    main/
    test/
tools/
    consistency.py
```

Source code lives under `src/main/java/com/gymsync/` (packages below); tests under `src/test/java/com/gymsync/`; the database schema in `src/main/resources/schema.sql`. Not in the tree because git ignores them: `target/` (build output), `data/gymsync.db` (database), `exports/` (report exports). `deliverables/Deliverable 4/files/*.java` (`Employee`, `Faculty`, `ResearchAssistant`, `Staff`, `Main`) sit in the Deliverable 4 folder and are not part of GymSync.

## Packages (one-line description from each `package-info.java`)

- `com.gymsync` — GymSync: the layers are ui, bl (business logic) and db; app holds the entry point and wires them.
- `com.gymsync.app` — Composition root: App starts the program, AppContext builds the layers and the controllers, Session holds the logged-in user.
- `com.gymsync.bl` — Business logic layer: controllers, domain, registries and services.
- `com.gymsync.bl.controller` — Business logic: one GRASP controller per use case; one public method per SSD event.
- `com.gymsync.bl.domain` — Business logic: the domain classes of the D5 class diagram (Information Experts, Creators).
- `com.gymsync.bl.domain.report` — Business logic: Report and its five subclasses (template method, static factory).
- `com.gymsync.bl.registry` — Business logic: Pure Fabrication registries that hold the domain objects and load/save them.
- `com.gymsync.bl.service` — Business logic: the external-system interfaces and their simulated adapters.
- `com.gymsync.db` — Data layer: SQLite database, one store per registry, and the demo-data seeder.
- `com.gymsync.ui` — UI layer (Swing): talks only to controllers and reads the domain objects they return.
- `com.gymsync.ui.admin` — UI layer: the admin screens (UC-08 to UC-12).
- `com.gymsync.ui.common` — UI layer: screens shared by all roles (inbox).
- `com.gymsync.ui.member` — UI layer: the member screens (UC-01 to UC-05).
- `com.gymsync.ui.trainer` — UI layer: the trainer screens (UC-06, UC-07, UC-05 1a).

## Build, run, reset

Requirements: JDK 17 or newer, Maven 3.9+ (or the Maven inside IntelliJ / Eclipse / VS Code).

```
mvn compile                    # build
mvn test                       # run the 104 tests
mvn exec:java                  # run the app (main class com.gymsync.app.App)
mvn package                    # builds target/gymsync.jar (runnable fat jar) and target/gymsync-1.0.0.jar (plain)
java -jar target/gymsync.jar   # run the jar; only Java 17+ needed
```

- On first start the app creates `data/gymsync.db` and fills it with demo data (`db/Seeder.java`, only when the `members` table is empty).
- **Reset the demo data:** close the app and delete `data/gymsync.db`.
- Exported reports are written to `exports/` (relative to the folder the app is started from).
- Older database files keep working: `db/Database.java` adds the `notifications.is_read` column if it is missing.

## Demo accounts (seeded)

| ID | Role | Email | Password | Seeded state |
|---|---|---|---|---|
| 1 | Admin | admin@gymsync.pk | admin123 | access level FULL |
| 2 | Trainer | ali.trainer@gymsync.pk | trainer123 | Strength, ACTIVE, max 25 members; assigned members Ahmed and Ayesha |
| 3 | Trainer | sana.trainer@gymsync.pk | trainer123 | Cardio, ACTIVE; assigned member Bilal |
| 4 | Trainer | omar.trainer@gymsync.pk | trainer123 | Yoga, **ON_LEAVE** (refused at the front desk and in schedules) |
| 5 | Member | ahmed@gymsync.pk | member123 | Quarterly membership ACTIVE; 6 weeks of history; active goal and plan |
| 6 | Member | ayesha@gymsync.pk | member123 | Monthly membership **FROZEN** for one month |
| 7 | Member | bilal@gymsync.pk | member123 | Monthly membership **EXPIRED** |

IDs 1-7 hold on a fresh database (verified by a script). Passwords are stored as salted SHA-256 hashes (`bl/domain/User.java`).

## Seeded demo data (from `db/Seeder.java`; dates are relative to the day the database is created)

| Data | Content |
|---|---|
| Membership plans | Monthly (1 month, Rs 4,000), Quarterly (3 months, Rs 11,000), Yearly (12 months, Rs 40,000) |
| Exercises | 20 (e.g. Bench Press, Squat, Deadlift, Treadmill Run, Yoga Flow); types STRENGTH, CORE, CARDIO, FLEXIBILITY |
| Foods | 30, per serving, including local foods (Roti, Paratha, Daal, Chicken Karahi, Chicken Biryani, Chana, Lassi, Chai, Nihari, Haleem, ...) |
| Gym areas | Main Floor (capacity 40), Cardio Zone (25), Studio A (20) |
| Ahmed | Quarterly membership started 6 weeks earlier, paid by CARD (receipt TX-100001); assigned to Ali; weekly weights 88 → 85 kg; active goal WEIGHT_LOSS 88 → 80 kg (target 10 weeks ahead); plan BOTH by Ali (9 exercises over 3 days, 2,200 kcal, protein 150 g, carbs 230 g, fat 70 g); workouts every Mon/Wed/Fri for 6 weeks with a gym visit 18:00-19:15; breakfast, lunch and dinner every day; one feedback from Ali |
| Ayesha | Monthly membership started 10 days earlier (CASH), frozen from the first start for one month; assigned to Ali; visits every second day in the last 10 days |
| Bilal | Monthly membership started 3 months earlier (now EXPIRED); assigned to Sana; a few visits 2-3 months ago |
| Trainers' visits | Ali 08:00-14:00 and Sana 15:00-21:00 on every day except Sunday for 6 weeks; nobody is checked in "today" |
| Timetable (current week) | Ali SHIFT Main Floor 08:00-14:00 Mon-Sat; Sana CLASS Cardio Zone 18:00-19:00 Mon/Wed/Fri; Ali SESSION Studio A 17:00-18:00 Tue/Thu/Sat |
| Notifications | 2: Ahmed (Ali's feedback), Ayesha (membership frozen until ...) |

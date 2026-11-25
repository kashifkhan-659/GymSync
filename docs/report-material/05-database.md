# 05 - Database

Paths are relative to `src/main/java/com/gymsync/` unless they start with `src/`.

## Why SQLite

- No database server, no installation and no user accounts: the whole database is one file, `data/gymsync.db`, created on first start.
- Still standard JDBC and SQL (driver `org.xerial:sqlite-jdbc` 3.54.1.0), so the code would look the same with another SQL database.
- In the D5 design the database is hidden behind the registry classes ("Database access is placed behind the registry classes. It is not drawn."), so choosing SQLite does not change the class or sequence diagrams.
- The team reports that the instructor approved SQLite (and Swing) in class comments; the proposal had mentioned Oracle.

## Schema

The schema file is `src/main/resources/schema.sql`. `db/Database.java` runs it at every start-up; every table is `CREATE TABLE IF NOT EXISTS`, so existing data is kept. Dates and times are stored as ISO text (`2026-11-25`, `2026-11-25T18:00`). 24 tables:

```sql
-- GymSync schema (architecture.md §6). Dates and times are ISO text.
-- Foreign keys are declared for documentation; PRAGMA foreign_keys stays off (snapshot saves rewrite tables).

CREATE TABLE IF NOT EXISTS members (
    id INTEGER PRIMARY KEY, name TEXT, email TEXT, phone TEXT, password_hash TEXT, photo_path TEXT,
    date_of_birth TEXT);

CREATE TABLE IF NOT EXISTS trainers (
    id INTEGER PRIMARY KEY, name TEXT, email TEXT, phone TEXT, password_hash TEXT, photo_path TEXT,
    specialty TEXT, max_members INTEGER, status TEXT);

CREATE TABLE IF NOT EXISTS admins (
    id INTEGER PRIMARY KEY, name TEXT, email TEXT, phone TEXT, password_hash TEXT, photo_path TEXT,
    access_level TEXT);

CREATE TABLE IF NOT EXISTS membership_plans (
    id INTEGER PRIMARY KEY, plan_name TEXT, duration_months INTEGER, price REAL);

CREATE TABLE IF NOT EXISTS memberships (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), plan_id INTEGER REFERENCES membership_plans(id),
    start_date TEXT, end_date TEXT, status TEXT, frozen_until TEXT);

CREATE TABLE IF NOT EXISTS payments (
    id INTEGER PRIMARY KEY, membership_id INTEGER REFERENCES memberships(id), amount REAL, method TEXT,
    payment_date TEXT, status TEXT, transaction_id TEXT);

CREATE TABLE IF NOT EXISTS refunds (
    id INTEGER PRIMARY KEY, payment_id INTEGER REFERENCES payments(id), amount REAL, refund_date TEXT, status TEXT);

CREATE TABLE IF NOT EXISTS fitness_goals (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), goal_type TEXT, start_value REAL,
    target_value REAL, target_date TEXT, status TEXT, created_on TEXT, flagged INTEGER);

CREATE TABLE IF NOT EXISTS body_measurements (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), date TEXT, weight REAL);

CREATE TABLE IF NOT EXISTS exercises (
    id INTEGER PRIMARY KEY, name TEXT, type TEXT);

CREATE TABLE IF NOT EXISTS workout_logs (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), date TEXT, notes TEXT, total_volume REAL,
    calories_burned REAL, status TEXT);

CREATE TABLE IF NOT EXISTS workout_entries (
    workout_id INTEGER REFERENCES workout_logs(id), exercise_id INTEGER REFERENCES exercises(id), sets INTEGER,
    reps INTEGER, weight REAL, duration INTEGER, distance REAL);

CREATE TABLE IF NOT EXISTS foods (
    id INTEGER PRIMARY KEY, name TEXT, serving_size TEXT, calories REAL, protein REAL, carbs REAL, fat REAL);

CREATE TABLE IF NOT EXISTS meal_logs (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), date TEXT, meal_type TEXT, status TEXT);

CREATE TABLE IF NOT EXISTS meal_items (
    meal_id INTEGER REFERENCES meal_logs(id), food_id INTEGER REFERENCES foods(id), portion_size REAL);

CREATE TABLE IF NOT EXISTS trainer_assignments (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), trainer_id INTEGER REFERENCES trainers(id),
    start_date TEXT, end_date TEXT, reason TEXT);

CREATE TABLE IF NOT EXISTS training_plans (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), trainer_id INTEGER REFERENCES trainers(id),
    plan_type TEXT, start_date TEXT, end_date TEXT, status TEXT,
    daily_calorie_target REAL, protein_target REAL, carbs_target REAL, fat_target REAL);

CREATE TABLE IF NOT EXISTS plan_exercises (
    plan_id INTEGER REFERENCES training_plans(id), exercise_id INTEGER REFERENCES exercises(id), day_number INTEGER,
    sets INTEGER, reps INTEGER, rest_seconds INTEGER);

CREATE TABLE IF NOT EXISTS feedback (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), trainer_id INTEGER REFERENCES trainers(id),
    topic TEXT, feedback_type TEXT, message TEXT, sent_time TEXT, reply TEXT);

CREATE TABLE IF NOT EXISTS reports (
    id INTEGER PRIMARY KEY, admin_id INTEGER REFERENCES admins(id), report_type TEXT, start_date TEXT, end_date TEXT,
    plan_id INTEGER, trainer_id INTEGER, member_group TEXT, generated_on TEXT);

CREATE TABLE IF NOT EXISTS gym_areas (
    id INTEGER PRIMARY KEY, area_name TEXT, capacity INTEGER);

CREATE TABLE IF NOT EXISTS schedule_entries (
    id INTEGER PRIMARY KEY, area_id INTEGER REFERENCES gym_areas(id), trainer_id INTEGER NULL REFERENCES trainers(id),
    entry_type TEXT, date TEXT, start_time TEXT, end_time TEXT, capacity INTEGER, status TEXT);

CREATE TABLE IF NOT EXISTS attendance_records (
    id INTEGER PRIMARY KEY, user_id INTEGER, check_in_time TEXT, check_out_time TEXT NULL, visit_duration INTEGER);

CREATE TABLE IF NOT EXISTS notifications (
    id INTEGER PRIMARY KEY, user_id INTEGER, message TEXT, channel TEXT, sent_time TEXT, status TEXT,
    is_read INTEGER NOT NULL DEFAULT 0);
```

Migration: databases created before the inbox "read" flag existed get the column at start-up — `db/Database.java:52`:
```java
s.execute("ALTER TABLE notifications ADD COLUMN is_read INTEGER NOT NULL DEFAULT 0");
```
(run only when `PRAGMA table_info(notifications)` shows no `is_read` column).

## Tables and their purpose

| Table | Purpose | Owner (saves it) |
|---|---|---|
| `members` | member accounts (name, email, phone, password hash, date of birth) | `UserRegistry` |
| `trainers` | trainer accounts (+ specialty, max members, status ACTIVE / ON_LEAVE / INACTIVE) | `UserRegistry` |
| `admins` | admin accounts (+ access level) | `UserRegistry` |
| `membership_plans` | plans on sale (name, months, price) | `PlanCatalog` |
| `memberships` | a member's purchase of a plan (dates, status, frozen-until) | `UserRegistry` |
| `payments` | payments of a membership (amount, method, status, transaction id) | `UserRegistry` |
| `refunds` | refund of a payment (amount, date, PAID / PENDING) | `UserRegistry` |
| `fitness_goals` | goals (type, start/target value, target date, status, flagged for trainer) | `UserRegistry` |
| `body_measurements` | body-weight readings | `UserRegistry` |
| `exercises` | exercise library | `ExerciseLibrary` |
| `workout_logs` | completed workouts (date, notes, total volume, calories) | `UserRegistry` |
| `workout_entries` | exercises inside a workout (sets, reps, weight, duration, distance) | `UserRegistry` |
| `foods` | food catalog, nutrients per serving | `FoodCatalog` |
| `meal_logs` | completed meals (date, meal type) | `UserRegistry` |
| `meal_items` | foods in a meal with the portion | `UserRegistry` |
| `trainer_assignments` | member ↔ trainer links (start, end, reason) | `UserRegistry` |
| `training_plans` | plans built by trainers (type, dates, status, food targets) | `UserRegistry` |
| `plan_exercises` | exercises of a plan per day (sets, reps, rest) | `UserRegistry` |
| `feedback` | trainer feedback to members (topic, type, message, sent time, reply) | `UserRegistry` |
| `reports` | report history: type and filters of each generated report (not the rows) | `UserRegistry` |
| `gym_areas` | rooms/zones and their capacity | `Timetable` |
| `schedule_entries` | timetable entries (type, trainer, area, date, times, capacity, status) | `Timetable` |
| `attendance_records` | check-ins and check-outs of any user | `AttendanceRegistry` |
| `notifications` | in-app messages (recipient, message, channel, sent time, status SENT/FAILED, `is_read`) | `NotificationAdapter` |

## How data is loaded and saved

- **Load everything at start-up.** `app/AppContext.java` builds one `Database`, one store per registry and the registries, then loads them in dependency order: `PlanCatalog` → `ExerciseLibrary` → `FoodCatalog` → `UserRegistry` (needs plans, exercises, foods) → `Timetable` (needs trainers) → `AttendanceRegistry` (needs users) → `NotificationAdapter` (needs users) → `retryFailed()`. If `members` is empty, `db/Seeder.java` creates the demo data through the normal domain methods and saves.
- **Stores turn rows into objects.** Each store (`db/UserStore.java`, `PlanStore`, `ExerciseStore`, `FoodStore`, `TimetableStore`, `AttendanceStore`, `NotificationStore`) has `loadAll(...)` and `saveAll(...)`. Stores never see the registries; they get lookup functions such as `planCatalog::findPlan`.
- **Restore constructors.** Loaded rows are turned back into objects with "restore" constructors that take the stored id (e.g. `new Membership(id, member, plan, start, end, status, frozenUntil)`), which also attach the part to its whole.
- **IDs.** `bl/domain/Ids.java` hands out the next id per table; after loading, every store calls `Ids.seed(table, id)`. Members, trainers and admins share one sequence (`users`), so a person ID is unique at the front desk.
- **Snapshot save.** A controller calls `registry.save()` at the end of its confirming event; the registry's store deletes all rows of the tables it owns and inserts the current objects again, **in one transaction**. There is no change tracking. Unfinished objects (DRAFT goals/workouts/meals/plans, unsent feedback) are not saved.
- **One connection per load/save.** `Database.transaction` opens a connection, turns off auto-commit, runs the work, commits, and rolls back on any error.

`db/Database.java:65-78`
```java
    public void transaction(Work work) {
        try (Connection c = DriverManager.getConnection(url)) {
            c.setAutoCommit(false);
            try {
                work.run(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }
```

## SQL in the code (all 28 statements are in `db/`)

**INSERT** — one generic helper with a `PreparedStatement` (values are bound, never concatenated) — `db/Database.java:101-109`
```java
    public static void insert(Connection c, String table, Object... values) throws SQLException {
        String marks = String.join(",", Collections.nCopies(values.length, "?"));
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO " + table + " VALUES (" + marks + ")")) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            ps.executeUpdate();
        }
    }
```
Used for example in `db/UserStore.java` `saveAll`: `Database.insert(c, "memberships", ms.getMembershipId(), m.getUserId(), ms.getPlan().getPlanId(), Database.text(ms.getStartDate()), Database.text(ms.getEndDate()), ms.getStatus(), Database.text(ms.getFrozenUntil()));` (the table names are constants in the code, not user input).

**SELECT** — 23 `SELECT * FROM <table> ORDER BY id` (child tables `ORDER BY rowid`). Example — `db/UserStore.java:76-82`
```java
            Map<Integer, Membership> memberships = new HashMap<>();
            Database.forEach(c, "SELECT * FROM memberships ORDER BY id", rs -> {
                int id = id("memberships", rs);
                memberships.put(id, new Membership(id, members.get(rs.getInt("member_id")),
                        findPlan.apply(rs.getInt("plan_id")), Database.date(rs, "start_date"),
                        Database.date(rs, "end_date"), rs.getString("status"), Database.date(rs, "frozen_until")));
            });
```

**DELETE** — the first half of every snapshot save — `db/Database.java:116-121`
```java
    public static void clear(Connection c, String... tables) throws SQLException {
        try (Statement s = c.createStatement()) {
            for (String table : tables) {
                s.executeUpdate("DELETE FROM " + table);
            }
        }
```

**UPDATE** — **there is no `UPDATE` statement in the code.** Changed objects are written by the snapshot save (DELETE all rows of the owned tables, then INSERT the current objects) inside one transaction, as designed in `docs/architecture.md` §6. The only other statements are `ALTER TABLE` (migration above) and `PRAGMA table_info` (column check).

Statement count: 23 SELECT, 1 INSERT helper, 1 DELETE helper, 1 ALTER TABLE, 1 PRAGMA, plus the 24 CREATE TABLE statements in `schema.sql`.

## Exception handling

| Layer | Approach | Example |
|---|---|---|
| Database | SQL errors roll the transaction back and are wrapped in an unchecked `IllegalStateException("Database error: …")` | `db/Database.java:71-76` |
| Domain | Rule violations throw `IllegalArgumentException` / `IllegalStateException` with a user-facing message (the domain may not import the controller package) | `WorkoutLog.addEntry`: "Sets and reps must be above 0 and weight cannot be negative."; `AttendanceRecord.checkOut`: "Check-out time cannot be before the check-in time." |
| Controller | A "break" frame of a sequence diagram becomes `throw new GymSyncException(message)` (`bl/controller/GymSyncException.java`, a `RuntimeException`). Domain exceptions are caught and re-thrown as `GymSyncException`. | `WorkoutController.enterExercise`: `catch (IllegalArgumentException e) { throw new GymSyncException(e.getMessage()); }` |
| UI | Every controller call goes through `ui/Dialogs.attempt(this, () -> …)`, which catches `GymSyncException` and shows the message in an error dialog. | `ui/Dialogs.java` |

**Gap:** `Dialogs.attempt` catches only `GymSyncException`. A database failure (`IllegalStateException` from `Database.transaction`) is not shown as a dialog; Swing prints it to the console and the action stops. With a local SQLite file this did not happen in testing.

## Input validation

| Where | Rule | Message |
|---|---|---|
| `ui/Form.java` (`number`, `whole`, `date`, `time`) | the field must parse as a number / whole number / `yyyy-MM-dd` / `HH:mm` (screens hold no business rules) | "Enter a number for the target.", "Enter the date of birth as yyyy-MM-dd, for example 2026-12-31." |
| `RegistrationController.checkFields` | required fields, email pattern, password ≥ 8 characters with a letter and a digit (BR-2); email/phone unique | see `02-use-cases.md` UC-01 |
| `FitnessGoal.validate` / `isRealistic` | BR-10 | UC-02 |
| `WorkoutLog.addEntry` / `complete` | sets, reps > 0, weight ≥ 0; at least one exercise | UC-03 |
| `MealLog.addItem` / `complete`, `MealController.addNewFood` | portion > 0; at least one food; nutrients ≥ 0 | UC-04 |
| `TrainingPlan.validate` / `schedule`, `PlanController.addExercise` | BR-13; start ≤ end; day ≥ 1, sets/reps ≥ 1, rest ≥ 0 | UC-06 |
| `Feedback.validate` | 1-1000 characters, not blank (BR-14) | UC-07 |
| `Membership.applyAction` (`isValidFreeze`), `MembershipController.confirmAction` | BR-5 actions; freeze 1-3 months; reason for SUSPEND/CANCEL | UC-09 |
| `ScheduleController.checkEntry` | area chosen, start < end, 1 ≤ capacity ≤ area capacity, trainer ACTIVE | UC-10 |
| `Report.validateFilters` | end date not before start date | UC-11 |

SQL injection: all values go through `PreparedStatement` parameters; table names come from constants in the stores.

## ER description (for drawing the ER diagram)

Notation: `PK` primary key, `FK → table(column)`. Foreign keys are declared in `schema.sql` for documentation, but `PRAGMA foreign_keys` is **not** turned on, because the snapshot save deletes and re-inserts whole tables. All ids are `INTEGER`.

**Entities and keys**
- `members(id PK)`, `trainers(id PK)`, `admins(id PK)` — three user tables, one per class; their ids come from one shared sequence, so an id identifies a person across the three.
- `membership_plans(id PK)`
- `memberships(id PK, member_id FK → members(id), plan_id FK → membership_plans(id))`
- `payments(id PK, membership_id FK → memberships(id))`
- `refunds(id PK, payment_id FK → payments(id))`
- `fitness_goals(id PK, member_id FK → members(id))`
- `body_measurements(id PK, member_id FK → members(id))`
- `exercises(id PK)`
- `workout_logs(id PK, member_id FK → members(id))`
- `workout_entries(workout_id FK → workout_logs(id), exercise_id FK → exercises(id))` — no own key
- `foods(id PK)`
- `meal_logs(id PK, member_id FK → members(id))`
- `meal_items(meal_id FK → meal_logs(id), food_id FK → foods(id))` — no own key
- `trainer_assignments(id PK, member_id FK → members(id), trainer_id FK → trainers(id))`
- `training_plans(id PK, member_id FK → members(id), trainer_id FK → trainers(id))`
- `plan_exercises(plan_id FK → training_plans(id), exercise_id FK → exercises(id))` — no own key
- `feedback(id PK, member_id FK → members(id), trainer_id FK → trainers(id))`
- `reports(id PK, admin_id FK → admins(id))`; `plan_id`, `trainer_id` are filter values (0 = all), not foreign keys
- `gym_areas(id PK)`
- `schedule_entries(id PK, area_id FK → gym_areas(id), trainer_id FK → trainers(id), nullable)`
- `attendance_records(id PK, user_id)` — `user_id` is the id of a member, trainer **or** admin; no FK declared
- `notifications(id PK, user_id)` — recipient is any user; no FK declared

**Relationships (cardinality)**
- member 1 — 0..* memberships; plan 1 — 0..* memberships; membership 1 — 1..* payments; payment 1 — 0..1 refund
- member 1 — 0..* fitness_goals, body_measurements, workout_logs, meal_logs, feedback, trainer_assignments, training_plans
- workout_log 1 — 1..* workout_entries; exercise 1 — 0..* workout_entries
- meal_log 1 — 1..* meal_items; food 1 — 0..* meal_items
- trainer 1 — 0..* trainer_assignments, training_plans, feedback, schedule_entries
- training_plan 1 — 0..* plan_exercises; exercise 1 — 0..* plan_exercises
- gym_area 1 — 0..* schedule_entries
- admin 1 — 0..* reports
- any user (member/trainer/admin) 1 — 0..* attendance_records, notifications

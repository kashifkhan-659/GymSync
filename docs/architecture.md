# GymSync — Architecture

The design is already done: it is the **D5 class diagram** (`docs/design/GymSync_Class_Diagram.drawio`) and the **D5 sequence diagrams** (`docs/design/sequence/*.puml`). This file says how that design becomes a Java project. Appendix A lists every class, field and operation from the diagram; it is the checklist the code must match.

---

## 1. Tech stack

| Part | Choice | Why |
|---|---|---|
| Language | **Java 17** (works on 21) | Proposal says Java; 17 is the common LTS. |
| UI | **Swing** + **FlatLaf** look-and-feel | Swing ships with the JDK (no JavaFX SDK/module-path setup). FlatLaf is one jar and one line of code for a modern look. |
| Database | **SQLite** file via JDBC (`org.xerial:sqlite-jdbc`) | No server, no install, no accounts: one file `data/gymsync.db`. Same JDBC and SQL as Oracle, and D5 already placed DB access behind the registries, so the design does not change. |
| Build | **Maven** (`pom.xml`) | Pulls the 2 libraries; opens in Eclipse, IntelliJ or VS Code. |
| Tests | **JUnit 5** | Domain rules + one flow test per use case. |

No other libraries. No Spring, Hibernate, JavaFX, Lombok or chart libraries (charts are a small custom Swing panel). Use the latest stable versions from Maven Central.

**Commands**
```
mvn compile                 # build
mvn test                    # run tests
mvn exec:java               # run the app (main class com.gymsync.App)
mvn package                 # target/gymsync.jar (shaded, runnable: java -jar target/gymsync.jar)
```

## 2. Layers and dependency rules

Three layers, one top-level package each: **`com.gymsync.ui`** (UI), **`com.gymsync.bl`** (business logic:
`bl.controller`, `bl.domain`, `bl.domain.report`, `bl.registry`, `bl.service`) and **`com.gymsync.db`** (data).
The composition root that wires them is `com.gymsync.app` (`AppContext`, `Session`), started by the launcher `com.gymsync.App`.

```
 ┌───────────────────────────── ui (Swing) ─────────────────────────────┐
 │ LoginPanel, role home screens, one screen per use case               │
 └───────────────┬──────────────────────────────────────────────────────┘
                 │ calls system events only (the SSD operations)
 ┌───────────────▼───────── controller (13) ────────────────────────────┐
 │ 12 «controller» classes from D5 + SessionController (login/inbox)    │
 └───────┬──────────────────────┬───────────────────────────┬───────────┘
         │                      │                           │ interfaces only
 ┌───────▼────────┐   ┌─────────▼──────────┐      ┌─────────▼──────────────┐
 │ domain         │◄──│ registry (6)       │      │ service                │
 │ User, Member,  │   │ «pure fabrication» │      │ IPaymentGateway,       │
 │ Membership...  │   │ load()/save()      │      │ INotificationService,  │
 │ Report + 5     │   └─────────┬──────────┘      │ adapters (simulated)   │
 └────────────────┘             │                 └─────────┬──────────────┘
                      ┌─────────▼─────────────────────────────▼───┐
                      │ db: Database, *Store, Seeder, SQL          │
                      └────────────────────────────────────────────┘
```

| Package | May use | Must never use |
|---|---|---|
| `ui` | `bl.controller`; reads domain objects returned by controllers (getters only) | registries, stores, adapters, SQL, state-changing domain methods |
| `bl.controller` | `bl.domain`, `bl.registry`, `bl.service` **interfaces** | Swing, SQL, adapter classes (one exception: `SessionController` gets the two adapters for the inbox and the demo toggles; it is not a use-case controller) |
| `bl.domain` (+ `bl.domain.report`) | only `bl.domain` and the JDK (`bl.domain.report` may use `bl.registry` read methods, as in the diagram: `generate(users, attendance)`) | ui, bl.controller, db, bl.service |
| `bl.registry` | `bl.domain`, `db` | ui, bl.controller |
| `bl.service` | `bl.domain`, `db` (only `NotificationStore`) | ui, bl.controller |
| `db` | `bl.domain`, JDBC | ui, bl.controller |
| `app` (`App`, `AppContext`) | everything — it wires the objects | — |

## 3. Packages and classes

```
src/main/java/com/gymsync/
  App.java                       main(): theme, AppContext, MainFrame
  app/AppContext.java            composition root: Database, stores, registries, adapters; newXController() methods
  app/Session.java               the logged-in User
  bl/                            BUSINESS LOGIC LAYER
  bl/controller/                 RegistrationController, GoalController, WorkoutController, MealController,
                                 ProgressController, PlanController, FeedbackController,
                                 TrainerAssignmentController, MembershipController, ScheduleController,
                                 ReportController, AttendanceController, SessionController, GymSyncException
  bl/domain/                     User, Member, Trainer, Admin,
                                 MembershipPlan, Membership, Payment, Refund,
                                 FitnessGoal, BodyMeasurement, ProgressSummary,
                                 WorkoutLog, WorkoutEntry, Exercise,
                                 MealLog, MealItem, Food, NutritionInfo,
                                 TrainingPlan, PlanExercise, TrainerAssignment, Feedback,
                                 AttendanceRecord, ScheduleEntry, GymArea, Ids
  bl/domain/report/              Report, MembershipReport, IncomeReport, AttendanceReport,
                                 TrainerWorkloadReport, MemberActivityReport
  bl/registry/                   UserRegistry, PlanCatalog, ExerciseLibrary, FoodCatalog,
                                 AttendanceRegistry, Timetable
  bl/service/                    IPaymentGateway, PaymentGatewayAdapter, PaymentResult,
                                 INotificationService, NotificationAdapter, Notification
  db/                            DATA LAYER: Database, UserStore, PlanStore, ExerciseStore, FoodStore,
                                 AttendanceStore, TimetableStore, NotificationStore, Seeder
  ui/                            UI LAYER: MainFrame, LoginPanel, Theme, HomeScreen, Form, Dialogs,
                                 Format (money/dates), BarChartPanel
  ui/member/                     MemberHome, RegisterScreen, SetGoalScreen, LogWorkoutScreen,
                                 LogMealScreen, ProgressScreen
  ui/trainer/                    TrainerHome, AssignPlanScreen, SendFeedbackScreen (+ reuses ProgressScreen)
  ui/admin/                      AdminHome, AssignTrainerScreen, MembershipsScreen, ScheduleScreen,
                                 ReportsScreen, FrontDeskScreen
  ui/common/                     InboxScreen
  (every package has a one-line package-info.java)
src/main/resources/schema.sql    read by db/Database at start-up
src/test/java/com/gymsync/       bl/domain/*Test, bl/controller/*FlowTest, bl/registry, bl/service, app (persistence round trip)
```

## 4. Diagram → Java mapping rules

| Diagram | Java |
|---|---|
| `Date` / `DateTime` / `Time` | `LocalDate` / `LocalDateTime` / `LocalTime` |
| `File` | `java.io.File` |
| `List<T>` | `List<T>`; store in an `ArrayList`, return `List.copyOf(...)` or `Collections.unmodifiableList` |
| `-` / `#` / `+` | `private` / `protected` / `public` |
| italic operation / class | `abstract` |
| underlined operation | `static` (only `Report.create`) |
| «interface» | Java `interface` |
| role name at an association end (`memberships`, `leader`, `paymentGateway`...) | name of the field kept by the class at the **other** end |
| composition (filled diamond) | the whole creates the part (Creator) and keeps it in a private list |
| aggregation (hollow diamond) | registry holds objects it did not necessarily create |
| two-way association (`TrainerAssignment`↔`Member`/`Trainer`, `Member`↔`TrainingPlan`, `Member`↔`Feedback`) | both sides keep a reference; one method sets both sides |
| `status : String` | `String` field + `public static final String` constants in that class (e.g. `Membership.ACTIVE`) |
| controller attribute like `- member : Member` | field set from the session or by an earlier system event |

Names, parameter lists and return types are copied exactly. Getters that the diagram does not show (e.g. `Membership.getEndDate()`) are allowed — they are controlled read access.

## 5. How one system event runs

Example, UC-03 `enterExercise(exerciseId, sets, reps, weight)` (from `uc03.puml`):

```
LogWorkoutScreen  --enterExercise(...)-->  WorkoutController
WorkoutController --findExercise(id)-->    ExerciseLibrary        (registry)
WorkoutController --addEntry(ex, ...)-->   WorkoutLog --create--> WorkoutEntry   (Creator)
WorkoutController --calculateTotalVolume()--> WorkoutLog --getVolume()--> each WorkoutEntry  (Expert)
WorkoutController --estimateCalories()-->  WorkoutLog
return total volume (calories via getter) -> screen updates labels
```

Rules for every controller:
1. One public method per SSD event, same name, parameters and return type. Inside, send the messages of its `.puml` in the same order. Put the step number in a comment (`// SD UC-03 step 6`).
2. A `break` frame in the SD = `throw new GymSyncException("user-facing message")`. The screen catches it and shows a dialog. `GymSyncException extends RuntimeException`.
3. When the SSD return carries more values than the method's return type (e.g. `viewGoalProgress()` returns `double` but shows percent, remaining and finish date), the controller keeps them in fields and offers getters.
4. The controller gets the logged-in member/trainer/admin in its constructor, and gets registries/services as constructor parameters (matching its associations in the diagram). `AppContext` looks the typed object up by the session's user id — `users.findMemberById(id)`, `users.findTrainer(id)`, `users.findAdmin(id)` — never by casting the `User`.
5. At the end of the event that **confirms** the use case, call `save()` on each registry whose data changed (table in §9).
6. A new controller object is created each time a use-case screen opens (`AppContext.newWorkoutController()` etc.), so use-case state never leaks between runs.

## 6. Persistence (simple on purpose)

- **Load everything at start-up.** Each registry's `load()` reads its tables through its store and builds the object graph in memory. Data is small, and then all domain methods (`member.getActiveMembership()`, `trainer.getAssignedMembers()`) are plain Java, exactly as drawn.
- **Snapshot save.** `registry.save()` runs one transaction that deletes the rows of the tables it owns and inserts its current objects again. No change tracking, no ORM. Fine for a few thousand rows. Foreign keys are declared in `schema.sql` for documentation, but `PRAGMA foreign_keys` stays **off** because tables are rewritten.
- **IDs.** `bl/domain/Ids.next("memberships")` gives the next id; the stores call `Ids.seed(table, maxId)` after loading. All three user tables share the sequence `"users"`, so a person ID is unique at the front desk. Child rows without an id in the diagram (WorkoutEntry, MealItem, PlanExercise) have no id column.
- **Users** use one table per concrete class (`members`, `trainers`, `admins`). Each loads straight into its own class — no role column, no type switch.
- **Start-up order:** PlanCatalog → ExerciseLibrary → FoodCatalog → UserRegistry (needs plans, exercises, foods) → Timetable (needs trainers) → AttendanceRegistry (needs users) → NotificationAdapter (needs users) → `retryFailed()`.
- **Seeder:** if `members` is empty after `schema.sql`, `Seeder` builds the demo data from PRD §8 **using the normal domain methods** (e.g. `member.addMembership(plan)`), then calls every `save()`.
- Reset demo data: delete `data/gymsync.db`. `AppContext` takes the DB path as a parameter so tests can use a temp file.

| Registry (owner) | Tables it saves |
|---|---|
| `UserRegistry` | members, trainers, admins, memberships, payments, refunds, fitness_goals, body_measurements, workout_logs, workout_entries, meal_logs, meal_items, trainer_assignments, training_plans, plan_exercises, feedback, reports |
| `PlanCatalog` | membership_plans |
| `ExerciseLibrary` | exercises |
| `FoodCatalog` | foods |
| `Timetable` | gym_areas, schedule_entries |
| `AttendanceRegistry` | attendance_records |
| `NotificationAdapter` (via `NotificationStore`) | notifications |

**Schema** (`src/main/resources/schema.sql`, all `CREATE TABLE IF NOT EXISTS`; dates stored as ISO text):
```
members(id PK, name, email, phone, password_hash, photo_path, date_of_birth)
trainers(id PK, name, email, phone, password_hash, photo_path, specialty, max_members, status)
admins(id PK, name, email, phone, password_hash, photo_path, access_level)
membership_plans(id PK, plan_name, duration_months, price)
memberships(id PK, member_id, plan_id, start_date, end_date, status, frozen_until)
payments(id PK, membership_id, amount, method, payment_date, status, transaction_id)
refunds(id PK, payment_id, amount, refund_date, status)
fitness_goals(id PK, member_id, goal_type, start_value, target_value, target_date, status, created_on, flagged)
body_measurements(id PK, member_id, date, weight)
exercises(id PK, name, type)
workout_logs(id PK, member_id, date, notes, total_volume, calories_burned, status)
workout_entries(workout_id, exercise_id, sets, reps, weight, duration, distance)
foods(id PK, name, serving_size, calories, protein, carbs, fat)
meal_logs(id PK, member_id, date, meal_type, status)
meal_items(meal_id, food_id, portion_size)
trainer_assignments(id PK, member_id, trainer_id, start_date, end_date, reason)
training_plans(id PK, member_id, trainer_id, plan_type, start_date, end_date, status,
               daily_calorie_target, protein_target, carbs_target, fat_target)
plan_exercises(plan_id, exercise_id, day_number, sets, reps, rest_seconds)
feedback(id PK, member_id, trainer_id, topic, feedback_type, message, sent_time, reply)
reports(id PK, admin_id, report_type, start_date, end_date, plan_id, trainer_id, member_group, generated_on)
gym_areas(id PK, area_name, capacity)
schedule_entries(id PK, area_id, trainer_id NULL, entry_type, date, start_time, end_time, capacity, status)
attendance_records(id PK, user_id, check_in_time, check_out_time NULL, visit_duration)
notifications(id PK, user_id, message, channel, sent_time, status, is_read DEFAULT 0)
```
`training_plans.trainer_id` and `feedback.trainer_id` are written by walking `trainer.createdPlans` / `trainer.givenFeedback` (the diagram's direction), so the domain needs no extra back-reference.

## 7. External systems (simulated)

- `PaymentGatewayAdapter implements IPaymentGateway`: if online, approves and returns `PaymentResult(approved=true, transactionId="TX-000123")`; refunds return `"RF-..."`. If offline, returns `approved=false, reason="Payment gateway did not respond"`. `authorize(...)`/`refund(...)` in the SDs are private methods that only log to the console.
- `NotificationAdapter implements INotificationService`: `notify(user, message)` creates a `Notification` (channel `IN_APP`), marks it SENT (or FAILED when offline), keeps it in `notifications` and saves it. `send(contact, message)` is a private method that logs. `retryFailed()` runs at start-up (the "tries again later" extensions). `getNotificationsFor(user)` feeds the Inbox screen.
- A **Demo** menu in the menu bar (any role) has two check boxes, "Payment gateway offline" and "Notification service offline", routed through `SessionController` to the adapters. This makes UC-01 8a and UC-09 10a (pending refund) easy to show.
- Controllers hold only `IPaymentGateway` / `INotificationService` (Indirection, Protected Variations). `AppContext` is the only place that writes `new PaymentGatewayAdapter()`.

## 8. OOP and GRASP — where they live

| Principle / pattern | Where in code |
|---|---|
| Encapsulation | every field `private` (or `protected` where the diagram shows `#`); no public setters except operations in the diagram; lists returned read-only; state changes only through named operations (`membership.freeze(...)`, `goal.markReplaced()`) |
| Abstraction | abstract `User`, abstract `Report`, interfaces `IPaymentGateway`, `INotificationService` |
| Inheritance | `Member`/`Trainer`/`Admin extends User`; five reports `extends Report`; adapters `implements` the interfaces |
| Polymorphism | (1) `AttendanceController.scanId` calls `u.getRole()` and `u.canCheckIn()` on a `User` — Member checks membership, Trainer checks status, Admin always true. (2) `Report.generate()` calls abstract `collectData()` (template method); `Report.create(type)` picks the subclass from a `Map<String, Supplier<Report>>`. (3) Controllers call the two interfaces. (4) `MainFrame` picks the home screen from a `Map<String, Function<...>>` keyed by `getRole()`. |
| No type checks | no `instanceof`, no `if`/`switch` on class or role anywhere. `UserRegistry` keeps private typed lists (`members`, `trainers`, `admins`) next to `users`, so `getAllMembers()` needs no casting. |
| Controller | the 12 use-case controllers (+ SessionController) |
| Creator | `Member` creates Membership, FitnessGoal, WorkoutLog, MealLog, TrainerAssignment, ProgressSummary, BodyMeasurement; `Membership`→Payment; `Payment`→Refund; `WorkoutLog`→WorkoutEntry; `MealLog`→MealItem; `Trainer`→TrainingPlan, Feedback; `TrainingPlan`→PlanExercise; adapters→PaymentResult, Notification; `Food`→NutritionInfo; registries create what they hold |
| Information Expert | `Membership.calculateRefund()`, `MembershipPlan.calculateEndDate()`, `WorkoutEntry.getVolume()`, `Food.getNutritionFor()`, `FitnessGoal.getPercentComplete()`, `ScheduleEntry.clashesWith()`, `Trainer.hasCapacity()`, `AttendanceRecord.calculateDuration()` ... |
| Pure Fabrication | the 6 registries (and the stores behind them) |
| Indirection / Protected Variations | adapters behind the two interfaces |
| Low Coupling / High Cohesion | layer rules in §2; controllers coordinate only |

## 9. Traceability: use case → screen → controller → saves

| UC | Screen (`ui/...`) | Controller | Sequence diagram(s) | `save()` on |
|---|---|---|---|---|
| 01 | `member/RegisterScreen`, `member/MemberHome` (dashboard) | RegistrationController | uc01a, uc01b, uc01c | users (after `submitRegistration` and `confirmPayment`) |
| 02 | `member/SetGoalScreen` | GoalController | uc02 | users |
| 03 | `member/LogWorkoutScreen` | WorkoutController | uc03 | users (+ exercises for 5a) |
| 04 | `member/LogMealScreen` | MealController | uc04 | users (+ foods for 6a) |
| 05 | `member/ProgressScreen` (also opened by trainer) | ProgressController | uc05 | users (only `recordWeight`) |
| 06 | `trainer/AssignPlanScreen` | PlanController | uc06a, uc06b | users |
| 07 | `trainer/SendFeedbackScreen` | FeedbackController | uc07 | users |
| 08 | `admin/AssignTrainerScreen` | TrainerAssignmentController | uc08a, uc08b | users |
| 09 | `admin/MembershipsScreen` | MembershipController | uc09a, uc09b, uc09c | users (+ plans for 3a) |
| 10 | `admin/ScheduleScreen` | ScheduleController | uc10 | timetable |
| 11 | `admin/ReportsScreen` | ReportController | uc11 | users (report history) |
| 12 | `admin/FrontDeskScreen` | AttendanceController | uc12 | attendance |
| — | `LoginPanel`, `common/InboxScreen`, Demo menu | SessionController | — | — |

## 10. UI structure

- `MainFrame` (one `JFrame`, `CardLayout`): Login → role home. Menu bar: *Account* (Inbox, Log out), *Demo* (two offline toggles).
- Each home screen is a left sidebar of buttons + a content area. Each button opens one use-case screen.
- A use-case screen calls the controller events **in SSD order**: one button or action per event (e.g. LogMealScreen: meal-type combo → `selectMealType`; Search button → `searchFood`; list click → `selectFood`; Add button → `addFood`; Confirm → `confirmMeal`).
- `try { controller.x(...) } catch (GymSyncException e) { Dialogs.error(this, e.getMessage()); }` around every call.
- Screens hold no rules: no price maths, no validation beyond "field is a number".
- `BarChartPanel`: a ~60-line `JPanel` that draws labelled bars with `Graphics2D`, used for progress and reports.

## 11. Allowed additions (everything the code may add beyond the diagram)

The diagram stays the source of truth. Code may add **only** these, each with a short comment `// addition: <reason>`. Anything else needed → add it here first and note it in the decision log in `memory.md`.

1. **App wiring:** `App`, `AppContext`, `Session`, `GymSyncException`, package `db` (D5: "Database access is placed behind the registry classes. It is not drawn.").
2. **SessionController:** `login(email, password) : User` (uses `User.checkPassword`), `logout()`, `getInbox() : List<Notification>`, `setPaymentGatewayOnline(boolean)`, `setNotificationsOnline(boolean)`. Reason: "logged in" precondition of UC-02…UC-12, inbox and demo toggles.
3. **Registries:** constructor taking its store, `load()`, `save()`. `UserRegistry`: private typed lists + `findMemberById(id)`, `findAdmin(id)`, `findByEmail(email)`, `addTrainer/addAdmin` (seeding). `findMember(keyword)` matches ID, name, email or phone. `UserRegistry`, `Timetable` and `AttendanceRegistry` constructors also take lookup functions (`planCatalog::findPlan`, `users::findTrainer`, ...) for the registries loaded before them, so registries never reference each other. `Timetable.addArea(areaName, capacity)` (seeding).
4. **Domain:** getters for display and persistence; a second "restore" constructor per class used only by stores (`Report.restore(...)`, a static factory, because the subclass is picked by type); package-private `attach(part)` on each whole, called by the part's restore constructor; `Ids`; status constants.
5. **Fields needed by rules:** `Membership.frozenUntil : LocalDate` (BR-6), `FitnessGoal.createdOn : LocalDate` (needed by `estimateFinishDate`), `FitnessGoal.flaggedForTrainer : boolean` (UC-02 6b), `Report` result fields (`columns`, `rows`, `totals` + getters), `Admin.reports` list + `addReport(r)` / `getReports()` (the *generates* association).
6. **Member:** `addMeasurement(date, weight)` and `getPlans()`, `getFeedback()`, `getWorkoutLogs()`, `getMealLogs()`, `getMeasurements()`, `getGoals()`, `getMemberships()` read-only lists.
7. **ProgressSummary:** `getChartData(chartId) : Map<String, Double>` for drawing bars.
8. **Controller extras for not-drawn extensions:** `ProgressController.selectMemberProgress(memberId)` (UC-05 1a) and `recordWeight(weight)` (no use case records body weight, but weight goals need it); `WorkoutController.addCustomExercise(name, type)` (UC-03 5a); `MealController.addNewFood(name, servingSize, calories, protein, carbs, fat)` (UC-04 6a); `MembershipController.addPlan(...)`, `removePlan(planId)` (UC-09 3a); `ScheduleController.cancelEntry(entryId)` (UC-10 3a); getters for multi-value returns (rule §5.3).
8b. **Controller wiring (Phase 4):** a controller that must `save()` a registry it has no association with gets it as a constructor parameter (`GoalController`, `WorkoutController`, `MealController`, `ProgressController` take `UserRegistry`). `RegistrationController` also gets `Session` (step 4 "logs the member in") and is built with `member = null` for a new user. `SessionController.getCurrentUser()` (the UI opens the new member's home after registering). `FitnessGoal.getSuggestedTarget()` (UC-02 6b, Information Expert, BR-10 limits). Constants for SSD parameter values: `WorkoutController.FROM_PLAN/CUSTOM`, `GoalController.GOAL_TYPES`, `MealController.MEAL_TYPES`, `RegistrationController.PAYMENT_METHODS`.
8c. **Controller wiring (Phase 5):** `PlanController` and `FeedbackController` take `UserRegistry` for `save()`. `ProgressController(member, trainer, ...)` keeps a `trainer` (null in the member's view) for `selectMemberProgress(memberId)` (UC-05 1a); `recordWeight` is refused in the trainer view. Lists the screens need: `PlanController.getAssignedMembers()/getExercises()`, `ProgressController.getAssignedMembers()`, `FeedbackController.getReadyMadeMessages()` (step 6). Multi-value getters: `PlanController.getMember()/getGoal()/getRecentProgress()/getCurrentPlan()`, `FeedbackController.getGoal()`. Constants `PlanController.PLAN_TYPES/PLAN_SOURCES`, `FeedbackController.TOPICS/TYPES`.
8d. **Phase 6 (admin):** `TrainerAssignment.setReason(reason)` and `TrainerAssignmentController.setSubstituteReason(reason)` (UC-08 6a: a reason is required once a choice was refused), `isPresentToday(t)`, `getAlternatives()`, `getGoal()`, `getCurrentTrainer()`. `AttendanceController.getRecord()`, `getStatusText()` (membership or trainer status, looked up by id), `searchPeople(keyword)` (2a) with `UserRegistry.searchUsers(keyword)`. `MembershipController(users, planCatalog, gateway, notifier)`: `getAvailableActions()`, `getPlans()`, `selectNewPlan(planId)` (CHANGE_PLAN: `applyAction` checks BR-5, then the controller calls `changePlan`), `getRefund()`, `addPlan`/`removePlan` (3a; refused while a membership uses the plan). `ScheduleController`: `cancelEntry(entryId)` (3a, via `Timetable.findEntry`), `viewWeek(date)`, `getTrainers()`, `getAreas()` (via `Timetable.getAreas()`); constants `NONE`, `WEEKLY_4`. `ReportController(admin, users, attendance, planCatalog)`: the admin keeps the report history; `getPlans()`, `getTrainers()` (via `UserRegistry.getAllTrainers()`). `Report`: chart result (`addBar`, `getChart()`), helpers `filteredMembers(users)`, `inRange(date)`, `amount(x)`. `Payment.getMembership()`. `Membership.getLastPayment()` returns the last APPROVED payment.
9. **Adapters:** `setOnline(boolean)`, `NotificationAdapter.load()`, `save()`, `getNotificationsFor(user)`, `retryFailed()`, private `authorize/refund/send` that log. `NotificationAdapter` constructor takes `NotificationStore` + a user lookup (`users::findUser`). `Notification` has a restore constructor and getters (as §11.4). `NotificationStore` is the one `db` class that imports `service` (it stores `Notification`). `Seeder` takes `INotificationService` to send the demo inbox messages. **Inbox (UI polish pass):** `Notification.read` + `markRead()` / `isRead()` (column `notifications.is_read`, default 0; `Database` adds the column to older files with `ALTER TABLE`), `NotificationAdapter.markRead(n)`; `NotificationAdapter.setOnline(true)` calls `retryFailed()`; `isOnline()` on both adapters. `SessionController`: `login` calls `retryFailed()`, `isPaymentGatewayOnline()`, `isNotificationsOnline()`, `markRead(n)` (only the receiver's own messages).

---

## Appendix A — Class catalog (generated from the .drawio)

55 classes. Every line below must exist in code with the same name, parameters and return type. `{abstract}` = abstract, `{static}` = static.

### `controller` — use-case controllers (GRASP Controller)

```text
ReportController «controller»
  - report : Report
  + selectReports() : List<String>
  + selectReportType(reportType : String) : void
  + generateReport(startDate : Date, endDate : Date, planId : int, trainerId : int, memberGroup : String) : Report
  + exportReport(format : String) : File

ProgressController «controller»
  - member : Member
  - summary : ProgressSummary
  + selectMyProgress() : void
  + selectDateRange(startDate : Date, endDate : Date) : ProgressSummary
  + viewGoalProgress() : double
  + selectChart(chartId : String) : List<String>

AttendanceController «controller»
  - person : User
  - record : AttendanceRecord
  + scanId(personId : int) : User
  + confirmIdentity(personId : int) : String
  + confirmCheckIn(personId : int) : AttendanceRecord
  + confirmCheckOut(personId : int) : AttendanceRecord

TrainerAssignmentController «controller»
  - member : Member
  - trainer : Trainer
  + searchMember(keyword : String) : Member
  + viewTrainers(memberId : int) : List<Trainer>
  + selectTrainer(trainerId : int) : boolean
  + confirmAssignment(memberId : int, trainerId : int, startDate : Date, endDate : Date) : TrainerAssignment

MembershipController «controller»
  - membership : Membership
  + selectMemberships() : List<Member>
  + searchMember(keyword : String) : List<Member>
  + selectMembership(membershipId : int) : Membership
  + selectAction(actionType : String) : String
  + confirmAction(membershipId : int, actionType : String, reason : String, startDate : Date, endDate : Date) : void

RegistrationController «controller»
  - member : Member
  - selectedPlan : MembershipPlan
  - total : double
  + selectRegister() : void
  + submitRegistration(name : String, email : String, phone : String, dateOfBirth : Date, password : String) : int
  + selectPlan(planId : int) : MembershipPlan
  + confirmPayment(planId : int, paymentMethod : String) : Payment
  + viewDashboard() : Membership

FeedbackController «controller»
  - trainer : Trainer
  - member : Member
  - feedback : Feedback
  + selectSendFeedback() : List<Member>
  + selectMember(memberId : int) : ProgressSummary
  + chooseFeedbackTopic(topic : String, feedbackType : String) : void
  + submitFeedback(message : String) : DateTime

ScheduleController «controller»
  - newEntries : List<ScheduleEntry>
  - trainer : Trainer
  + selectSchedules() : List<ScheduleEntry>
  + selectAddEntry() : void
  + submitEntry(entryType : String, trainerId : int, areaId : int, date : Date, startTime : Time, endTime : Time, capacity : int, repeat : String) : List<ScheduleEntry>
  + confirmChange() : void

PlanController «controller»
  - trainer : Trainer
  - member : Member
  - plan : TrainingPlan
  - currentPlan : TrainingPlan
  + selectAssignPlan(memberId : int) : void
  + choosePlanType(planType : String, planSource : String) : TrainingPlan
  + addExercise(dayNumber : int, exerciseId : int, sets : int, reps : int, restSeconds : int) : void
  + setFoodTargets(calories : double, protein : double, carbs : double, fat : double) : boolean
  + confirmAssignment(startDate : Date, endDate : Date) : void

WorkoutController «controller»
  - member : Member
  - workoutLog : WorkoutLog
  - plan : TrainingPlan
  + selectLogWorkout() : void
  + chooseWorkoutType(workoutType : String) : List<Exercise>
  + enterExercise(exerciseId : int, sets : int, reps : int, weight : double) : double
  + submitWorkout(notes : String) : ProgressSummary

MealController «controller»
  - member : Member
  - mealLog : MealLog
  - selectedFood : Food
  + selectLogMeal() : void
  + selectMealType(mealType : String) : List<Food>
  + searchFood(keyword : String) : List<Food>
  + selectFood(foodId : int) : Food
  + addFood(foodId : int, portionSize : double) : NutritionInfo
  + confirmMeal() : NutritionInfo

GoalController «controller»
  - member : Member
  - goal : FitnessGoal
  - goalType : String
  - currentValue : double
  + selectSetFitnessGoal() : void
  + selectGoalType(goalType : String) : double
  + submitGoal(targetValue : double, targetDate : Date) : FitnessGoal
  + confirmGoal() : void
```

### `registry` — Pure Fabrication registries and catalogs

```text
AttendanceRegistry «pure fabrication»
  - records : List<AttendanceRecord>
  + findOpenRecord(person : User) : AttendanceRecord
  + createCheckIn(person : User, time : DateTime) : AttendanceRecord
  + isPresent(person : User, date : Date) : boolean
  + countVisits(person : User, startDate : Date, endDate : Date) : int
  + getRecords(startDate : Date, endDate : Date) : List<AttendanceRecord>

UserRegistry «pure fabrication»
  - users : List<User>
  + isEmailOrPhoneUsed(email : String, phone : String) : boolean
  + createMember(name : String, email : String, phone : String, dateOfBirth : Date, password : String) : Member
  + findUser(userId : int) : User
  + findMember(keyword : String) : Member
  + searchMembers(keyword : String) : List<Member>
  + getAllMembers() : List<Member>
  + findTrainer(trainerId : int) : Trainer
  + getActiveTrainers() : List<Trainer>
  + findMembership(membershipId : int) : Membership
  + getPayments(startDate : Date, endDate : Date) : List<Payment>

PlanCatalog «pure fabrication»
  - plans : List<MembershipPlan>
  + getPlans() : List<MembershipPlan>
  + findPlan(planId : int) : MembershipPlan
  + addPlan(planName : String, durationMonths : int, price : double) : MembershipPlan
  + removePlan(planId : int) : void

Timetable «pure fabrication»
  - entries : List<ScheduleEntry>
  - areas : List<GymArea>
  + getWeek(date : Date) : List<ScheduleEntry>
  + findArea(areaId : int) : GymArea
  + createEntry(entryType : String, trainer : Trainer, area : GymArea, date : Date, startTime : Time, endTime : Time, capacity : int) : ScheduleEntry
  + findClashes(entry : ScheduleEntry) : List<ScheduleEntry>
  + addEntry(entry : ScheduleEntry) : void
  + removeEntry(entry : ScheduleEntry) : void

ExerciseLibrary «pure fabrication»
  - exercises : List<Exercise>
  + getExercises() : List<Exercise>
  + findExercise(exerciseId : int) : Exercise
  + addCustomExercise(name : String, type : String) : Exercise

FoodCatalog «pure fabrication»
  - foods : List<Food>
  + searchFood(keyword : String) : List<Food>
  + findFood(foodId : int) : Food
  + addFood(food : Food) : void
```

### `service` — external-system interfaces, adapters and their helpers

```text
IPaymentGateway «interface»
  + processPayment(amount : double, method : String) : PaymentResult
  + processRefund(transactionId : String, amount : double) : PaymentResult

INotificationService «interface»
  + notify(user : User, message : String) : boolean

PaymentGatewayAdapter «adapter»
  - merchantId : String
  + processPayment(amount : double, method : String) : PaymentResult
  + processRefund(transactionId : String, amount : double) : PaymentResult

PaymentResult
  - approved : boolean
  - transactionId : String
  - reason : String
  + isApproved() : boolean
  + getTransactionId() : String
  + getReason() : String

NotificationAdapter «adapter»
  - channel : String
  + notify(user : User, message : String) : boolean

Notification
  - notificationId : int
  - message : String
  - channel : String
  - sentTime : DateTime
  - status : String
  + markSent() : void
  + markFailed() : void
```

### `domain` — people (inheritance + polymorphism)

```text
User «abstract»
  # userId : int
  # name : String
  # email : String
  # phone : String
  # passwordHash : String
  # photoPath : String
  + getName() : String
  + getEmail() : String
  + getPhone() : String
  + checkPassword(password : String) : boolean
  # hashPassword(password : String) : String
  {abstract} + getRole() : String
  {abstract} + canCheckIn() : boolean

Member
  - dateOfBirth : Date
  + getRole() : String
  + canCheckIn() : boolean
  + addMembership(plan : MembershipPlan) : Membership
  + getActiveMembership() : Membership
  + getCurrentValue(goalType : String) : double
  + createGoal(goalType : String, startValue : double, targetValue : double, targetDate : Date) : FitnessGoal
  + getActiveGoal() : FitnessGoal
  + getActiveGoal(goalType : String) : FitnessGoal
  + createWorkoutLog(date : Date) : WorkoutLog
  + createMealLog(date : Date, mealType : String) : MealLog
  + getRecentFoods() : List<Food>
  + getDailyTotals(date : Date) : NutritionInfo
  + getCalorieTarget() : double
  + buildProgressSummary(startDate : Date, endDate : Date) : ProgressSummary
  + getCurrentPlan() : TrainingPlan
  + assignPlan(plan : TrainingPlan) : void
  + getCurrentTrainer() : Trainer
  + assignTrainer(trainer : Trainer, startDate : Date, endDate : Date) : TrainerAssignment
  + addFeedback(feedback : Feedback) : void

Trainer
  - specialty : String
  - maxMembers : int
  - status : String
  + getRole() : String
  + canCheckIn() : boolean
  + getAssignedMembers() : List<Member>
  + findAssignedMember(memberId : int) : Member
  + getMemberCount() : int
  + hasCapacity() : boolean
  + getTemplate(planType : String) : TrainingPlan
  + addAssignment(assignment : TrainerAssignment) : void
  + createPlan(member : Member, planType : String) : TrainingPlan
  + createFeedback(member : Member, topic : String, feedbackType : String) : Feedback

Admin
  - accessLevel : String
  + getRole() : String
  + canCheckIn() : boolean
```

### `domain.report` — reports (inheritance + polymorphism + static factory)

```text
Report «abstract»
  # reportId : int
  # reportType : String
  # startDate : Date
  # endDate : Date
  # planId : int
  # trainerId : int
  # memberGroup : String
  # generatedOn : DateTime
  {static} + create(reportType : String) : Report
  + setFilters(startDate : Date, endDate : Date, planId : int, trainerId : int, memberGroup : String) : void
  + validateFilters() : boolean
  + generate(users : UserRegistry, attendance : AttendanceRegistry) : void
  {abstract} # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void
  + export(format : String) : File

MembershipReport
  # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void

IncomeReport
  # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void

AttendanceReport
  # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void

TrainerWorkloadReport
  # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void

MemberActivityReport
  # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void
```

### `domain` — everything else

```text
AttendanceRecord
  - attendanceId : int
  - checkInTime : DateTime
  - checkOutTime : DateTime
  - visitDuration : int
  + isOpen() : boolean
  + checkOut(time : DateTime) : void
  + calculateDuration() : int

ScheduleEntry
  - entryId : int
  - entryType : String
  - date : Date
  - startTime : Time
  - endTime : Time
  - capacity : int
  - status : String
  + clashesWith(other : ScheduleEntry) : boolean
  + cancel() : void

GymArea
  - areaId : int
  - areaName : String
  - capacity : int

BodyMeasurement
  - measurementId : int
  - date : Date
  - weight : double
  + getWeight() : double

FitnessGoal
  - goalId : int
  - goalType : String
  - startValue : double
  - targetValue : double
  - targetDate : Date
  - status : String
  + getGoalType() : String
  + validate() : boolean
  + isRealistic() : boolean
  + activate() : void
  + markReplaced() : void
  + getPercentComplete(currentValue : double) : double
  + getRemaining(currentValue : double) : double
  + estimateFinishDate(currentValue : double) : Date

ProgressSummary
  - startDate : Date
  - endDate : Date
  - workoutsPerWeek : double
  - trainingVolume : double
  - avgDailyCalories : double
  - weightTrend : double
  - visitCount : int
  - workoutLogs : List<WorkoutLog>
  - mealLogs : List<MealLog>
  - measurements : List<BodyMeasurement>
  + calculate() : void
  + setVisitCount(count : int) : void
  + getDetailedRecords(chartId : String) : List<String>

Membership
  - membershipId : int
  - startDate : Date
  - endDate : Date
  - status : String
  + activate(startDate : Date) : void
  + isActive() : boolean
  + getStatus() : String
  + getMember() : Member
  + addPayment(amount : double, method : String) : Payment
  + getPaymentHistory() : List<Payment>
  + getLastPayment() : Payment
  + getAvailableActions() : List<String>
  + getActionRules(actionType : String) : String
  + applyAction(actionType : String, reason : String, startDate : Date, endDate : Date) : boolean
  + changePlan(plan : MembershipPlan) : void
  + renew() : void
  + freeze(startDate : Date, endDate : Date) : void
  + suspend(reason : String) : void
  + calculateRefund() : double
  + cancel(reason : String) : void

WorkoutLog
  - workoutId : int
  - date : Date
  - notes : String
  - totalVolume : double
  - caloriesBurned : double
  - status : String
  + addEntry(exercise : Exercise, sets : int, reps : int, weight : double) : WorkoutEntry
  + calculateTotalVolume() : double
  + estimateCalories() : double
  + setNotes(notes : String) : void
  + complete() : void

MealLog
  - mealId : int
  - date : Date
  - mealType : String
  - status : String
  + addItem(food : Food, portionSize : double) : MealItem
  + calculateTotals() : NutritionInfo
  + complete() : void

TrainerAssignment
  - assignmentId : int
  - startDate : Date
  - endDate : Date
  - reason : String
  + close(endDate : Date) : void
  + isActive() : boolean

Feedback
  - feedbackId : int
  - topic : String
  - feedbackType : String
  - message : String
  - sentTime : DateTime
  - reply : String
  + setMessage(message : String) : void
  + validate() : boolean
  + markSent() : void
  + addReply(text : String) : void

TrainingPlan
  - planId : int
  - planType : String
  - startDate : Date
  - endDate : Date
  - status : String
  - dailyCalorieTarget : double
  - proteinTarget : double
  - carbsTarget : double
  - fatTarget : double
  + copyFrom(source : TrainingPlan) : void
  + addPlanExercise(dayNumber : int, exercise : Exercise, sets : int, reps : int, restSeconds : int) : PlanExercise
  + setFoodTargets(calories : double, protein : double, carbs : double, fat : double) : void
  + validate() : boolean
  + schedule(startDate : Date, endDate : Date) : void
  + activate() : void
  + archive() : void
  + getExercises() : List<Exercise>
  + getDailyCalorieTarget() : double

MembershipPlan
  - planId : int
  - planName : String
  - durationMonths : int
  - price : double
  + getPrice() : double
  + calculateEndDate(startDate : Date) : Date

Payment
  - paymentId : int
  - amount : double
  - method : String
  - paymentDate : Date
  - status : String
  - transactionId : String
  + markApproved(transactionId : String) : void
  + markFailed(reason : String) : void
  + createRefund(amount : double) : Refund
  + getTransactionId() : String

Refund
  - refundId : int
  - amount : double
  - refundDate : Date
  - status : String
  + markPaid(transactionId : String) : void
  + markPending() : void

WorkoutEntry
  - sets : int
  - reps : int
  - weight : double
  - duration : int
  - distance : double
  + getVolume() : double

MealItem
  - portionSize : double
  + getNutrition() : NutritionInfo

Food
  - foodId : int
  - name : String
  - servingSize : String
  - calories : double
  - protein : double
  - carbs : double
  - fat : double
  + getDetails() : String
  + getNutritionFor(portionSize : double) : NutritionInfo

NutritionInfo
  - calories : double
  - protein : double
  - carbs : double
  - fat : double
  + add(other : NutritionInfo) : NutritionInfo
  + getCalories() : double

PlanExercise
  - dayNumber : int
  - sets : int
  - reps : int
  - restSeconds : int

Exercise
  - exerciseId : int
  - name : String
  - type : String
```

### Associations, compositions, inheritance (from the diagram)

Format: `Source [end] --kind label--> Target [end]`. The role name at an end is the field name the *other* class keeps.

```
Member [] --extends --> User []
Trainer [] --extends --> User []
Admin [] --extends --> User []
MembershipReport [] --extends --> Report []
IncomeReport [] --extends --> Report []
AttendanceReport [] --extends --> Report []
TrainerWorkloadReport [] --extends --> Report []
MemberActivityReport [] --extends --> Report []
PaymentGatewayAdapter [] --realizes --> IPaymentGateway []
NotificationAdapter [] --realizes --> INotificationService []
Member [1 member] --composition purchases--> Membership [0..* memberships]
Membership [0..*] --assoc-> defined by--> MembershipPlan [1 plan]
Membership [1 membership] --composition is paid by--> Payment [1..* payments]
Payment [1 payment] --composition may get--> Refund [0..1 refund]
Member [1] --composition sets--> FitnessGoal [0..* goals]
Member [1] --composition has--> BodyMeasurement [0..* measurements]
Member [1] --composition logs--> WorkoutLog [0..* workoutLogs]
WorkoutLog [1 log] --composition contains--> WorkoutEntry [1..* entries]
WorkoutEntry [0..*] --assoc-> performs--> Exercise [1 exercise]
Member [1] --composition logs--> MealLog [0..* mealLogs]
MealLog [1 mealLog] --composition contains--> MealItem [1..* items]
MealItem [0..*] --assoc-> refers to--> Food [1 food]
Food [] --dependency «create»--> NutritionInfo []
Member [] --dependency «create»--> ProgressSummary []
Member [1 member] --assoc<-> is given--> TrainerAssignment [0..* assignments]
Trainer [1 trainer] --assoc<-> handles--> TrainerAssignment [0..* assignments]
Trainer [1] --assoc-> creates--> TrainingPlan [0..* createdPlans]
Member [1 member] --assoc<-> follows--> TrainingPlan [0..* plans]
TrainingPlan [1 plan] --composition includes--> PlanExercise [0..* planExercises]
PlanExercise [0..*] --assoc-> uses--> Exercise [1 exercise]
Trainer [1] --assoc-> gives--> Feedback [0..* givenFeedback]
Member [1 member] --assoc<-> receives--> Feedback [0..* feedback]
AttendanceRecord [0..*] --assoc-> records visit of--> User [1 person]
ScheduleEntry [0..*] --assoc-> is held in--> GymArea [1 area]
ScheduleEntry [0..*] --assoc-> is led by--> Trainer [0..1 leader]
Admin [1] --assoc-> generates--> Report [0..* reports]
Notification [0..*] --assoc-> is sent to--> User [1 recipient]
NotificationAdapter [1] --assoc-> creates--> Notification [0..* notifications]
PaymentGatewayAdapter [] --dependency «create»--> PaymentResult []
UserRegistry [1] --aggregation holds--> User [0..* users]
PlanCatalog [1] --aggregation holds--> MembershipPlan [0..* plans]
ExerciseLibrary [1] --aggregation holds--> Exercise [0..* exercises]
FoodCatalog [1] --aggregation holds--> Food [0..* foods]
AttendanceRegistry [1] --aggregation holds--> AttendanceRecord [0..* records]
Timetable [1] --aggregation holds--> ScheduleEntry [0..* entries]
Timetable [1] --aggregation holds--> GymArea [0..* areas]
RegistrationController [] --assoc-> --> UserRegistry [1 users]
RegistrationController [] --assoc-> --> PlanCatalog [1 planCatalog]
RegistrationController [] --assoc-> --> IPaymentGateway [1 paymentGateway]
RegistrationController [] --assoc-> --> INotificationService [1 notifier]
WorkoutController [] --assoc-> --> ExerciseLibrary [1 library]
MealController [] --assoc-> --> FoodCatalog [1 foodCatalog]
ProgressController [] --assoc-> --> AttendanceRegistry [1 attendance]
PlanController [] --assoc-> --> ExerciseLibrary [1 library]
PlanController [] --assoc-> --> INotificationService [1 notifier]
FeedbackController [] --assoc-> --> INotificationService [1 notifier]
TrainerAssignmentController [] --assoc-> --> UserRegistry [1 users]
TrainerAssignmentController [] --assoc-> --> AttendanceRegistry [1 attendance]
TrainerAssignmentController [] --assoc-> --> INotificationService [1 notifier]
MembershipController [] --assoc-> --> UserRegistry [1 users]
MembershipController [] --assoc-> --> IPaymentGateway [1 paymentGateway]
MembershipController [] --assoc-> --> INotificationService [1 notifier]
ScheduleController [] --assoc-> --> Timetable [1 timetable]
ScheduleController [] --assoc-> --> UserRegistry [1 users]
ScheduleController [] --assoc-> --> INotificationService [1 notifier]
ReportController [] --assoc-> --> UserRegistry [1 users]
ReportController [] --assoc-> --> AttendanceRegistry [1 attendance]
ReportController [] --assoc-> --> Report [1 report]
AttendanceController [] --assoc-> --> UserRegistry [1 users]
AttendanceController [] --assoc-> --> AttendanceRegistry [1 attendance]
```

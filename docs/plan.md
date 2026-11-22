# GymSync — Build Plan (with Claude Code)

Eight phases. Each one ends with something that compiles, passes tests and is committed. Phases 4–6 are vertical slices: after each, more of the app is demonstrable.

| Phase | Result | Rough size |
|---|---|---|
| 0 | Maven project runs an empty window; docs in place | small |
| 1 | All domain classes + unit tests (no UI, no DB) | large |
| 2 | SQLite, stores, 6 registries, demo seed data | medium |
| 3 | Adapters, login, role home screens, inbox, Demo menu | medium |
| 4 | Member: UC-01, 02, 03, 04, 05 | large |
| 5 | Trainer: UC-06, 07, 05-1a | medium |
| 6 | Admin: UC-08, 09, 10, 11, 12 | large |
| 7 | Consistency check vs. diagrams, polish, README, demo script | small |

**Working with two people:** after Phase 3 is merged, one of you can take Phase 4 + 5 and the other Phase 6 on separate git branches. They touch different controllers and screens; the shared files are `Member`, `Trainer` and `UserRegistry`, which are finished in Phases 1–2.

---

## How to run each phase in Claude Code

1. Start a fresh session for each phase (`/clear`), so the context is clean.
2. Press **Shift+Tab** to switch to *plan mode*, paste the phase prompt, read the plan Claude Code proposes, then approve it.
3. When it finishes: run the app yourself, check the "Done when" list, then commit.
4. If something is wrong, say exactly what (screen, step, message). Don't let it "fix" by changing the design.

---

## Phase 0 — Project setup

**You do by hand**
1. Create the repo folder `gymsync/` and `git init`.
2. Copy files in:
   - `docs/prd.md`, `docs/architecture.md`, `docs/memory.md`, `docs/plan.md`
   - `docs/design/GymSync_Class_Diagram.drawio`
   - `docs/design/sequence/*.puml` (all 18 files + `style.iuml`)
   - `docs/deliverables/` (the D3, D4, D5 PDFs and the proposal)
3. Create `CLAUDE.md` in the root with the single line `@docs/memory.md`.
4. Install JDK 17+ and Maven (or use the Maven built into Eclipse/IntelliJ). Check: `java -version`, `mvn -version`.

**Prompt**
```
Read CLAUDE.md, docs/architecture.md sections 1-3, and docs/plan.md Phase 0.
Create the Maven project for GymSync: pom.xml (Java 17, sqlite-jdbc, flatlaf, junit-jupiter,
exec-maven-plugin with main class com.gymsync.App, maven-shade-plugin producing target/gymsync.jar),
.gitignore (target/, data/, exports/, IDE files), the empty package folders from architecture §3,
and App.java that sets FlatLaf and shows an empty 1100x700 window titled "GymSync".
Add a README.md with the run commands. Do not create domain classes yet.
```
**Done when:** `mvn compile` and `mvn exec:java` open an empty window; `mvn test` runs (0 tests).

---

## Phase 1 — Domain model + unit tests

**Prompt**
```
Read CLAUDE.md, docs/architecture.md sections 4, 8 and 11, Appendix A, and docs/prd.md section 5.
Implement every class in packages domain and domain.report exactly as in Appendix A
(User, Member, Trainer, Admin and the other domain classes, Report and its 5 subclasses, plus Ids).
- Fields, operations, parameters, return types as listed; associations as fields named by role names.
- Creator: the classes listed in architecture §8 create their parts.
- Information Expert methods implement the business rules BR-3 to BR-17 from prd.md.
- Only additions from architecture §11. No persistence, UI, controllers or services yet.
- Report.generate(users, attendance) may stay a template-method skeleton calling collectData();
  real collectData() bodies come in Phase 6 (leave a clear TODO).
Write JUnit tests for: MembershipPlan.calculateEndDate, Membership (status/EXPIRED, freeze, renew,
calculateRefund for within-7-days and later), FitnessGoal (validate, isRealistic, getPercentComplete,
getRemaining, estimateFinishDate), WorkoutEntry.getVolume, WorkoutLog totals and calories,
Food.getNutritionFor, MealLog.calculateTotals, NutritionInfo.add, TrainingPlan.validate,
Trainer.hasCapacity, ScheduleEntry.clashesWith, AttendanceRecord.calculateDuration,
User.checkPassword, and getRole()/canCheckIn() called through a User reference for all 3 subclasses.
Then compare your classes with Appendix A line by line and list any differences.
```
**Done when:** `mvn test` green; the comparison lists no missing items; `grep -rn instanceof src` finds nothing.

---

## Phase 2 — Registries, SQLite, seed data

**Prompt**
```
Read CLAUDE.md and docs/architecture.md section 6 (persistence) and §9, plus prd.md section 8.
Implement:
- src/main/resources/schema.sql exactly as in architecture §6.
- persistence/Database (opens data/gymsync.db or a given path, runs schema.sql, transaction helper).
- One store per registry (UserStore, PlanStore, ExerciseStore, FoodStore, TimetableStore,
  AttendanceStore, NotificationStore) with loadAll(...) and saveAll(...) (snapshot save in one transaction).
- The 6 registries from Appendix A with their operations, plus load() and save().
  UserRegistry keeps private typed lists so getAllMembers()/getActiveTrainers() need no casts.
- Ids seeding after load; start-up order from architecture §6.
- persistence/Seeder: if empty, create the demo data in prd.md §8 through normal domain methods,
  then save(). Give Ahmed 6 weeks of workouts, meals, weights, visits, an active goal and an active plan.
- app/AppContext(dbPath) wiring Database, stores and registries.
Tests: save -> reload round trip for each registry using a temp DB file; seeder creates the 7 accounts.
```
**Done when:** tests green; running the app creates `data/gymsync.db`; opening it in *DB Browser for SQLite* shows the demo rows.

---

## Phase 3 — Services, session and the app shell

**Prompt**
```
Read CLAUDE.md, docs/architecture.md sections 7, 10 and 11, and prd.md sections 2 and 8.
Implement:
- service package: IPaymentGateway, PaymentGatewayAdapter, PaymentResult, INotificationService,
  NotificationAdapter, Notification (simulated, online flags, retryFailed, getNotificationsFor).
- controller/GymSyncException and controller/SessionController (login, logout, getInbox, demo toggles).
- app/Session; AppContext creates adapters and exposes newXController() factory methods
  (add them as each controller is written).
- ui: MainFrame (CardLayout, menu bar Account + Demo), LoginPanel (email, password, Login,
  "Register as new member" button that will open UC-01 in Phase 4), MemberHome, TrainerHome,
  AdminHome as sidebar shells with disabled buttons for the use cases, InboxScreen, Dialogs,
  Format, BarChartPanel. Home screen chosen by a Map keyed by user.getRole() - no if/instanceof.
Tests: login success/failure; notify() stores a SENT notification, and FAILED when offline;
payment approved/declined depending on the online flag.
```
**Done when:** you can log in as each demo account, land on the right home, open the inbox, toggle Demo options, log out.

---

## Phase 4 — Member use cases (UC-01 … UC-05)

Do one use case per prompt (five prompts). Template — replace the bracketed parts:

```
Implement UC-[01] [Register and Purchase Membership] end to end.
Read: CLAUDE.md, prd.md §4 UC-[01] and §5, architecture.md §5, §9, §10, §11,
Appendix A entry for [RegistrationController], and docs/design/sequence/[uc01a.puml, uc01b.puml, uc01c.puml].
1. Controller: exactly the SSD events of Appendix A; message order from the .puml;
   break frames -> GymSyncException; save() as in architecture §9.
2. Flow test: call the events in SSD order for the main scenario and for each "Must" extension.
3. Screen: [ui/member/RegisterScreen + dashboard part of MemberHome], one action per SSD event,
   errors shown with Dialogs.error. Enable its sidebar button.
4. Run mvn test. Tell me how to demo it in the app step by step.
```
| Prompt | UC | Controller | `.puml` | Screen | Notes |
|---|---|---|---|---|---|
| 4.1 | 01 | RegistrationController | uc01a, uc01b, uc01c | RegisterScreen, MemberHome dashboard | dashboard also offers "Buy membership" when none is active |
| 4.2 | 02 | GoalController | uc02 | SetGoalScreen | show warning + suggested target for 6b |
| 4.3 | 03 | WorkoutController | uc03 | LogWorkoutScreen | running total volume/calories label |
| 4.4 | 04 | MealController | uc04 | LogMealScreen | recent foods list; day summary vs target |
| 4.5 | 05 | ProgressController | uc05 | ProgressScreen | 30-day default; 4 bar charts; "Record weight" box |

**Done when:** as a new user you can register, pay, set a goal, log a workout and a meal, and see them in My Progress; Demo "gateway offline" makes payment fail (8a).

---

## Phase 5 — Trainer use cases (UC-06, UC-07, UC-05 1a)

Same template, three prompts.

| Prompt | UC | Controller | `.puml` | Screen | Notes |
|---|---|---|---|---|---|
| 5.1 | 06 | PlanController | uc06a, uc06b | AssignPlanScreen | sources NEW / TEMPLATE / COPY_PREVIOUS; day + exercise table; food targets |
| 5.2 | 07 | FeedbackController | uc07 | SendFeedbackScreen | ready-made message buttons; char counter (1000) |
| 5.3 | 05-1a | ProgressController.selectMemberProgress | uc05 | TrainerHome → "Member progress" reuses ProgressScreen | deny unassigned members |

**Done when:** log in as Ali → assign a plan to Ahmed → log in as Ahmed → plan exercises appear in Log Workout "From my plan", notification in inbox; feedback appears in Ahmed's inbox.

---

## Phase 6 — Admin use cases (UC-08 … UC-12)

Same template, five prompts. Do UC-12 first: it makes "present today" data for UC-08.

| Prompt | UC | Controller | `.puml` | Screen | Notes |
|---|---|---|---|---|---|
| 6.1 | 12 | AttendanceController | uc12 | FrontDeskScreen | ID field + Scan; second scan = check-out (2c); show refusal for Ayesha (frozen) |
| 6.2 | 08 | TrainerAssignmentController | uc08a, uc08b | AssignTrainerScreen | trainer table: specialty, members/max, present today |
| 6.3 | 09 | MembershipController | uc09a, uc09b, uc09c | MembershipsScreen | action form shows rules from `getActionRules`; refund PENDING when gateway offline |
| 6.4 | 10 | ScheduleController | uc10 | ScheduleScreen | week grid (JTable: days × entries); repeat WEEKLY_4; clash details |
| 6.5 | 11 | ReportController + 5 `collectData()` | uc11 | ReportsScreen | table + one bar chart; export CSV/TXT to `exports/` |

Report contents (for 6.5): **Membership** – count by status and plan, new memberships in range. **Income** – approved payments in range by method, refunds paid, net. **Attendance** – visits per day, average visit length. **Trainer workload** – per trainer: active members / max, plans created, feedback sent, visits. **Member activity** – per member: workouts, meals logged, visits. Filters: `planId` and `trainerId` (0 = all), `memberGroup` ALL / ACTIVE / INACTIVE.

**Done when:** all admin screens work on the demo data; each report shows rows and exports a file.

---

## Phase 7 — Consistency check and polish

**Prompt**
```
Do a full consistency check of the code against the design.
1. For every class in docs/architecture.md Appendix A: confirm each field and operation exists with the
   same name, parameters and return type. Confirm each association/composition in the appendix's edge
   list exists as a field. Produce docs/consistency-report.md as a table (class, item, status, file:line).
2. For every .puml in docs/design/sequence: confirm the controller method sends the same messages in
   the same order. List differences.
3. OOP audit: grep for instanceof, public non-final fields, public setters not in the diagram,
   if/switch on getRole() or class names. Fix any found.
4. List every code item marked "// addition:" and check it is in architecture.md §11.
5. Fix what is wrong without changing the design. Then mvn test.
```
Then by hand (or with short prompts):
- README: how to run, demo accounts, how to reset data, project structure, where each OOP principle and GRASP pattern is (copy architecture §8 with file paths).
- Optionally update the `.drawio` with the additions from architecture §11 (as a separate colour) so the diagram and code match 1:1 for the viva.

**Done when:** consistency report has no ❌; `mvn package` gives a jar that runs on a fresh machine with Java 17.

---

## Demo script (≈10 minutes, for the viva)

1. **Login as a new user → Register** (UC-01): show 4a with `ahmed@gymsync.pk`, then register properly, pick Quarterly, pay → dashboard + inbox notification. Turn on *Demo → gateway offline*, try buying again → 8a.
2. **Set goal** (UC-02): weight loss 10 kg in 2 weeks → 6b warning → adjust.
3. **Log workout** (UC-03) "Custom" (3a: no plan yet) → watch totals → submit → weekly summary.
4. **Log meal** (UC-04): biryani 2 servings + lassi → day over target → 12a notice.
5. **Login Ahmed → My Progress** (UC-05): charts, goal %, click a chart.
6. **Login Ali (trainer)** → Assign Plan to Ahmed from template (UC-06) → try an unassigned member (2a) → Send Feedback (UC-07) → open Ahmed's progress (1a).
7. **Login Admin** → Front desk: check in Ahmed and trainer Ali, scan Ahmed again to check out (UC-12, 2c), try Ayesha (2b).
8. Assign a trainer to the new member (UC-08): pick Sana (not checked in today → 6a warning, other trainers shown) → pick Ali instead.
9. Memberships: freeze Ahmed 1 month, try freezing again (10b), cancel the new member's membership → refund paid; with gateway offline → refund pending (UC-09).
10. Schedules: add a weekly class, then a clashing one (UC-10 5a, 6a); try trainer Omar, who is on leave (6b).
11. Reports: Income for this month → export CSV (UC-11), try end date before start (6a).
12. Show code: `User` → `Member/Trainer/Admin` overrides used in `AttendanceController.scanId`; `Report.create` + `collectData`; controllers using `IPaymentGateway`.

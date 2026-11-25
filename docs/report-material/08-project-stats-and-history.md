# 08 - Project statistics and history

All numbers were counted from the repository at commit `e5d35f9` by a script. "Lines" = all lines; "code lines" = non-blank lines that are not comments. Files include one `package-info.java` per package.

## Lines of code per package (main)

| Package | Files | Lines | Code lines | Classes | Abstract classes | Interfaces |
|---|---|---|---|---|---|---|
| `com.gymsync` | 1 | 2 | 1 | 0 | 0 | 0 |
| `com.gymsync.app` | 4 | 217 | 160 | 3 | 0 | 0 |
| `com.gymsync.bl` | 1 | 2 | 1 | 0 | 0 | 0 |
| `com.gymsync.bl.controller` | 15 | 1586 | 1222 | 14 | 0 | 0 |
| `com.gymsync.bl.domain` | 27 | 2429 | 1800 | 25 | 1 | 0 |
| `com.gymsync.bl.domain.report` | 7 | 456 | 363 | 5 | 1 | 0 |
| `com.gymsync.bl.registry` | 7 | 480 | 339 | 6 | 0 | 0 |
| `com.gymsync.bl.service` | 7 | 298 | 207 | 4 | 0 | 2 |
| `com.gymsync.db` | 10 | 931 | 784 | 9 | 0 | 0 |
| `com.gymsync.ui` | 9 | 686 | 559 | 8 | 0 | 0 |
| `com.gymsync.ui.admin` | 7 | 698 | 619 | 6 | 0 | 0 |
| `com.gymsync.ui.common` | 2 | 95 | 81 | 1 | 0 | 0 |
| `com.gymsync.ui.member` | 7 | 698 | 610 | 6 | 0 | 0 |
| `com.gymsync.ui.trainer` | 4 | 331 | 290 | 3 | 0 | 0 |
| **total** | 108 | 8909 | 7036 | 90 | 2 | 2 |

## Lines of code per package (tests)

| Package | Files | Lines | Code lines |
|---|---|---|---|
| `com.gymsync.app` | 1 | 176 | 154 |
| `com.gymsync.bl.controller` | 13 | 1151 | 955 |
| `com.gymsync.bl.domain` | 9 | 570 | 448 |
| `com.gymsync.bl.domain.report` | 1 | 28 | 21 |
| `com.gymsync.bl.registry` | 1 | 124 | 104 |
| `com.gymsync.bl.service` | 1 | 95 | 77 |
| **total** | 26 | 2144 | 1759 |

## Counts

| Item | Count | Notes |
|---|---|---|
| Top-level classes (concrete) | 90 | plus 2 nested records (`UserStore.Loaded`, `TimetableStore.Loaded`) |
| Abstract classes | 2 | `User`, `Report` |
| Interfaces | 2 top-level | `IPaymentGateway`, `INotificationService`; plus 2 nested functional interfaces in `Database` (`Work`, `RowReader`) |
| Controllers | 13 | 12 use-case controllers + `SessionController` (+ `GymSyncException` in the same package) |
| Screens | 13 `…Screen` classes (12 use-case screens + `InboxScreen`) + 3 home screens | plus `LoginPanel` and `MainFrame` |
| Database tables | 24 | `src/main/resources/schema.sql` |
| Test classes | 26 | |
| Test methods (`@Test`) | 104 | all pass (`07-testing.md`) |
| SQL statements in code | 28 | 23 SELECT, 1 INSERT helper, 1 DELETE helper, 1 ALTER TABLE, 1 PRAGMA; no UPDATE (see 05) |
| `// addition:` marks | 153 | |

### Screens

- `src/main/java/com/gymsync/ui/admin/AssignTrainerScreen.java`
- `src/main/java/com/gymsync/ui/admin/FrontDeskScreen.java`
- `src/main/java/com/gymsync/ui/admin/MembershipsScreen.java`
- `src/main/java/com/gymsync/ui/admin/ReportsScreen.java`
- `src/main/java/com/gymsync/ui/admin/ScheduleScreen.java`
- `src/main/java/com/gymsync/ui/common/InboxScreen.java`
- `src/main/java/com/gymsync/ui/member/LogMealScreen.java`
- `src/main/java/com/gymsync/ui/member/LogWorkoutScreen.java`
- `src/main/java/com/gymsync/ui/member/ProgressScreen.java`
- `src/main/java/com/gymsync/ui/member/RegisterScreen.java`
- `src/main/java/com/gymsync/ui/member/SetGoalScreen.java`
- `src/main/java/com/gymsync/ui/trainer/AssignPlanScreen.java`
- `src/main/java/com/gymsync/ui/trainer/SendFeedbackScreen.java`
- `src/main/java/com/gymsync/ui/admin/AdminHome.java`
- `src/main/java/com/gymsync/ui/member/MemberHome.java`
- `src/main/java/com/gymsync/ui/trainer/TrainerHome.java`

## Git history

11 commits on branch `master`. Commits per author:

| Author (git) | Commits |
|---|---|
| KashifKhan-659 | 11 |

9 of the 11 commits carry a `Co-Authored-By: Claude` trailer: those commits were created by Claude Code (an AI coding assistant) at the team's request while it implemented the phases of `docs/plan.md`. The first two commits (`setup`, `Phase 1`) have no such trailer. All commits are under the git author `KashifKhan-659`; there are no commits by another git author. The design deliverables in `deliverables/` carry both student IDs (i250574, i250812) in their file names.

| Commit | Date | Message | Stat |
|---|---|---|---|
| `2d71d54` | 2026-11-22 23:23 | setup | 33 files changed, 2260 insertions(+) |
| `62b835c` | 2026-11-22 23:38 | Phase 1 | 48 files changed, 2900 insertions(+), 2 deletions(-) |
| `a754ddb` | 2026-11-25 02:20 | Phase 2: registries, SQLite, seed data | 49 files changed, 2133 insertions(+), 18 deletions(-) |
| `e80bcb8` | 2026-11-25 02:26 | Phase 3: services, session, app shell | 35 files changed, 1017 insertions(+), 19 deletions(-) |
| `f49bad1` | 2026-11-25 02:38 | Phase 4: member use cases UC-01..UC-05 | 30 files changed, 1986 insertions(+), 75 deletions(-) |
| `e64828f` | 2026-11-25 02:45 | Phase 5: trainer use cases UC-06, UC-07, UC-05 1a | 15 files changed, 793 insertions(+), 20 deletions(-) |
| `d343499` | 2026-11-25 02:59 | Phase 6: admin use cases UC-08..UC-12 | 33 files changed, 2114 insertions(+), 41 deletions(-) |
| `95864a2` | 2026-11-25 03:05 | Phase 7: consistency report, README, demo script | 12 files changed, 1314 insertions(+), 25 deletions(-) |
| `a5e5e58` | 2026-11-25 03:49 | UI polish, inbox fix, login improvements | 35 files changed, 597 insertions(+), 216 deletions(-) |
| `baf1253` | 2026-11-25 04:00 | Three-layer packages | 133 files changed, 1221 insertions(+), 1184 deletions(-) |
| `e5d35f9` | 2026-11-25 04:02 | Move App into com.gymsync.app | 8 files changed, 10 insertions(+), 12 deletions(-) |

## Phase-by-phase history (from `docs/memory.md` progress log)

- [x] Phase 0 — Project setup (sqlite-jdbc 3.54.1.0, flatlaf 3.8, junit-jupiter 6.1.3)
- [x] Phase 1 — Domain model + unit tests (39 tests; Appendix A domain + domain.report: 273/273 items match)
- [x] Phase 2 — Registries, SQLite, seed data (48 tests; Appendix A domain + report + registry: 317/317)
- [x] Phase 3 — Services, session, app shell (53 tests; Appendix A incl. service: 344/344; UI smoke: all 7 logins reach the right home)
- [x] Phase 4 — Member use cases UC-01…UC-05 (71 tests; Appendix A incl. 5 controllers: 387/387; UI walk-through: register → 8a → pay → goal → workout → meal → progress)
- [x] Phase 5 — Trainer use cases UC-06, UC-07, UC-05 (1a) (78 tests; Appendix A incl. 7 controllers: 405/405; UI walk-through: Ali assigns plan + feedback → Ahmed sees plan exercises and both notifications)
- [x] Phase 6 — Admin use cases UC-08…UC-12 (97 tests; Appendix A complete: 439/439; UI walk-through of demo steps 7-11; every report shows rows and exports)
- [x] Three-layer packages — `ui`, `bl` (controller, domain, domain.report, registry, service), `db` (was persistence); `app` stays the composition root; package-info.java in every package (104 tests)
- [x] UI polish pass — header band, menu bar on its own row, one accent colour, inbox fix (read flag, full message view), login improvements (104 tests)
- [x] Phase 7 — Consistency check, polish, README, demo script (`docs/consistency-report.md`: 439 items + 80 edges + 216 SD messages, 0 problems; README with demo script; jar is Java 17 bytecode, `java -jar` and `mvn exec:java` checked)

## Decision log (copied from `docs/memory.md`)

Column 1 is the phase: start, P1-P7, UI = UI polish pass, L3 = three-layer package rename.

| Date | Decision | Why |
|---|---|---|
| start | Swing (not JavaFX) | Ships with the JDK; no extra SDK setup. |
| start | SQLite instead of Oracle | No server/install; still JDBC + SQL; D5 hides the DB behind registries, so the design is unchanged. |
| start | Load all data at start-up, snapshot `save()` per registry | Domain methods stay plain Java exactly as in the SDs; tiny data. |
| start | One table per user subclass | Loading needs no type switch. |
| start | External systems simulated, notifications shown in an in-app inbox, Demo menu toggles outages | Supporting actors must be demonstrable without real services. |
| start | Must = main flow + extensions drawn in the D5 SDs; other extensions are "should" | Matches what the diagrams promise. |
| P1 | "New" constructors are package-private where a domain Creator makes the object (Membership, Payment, Goal, logs, plans...); public where a registry or controller does (Member, Trainer, Admin, MembershipPlan, Exercise, Food, GymArea, ScheduleEntry, AttendanceRecord). Constructors take their id from `Ids.next`. | Creator stays enforced; tests sit in the same package. |
| P1 | Composition parts keep a back-reference named by the whole's role (`Payment.membership`, `Refund.payment`, `WorkoutEntry.log`, `MealItem.mealLog`, `PlanExercise.plan`). | §4 rule: role name = field at the other end. |
| P1 | Domain rule violations throw `IllegalArgumentException` / `IllegalStateException` with a user-facing message (bad sets/reps, portion ≤ 0, empty workout/meal, plan dates, check-out before check-in). Controllers turn them into `GymSyncException`. | Domain may not import `controller`. |
| P1 | `FitnessGoal.activate()` sets `flaggedForTrainer = !isRealistic()`. | UC-02 6b without a new setter. |
| P1 | `Membership.getStatus()` derives EXPIRED and ends a freeze after `frozenUntil` when asked. `TrainerAssignment` end date is exclusive. | BR-4/BR-6, no background jobs; a closed assignment stops counting the same day. |
| P1 | Password hash stored as `salt:sha256(salt + password)` (hex). | BR-1. |
| P2 | `Database` opens a new connection per load/save (one transaction each); no long-lived connection. | Simple; temp DB files can be deleted in tests on Windows. |
| P2 | Restore constructors attach the part to its whole via package-private `attach(...)`; `MealItem`/`PlanExercise` have one public constructor that attaches itself (used by both the Creator and stores). | No public adders beyond the diagram. |
| P2 | Stores receive lookups as `IntFunction` (e.g. `findPlan`), never registries. | Keeps `db` → `domain` + JDBC only (Seeder is the one exception: it drives the registries, as architecture §6 says). |
| P2 | Seeder uses restore constructors only for the seeded payments (past payment dates) and Ahmed's goal (past `createdOn`, so the finish date can be estimated). Everything else goes through domain methods. | Domain methods stamp "today". |
| P2 | Demo data: nobody is checked in today (UC-12 demo starts clean); Ali's and Sana's past visits exist, so UC-08 "present today" depends on the front desk. | Matches the demo script order. |
| P2 | Shaded jar manifest has `Enable-Native-Access: ALL-UNNAMED`. | Silences sqlite-jdbc's native-load warning on Java 22+; ignored on 17. |
| P3 | `NotificationAdapter.notify` saves on every call; `retryFailed()` runs at start-up (after `load()`), so "offline" messages become SENT on the next run. Notifications are newest first. | Architecture §7; no background threads. |
| P3 | Gateway transaction ids are `TX-<n>` / `RF-<n>` from a counter started at a time-based number (not persisted). | Unique enough for a demo; nothing looks them up. |
| P3 | `SessionController` keeps the user in `app.Session`; `AppContext.newSessionController()` gives `MainFrame` one for the whole run. Use-case controllers will read the user from the same `Session`. | §11.2. |
| P3 | Home screen chosen by `Map<String, Function<User, JComponent>>` keyed by `getRole()` in `MainFrame`. The three homes are small, separate classes (sidebar of disabled buttons + welcome); each phase enables its buttons. | Polymorphism rule; no shared base class needed yet. |
| P3 | Inbox opens in a `JOptionPane` dialog (Account > Inbox). Seeder sends two demo notifications (Ahmed: feedback; Ayesha: frozen). | Inbox is demonstrable on first run. |
| P3 | `BarChartPanel`: one series, colour `#2a78d6` (validated against the FlatLaf light surface), rounded bar tops on a baseline, value in a hover tooltip, "max" label instead of numbers on every bar; uses plain `Graphics` (no cast to `Graphics2D`). | dataviz guidance; cast-free code for the Phase 7 audit. |
| P4 | The `.puml` files are not in the repo; message order was taken from the sequence diagrams in `deliverables/Deliverable 5/I250812_I250574_F.pdf` (pages 21-38, vector text). | Same diagrams as the .puml sources. |
| P4 | Domain exceptions (`IllegalArgumentException`/`IllegalStateException`) are caught in the controller and rethrown as `GymSyncException`; UI calls go through `Dialogs.attempt(...)`. UI parsing (`Form.number/whole/date`) also throws `GymSyncException`. | One error path to the user (architecture §5.2, §10). |
| P4 | `Member.buildProgressSummary` calls `calculate()` (UC-03 weekly summary needs totals); UC-05 then calls `setVisitCount` + `calculate()` again, as drawn. | Both SDs hold; calculating twice is harmless. |
| P4 | Body weight: the latest reading wins; two readings on the same day → the later one. | Bug found by the UC-05 flow test (`Stream.max` kept the first on a tie). |
| P4 | UC-01 retry after 8a creates a new PENDING membership each attempt (as drawn: `addMembership` then `addPayment`); the failed one stays PENDING with a FAILED payment. | Follows the SD; history shows every attempt. |
| P4 | ProgressScreen calls `viewGoalProgress()` right after `selectDateRange` (still SSD order) so the goal is always visible; the weight chart is a line (fitted range, 8px markers) because bars from zero hide an 85-88 kg trend. | Usability; dataviz: bars must start at zero. |
| P4 | UI helpers `Form` (two-column form + parsing) and `Dialogs.attempt`; combo boxes read with `getItemAt(getSelectedIndex())`. | Less boilerplate across six screens; no casts. |
| P5 | UC-06 `confirmAssignment` schedules the plan; a plan starting today becomes ACTIVE the next time `getCurrentPlan()` is asked (BR-20), which is immediately in practice (Log Workout, dashboard). 10a (ask "replace now or later") is not built: the new plan always replaces the old one on its start date. | Matches the SD note "on the start date p.activate()". |
| P5 | `setFoodTargets` is called for every plan type (workout-only plans pass 0s); a failing `validate()` is break 8a with one message listing the BR-13 rules. `confirmAssignment` re-checks `validate()`. | The SD has one validate() after food targets; the domain gives only a boolean. |
| P5 | Feedback and plan notifications carry the content ("…sent you feedback (meals, suggestion): <message>"), so the member reads feedback in the inbox. | The member UI has no separate feedback screen. |
| P5 | Ready-made feedback messages (3 per type) live in `FeedbackController` (step 6 returns them). | The SD returns readyMadeMessages from the system. |
| P5 | Trainer progress view reuses `ProgressScreen` with `onSetGoal = null` (no goal link, no "Record weight"). | One screen for UC-05; privacy by role. |
| P6 | `Member.assignTrainer` closes the old assignment with `close(today)` (SD uc08b), not on the new start date. | Follows the SD. |
| P6 | UC-08 6a: once a selected trainer is refused (absent or full), the confirmed trainer counts as a substitute and a reason is required and stored in `TrainerAssignment.reason`. | "The Admin selects a substitute and the reason is recorded." |
| P6 | UC-12 2b message uses `getStatusText()`: membership status for members, account status for trainers, found with `findMemberById`/`findTrainer` (no type check). | The SD shows the status on refusal. |
| P6 | UC-09: CANCEL is allowed only when BR-5 offers it; SUSPEND/CANCEL need a reason; step 8 shows the refund due (CANCEL) or the charge (RENEW). Freeze pushes the end date, so a later CANCEL refunds the unused share of the longer period. | Rules shown before confirming; BR-6/BR-8 as written. |
| P6 | UC-10 cancel (3a) marks the entry CANCELLED (kept in the timetable, shown struck through) instead of `removeEntry`. | Keeps history; cancelled entries never clash (BR-16). |
| P6 | UC-11: each `generateReport` adds a new report to `Admin.reports` (history saved); `exportReport(format)` exports the last generated one to `exports/<type>_<id>.csv/.txt`. Attendance report ignores the member filters (it counts every visit). Trainer workload lists all trainers (any status). | Appendix A signature; simple filters. |
| P7 | `docs/consistency-report.md` is generated by `tools/consistency.py` (Python + pypdf): Appendix A items and edges by regex over the source, SD messages from the D5 PDF text checked against each controller method (in order / private helper / sent inside a callee). Re-run it after any change instead of editing the report. | A reproducible check is worth more than a hand-ticked table. |
| P7 | Private refund helper in `MembershipController` renamed `payRefund` (it clashed with the adapter's drawn private `refund()`). | Unambiguous SD check. |
| P7 | AssignPlanScreen also takes a typed member ID, so UC-06 2a (unassigned member → denied) can be shown in the demo. | The member list only offers assigned members. |
| P7 | The shaded jar is written to `target/gymsync.jar` via `outputFile` (plain jar is `gymsync-1.0.0.jar`); module-info and dependency manifests are filtered out. | A second `mvn package` without `clean` used to shade the fat jar into itself; no more shade warnings. |
| P7 | Never edit source files with Windows PowerShell `Get-Content`/`Set-Content` (5.1 reads UTF-8 as ANSI: "§" became "Â§" and a BOM was added). Use the editor tools. | Happened once in Phase 7; fixed by restoring from git. |
| L3 | Packages renamed to show the three layers: `com.gymsync.ui`, `com.gymsync.bl.{controller, domain, domain.report, registry, service}`, `com.gymsync.db` (was `persistence`). Moved with `git mv`; package names rewritten by script; no class, method or behaviour changed. `App` moved to `com.gymsync.app` too (pom main class `com.gymsync.app.App`), next to `AppContext` and `Session`. Appendix A headings keep the design names (`controller`, `domain`, ...), as the design is not changed. | Layers visible in the package tree; layer rules unchanged. |
| UI | Root cause of FAILED inbox messages: `notify()` marks FAILED only while Demo > "Notification service offline" is on; the flag was on in that run (not saved: every start is online), and `retryFailed()` ran only at the next start-up, so messages stayed FAILED all session, and the inbox showed the raw status. Fix: retry when switched back online and after login (and at start-up as before); the Demo menu shows the adapters' real state; the header shows "Demo: ... offline" while a switch is on; the inbox hides the status. The feedback/plan itself was always saved (UC-07 9a). | Seen in data/gymsync.db: notifications 4-5 FAILED, feedback and plan rows present. |
| UI | `Notification.read` (column `is_read INTEGER NOT NULL DEFAULT 0`; `Database` runs `ALTER TABLE` when an older file lacks it). Unread = bold; opening a message (selecting its row) marks it read through `SessionController.markRead` (receiver only). | Needed for "unread in bold"; old databases keep working (tested). |
| UI | Inbox sort: sent time, then notification id (both newest first). | Same clock tick on Windows made the order flaky (a test failed 1 run in 3). |
| UI | Look: `ui/Theme` (FlatLaf, `TitlePane.menuBarEmbedded=false`, accent #2a78d6 = chart colour, Button.arc 12, Table.rowHeight 28 + zebra + bold header), `ui/HomeScreen` (shared sidebar of toggle buttons with the open screen in the accent colour, content in a card), header band in `MainFrame` (dark accent #1b4f8f, "GymSync" left, "name - Role" right). Each screen's confirming button uses `Theme.primary`. | One look for all roles; UI classes are not in the class diagram. |
| UI | Login: FlatLaf reveal button on password fields (login and register), Enter in either field logs in, "Remember me" checkbox is display only (no logic, nothing stored). | As requested. |
| UI | `docs/design/sequence/uc07.puml` does not exist in the repo; UC-07 9a was checked against the D5 PDF (page 30). | Same source as Phase 5. |
| P6 | Screenshot clipping of form labels is an off-screen rendering artifact; live label widths equal their preferred widths (checked). `Form` labels also get min size = preferred and full-width rows carry no weight. | Avoid chasing a non-bug. |

## Problems we ran into and how they were solved

| Problem | How it showed | Fix | Where |
|---|---|---|---|
| Same-day body weight ignored | UC-05 flow test: after recording 84 kg the current value stayed 85 (`Stream.max` keeps the first of equal dates) | Latest reading wins; equal dates take the later one | `bl/domain/Member.java` `latestWeight()`; decision P4 |
| Flaky inbox order | `AdapterTest` failed about 1 run in 3: two notifications with the same clock tick came out in creation order | Sort by sent time, then notification id | `bl/service/NotificationAdapter.java` `getNotificationsFor`; decision UI |
| Notifications FAILED for the receiver | Live DB had notifications 4-5 FAILED while feedback/plan were saved | Retry when the service is switched back online and after login; header warning while a Demo switch is off; status hidden in the inbox | `NotificationAdapter.setOnline`, `SessionController.login`, `MainFrame`; decision UI |
| Fat jar shaded into itself | A second `mvn package` without `clean` re-shaded `gymsync.jar`, giving 157 overlapping-class warnings | Shaded jar written to its own `outputFile`; module-info and manifests filtered | `pom.xml`; decision P7 |
| Source files corrupted by PowerShell | Windows PowerShell 5.1 read UTF-8 as ANSI: "§" became "Â§" and a BOM was added in 6 files | Restored from git, redone with editor tools; rule added to memory.md | decision P7 |
| Ambiguous SD check for UC-09 refund | Private controller helper `refund()` had the same name as the adapter's drawn private `refund()` | Renamed to `payRefund` | `bl/controller/MembershipController.java`; decision P7 |
| Numbers like "2,200" not accepted | Food targets pre-filled with grouping could not be parsed back | `Form.number` strips thousands separators | `ui/Form.java` |
| Misleading seed notification | Seeded text told Ahmed to open My Progress, which does not show feedback | Notification text carries the feedback itself | `db/Seeder.java`; decision P5 |
| UC-06 2a could not be shown | Assign Plan listed only assigned members | Optional "or member ID" field | `ui/trainer/AssignPlanScreen.java`; decision P7 |
| Bars hid the weight trend | Weight 85-88 kg drawn as bars from zero looked flat | Weight chart drawn as a line on a fitted range | `ui/BarChartPanel.java`; decision P4 |
| `.puml` / `.drawio` files missing | Phase prompts expected `docs/design/...` | Message order read from the D5 PDF text (pages 21-38) | decision P4 |
| Jar locked during `mvn clean` | A running GymSync window kept `target/gymsync.jar` open | Clean build run on a copy of the project | (process, not code) |

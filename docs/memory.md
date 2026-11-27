# GymSync — Project Memory (for Claude Code)

> Claude Code loads `CLAUDE.md` from the repo root automatically. Keep this file at `docs/memory.md` and put one line in `CLAUDE.md`: `@docs/memory.md`. Update the **Progress log** and **Decision log** at the end of every phase.

## What this is
GymSync: a Java Swing desktop app for a gym (members, trainers, admin). It is a university SDA project: the code must **match our deliverables exactly** — 12 use cases (D3), domain model + SSDs (D4), class diagram + sequence diagrams with GRASP (D5) — and show encapsulation, abstraction, inheritance and polymorphism.

## Where the truth is
| Need | File |
|---|---|
| What to build, rules, acceptance | `docs/prd.md` (use cases §4, business rules §5) |
| How it is built, packages, DB, allowed additions | `docs/architecture.md` |
| Every class / field / operation (checklist) | `docs/architecture.md` Appendix A (generated from the .drawio) |
| Message order inside each controller method | `docs/design/sequence/ucXX*.puml` — **read the matching file before coding a use case** |
| Original diagram | `docs/design/GymSync_Class_Diagram.drawio` |
| Phases and prompts | `docs/plan.md` |
| Original PDFs | `docs/deliverables/` |

## Stack and commands
Java 17 · Swing + FlatLaf · SQLite via `sqlite-jdbc` · Maven · JUnit 5. No other libraries.
```
mvn compile | mvn test | mvn exec:java | mvn package  (java -jar target/gymsync.jar)
```
DB file: `data/gymsync.db` (git-ignored). Delete it to reset demo data. Exports go to `exports/`.

## Golden rules
1. **Design fidelity.** Class names, field names, operation names, parameter lists and return types come from Appendix A. Do not rename, merge, split or drop any. Role names on associations are field names. Implement every operation, even ones no screen calls yet (e.g. `Feedback.addReply`, `Timetable.removeEntry`) — keep those simple.
2. **Controllers = SSDs.** Each of the 12 controllers has exactly its SSD events as public methods. Inside, follow the `.puml` message order and comment the step (`// SD UC-04 step 10`). A `break` frame = `throw new GymSyncException(msg)`.
3. **Additions only from the list** in `architecture.md` §11. If something else is truly needed, add it to that list and to the Decision log below, mark it in code with `// addition: <reason>`, and keep it tiny.
4. **OOP is graded.**
   - All fields `private` (`protected` only where the diagram shows `#`). No public setters except operations in the diagram. Return lists as read-only copies.
   - `User` and `Report` are `abstract`; `getRole()`, `canCheckIn()`, `collectData()` are abstract and overridden.
   - **Never** use `instanceof`, casts to subclasses, or `if`/`switch` on class type or role to choose behaviour. Use overriding, or a `Map<String, Supplier/Function>` at a boundary (Report.create, role → home screen).
5. **Layers.** Three packages: `ui` → `bl` → `db` (`bl` = `bl.controller`, `bl.domain`, `bl.domain.report`, `bl.registry`, `bl.service`). UI → controllers only. Controllers → domain, registries, service **interfaces**. Domain imports nothing from `ui`, `bl.controller`, `db` or `bl.service`. SQL lives only in `db`. `AppContext` (`com.gymsync.app`) is the only place adapters are constructed.
6. **Persistence.** Registries load everything at start-up and save with a snapshot `save()` (one transaction). Controllers call `save()` at the end of the confirming event (table in architecture §9). IDs from `Ids.next(table)`.
7. **Business numbers** (prices, refund %, limits, formulas) come from `prd.md` §5. Do not invent new ones.
8. **Keep it simple.** No new dependencies, frameworks, threads, generics gymnastics or design patterns that are not in the diagram. Small classes, plain Swing layouts.
9. **Tests before "done".** `mvn test` must pass. Each domain expert method has a unit test; each use case has one flow test that calls the controller events in SSD order (main scenario + drawn extensions).
10. **Don't touch the docs' design** (Appendix A, `.puml`, `.drawio`) unless the user asks.

## Conventions
- Base package `com.gymsync`. Screens are `XxxScreen` in `ui/member|trainer|admin`. One controller instance per screen opening.
- Status values are `String` constants in their class (`Membership.ACTIVE = "ACTIVE"`). Types like goal/plan/report types are also String constants (as in the diagram).
- Money: `double` PKR, shown with `Format.money(x)` → `Rs 4,000`. Dates: `LocalDate`, shown `yyyy-MM-dd`.
- Each class starts with a short Javadoc: its role (e.g. *Information Expert for refunds*), the use cases it serves.
- User-facing messages are plain English and say what to do next.
- Commit after each phase: `git commit -m "Phase N: <summary>"`.

## Progress log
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
- [x] UI restyle — "iron gym" dark theme, red accent, photo login + header band, stat-card dashboard (UI only; 104 tests; jar checked)

## Decision log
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
| UIR | Restyle (supersedes the light look above): FlatDarkLaf with `@background` #1A1A1D, `@foreground` #FFF, `@accentColor` #D81F26. Palette constants in `ui/Theme` only (BACKGROUND #0E0E10, SURFACE #1A1A1D, CARD #222226, BORDER #34343A, RED #D81F26 / hover #F03A40 / pressed #A8141A, TEXT_SECONDARY #B5B5BC, GREEN #3DBE6C, AMBER #F2B134). `Button.default.*` is red, so JOptionPane OK buttons match. Helpers: `primary`, `danger` (outlined red), `wordmark` (HTML label "// GYMSYNC", own design), `pill`/`statusPill` (filled = dark text, ended = red outline + white text, never colour-only), `statCard`, `big`. | One place for colours; no hard-coded colours in screens. |
| UIR | `ui/common/BackgroundPanel`: photo scaled to cover + ~70% black overlay + bottom-up fade, cached per size (built with `BufferedImage.createGraphics()`, no cast). Missing/unreadable image → dark SURFACE→BACKGROUND gradient, never throws. Photos `src/main/resources/images/gym-bg-1.jpg` (login, deadlift) and `gym-bg-2.jpg` (header, dumbbell rack) are Unsplash photos (Unsplash licence). Photo only on login and the 150px header band; forms/tables/charts sit on solid dark. | Readable text; app runs without the images. |
| UIR | Header band (wordmark, "Welcome back, name", role pill) is shown only after login; the Demo offline warning moved to an amber strip at the bottom of the window, so it is also visible on the login screen. `Form` is now one column, label above field, all fields one width (min 280px); `Form.title` draws a short red underline. Rounded custom painting uses `FlatUIUtils.setRenderingHints(g)` (no Graphics2D cast). | Spec "label above field"; aligned fields. |
| UIR | Member dashboard tiles fill the content area (`HomeScreen.showFull`, no scroll): on resize `MemberHome.bestColumns` picks the column count whose tiles are closest to 16:10 and at least 200x100 px; a shorter last row stretches (rows of `GridLayout`), so no holes. | "Adjust to the screen horizontally and vertically." |
| UIR | Not added: confirm dialogs for danger actions — none existed before ("as now"), and adding one changes behaviour. "Cancel selected entry" is only styled `danger`. | UI-only task. |
| P6 | Screenshot clipping of form labels is an off-screen rendering artifact; live label widths equal their preferred widths (checked). `Form` labels also get min size = preferred and full-width rows carry no weight. | Avoid chasing a non-bug. |

## Known gaps / notes
- After changing the Seeder, delete `data/gymsync.db` so the demo data is rebuilt.
- "Register as new member" on the login screen and all home-screen buttons are disabled until their use case is built (Phases 4–6).
- Abandoned DRAFT goals/workouts/meals/plans and unsent feedback stay in memory until restart; `UserStore` does not save them.
- Not done (Should, not drawn): UC-08 4a "pending assignment" (only a message), UC-09 3a "edit plan" (add/remove only), UC-11 6c (large reports), UC-12 2b "approve an exception". UC-09 11a / UC-08 9a are covered by `retryFailed()`.
- Not done (Should, not drawn): UC-03 8a / UC-04 12b "saving fails → keep draft", UC-05 4a "no records → links", UC-05 8a PDF export (out of scope), UC-01 9a is covered by `retryFailed()`.
- Not done (Should, not drawn): UC-06 10a (replace now / after current plan), UC-07 7a (save draft on cancel). UC-06 11a / UC-07 9a are covered by `retryFailed()`.
- Not stored (no field in the diagram): `Payment.markFailed(reason)`, `Refund.markPaid(transactionId)`, `suspend/cancel(reason)`.

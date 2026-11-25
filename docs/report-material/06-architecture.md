# 06 - Architecture

Paths are relative to `src/main/java/com/gymsync/`.

## Three layers

```
 ┌──────────────────────── ui  (Swing + FlatLaf) ────────────────────────┐
 │ MainFrame, LoginPanel, HomeScreen, Theme, Form, Dialogs, Format,       │
 │ BarChartPanel; ui.member / ui.trainer / ui.admin / ui.common screens   │
 └───────────────┬────────────────────────────────────────────────────────┘
                 │ calls system events (SSD operations) only
 ┌───────────────▼──────────────── bl  (business logic) ──────────────────┐
 │ bl.controller   12 use-case controllers + SessionController            │
 │ bl.domain       User, Member, Trainer, Admin, Membership, … (Experts)  │
 │ bl.domain.report Report + 5 subclasses                                  │
 │ bl.registry     6 registries (Pure Fabrication): load(), save()        │
 │ bl.service      IPaymentGateway, INotificationService + adapters       │
 └───────────────┬────────────────────────────────────────────────────────┘
                 │ registries / notification adapter call their stores
 ┌───────────────▼──────────────── db  (data) ────────────────────────────┐
 │ Database (SQLite, transactions), 7 stores, Seeder; schema.sql          │
 └────────────────────────────────────────────────────────────────────────┘
 app  (composition root): App (main), AppContext (wiring, controller factories), Session
```

| Package | Contains | May use (rules, `docs/architecture.md` §2) |
|---|---|---|
| `ui` (+ `member`, `trainer`, `admin`, `common`) | 12 use-case screens + inbox, 3 home screens, login, main window, helpers | `bl.controller`; reads domain objects returned by controllers (getters only) |
| `bl.controller` | `RegistrationController`, `GoalController`, `WorkoutController`, `MealController`, `ProgressController`, `PlanController`, `FeedbackController`, `TrainerAssignmentController`, `MembershipController`, `ScheduleController`, `ReportController`, `AttendanceController`, `SessionController`, `GymSyncException` | `bl.domain`, `bl.registry`, `bl.service` **interfaces** |
| `bl.domain` (+ `report`) | 25 domain classes + `Ids`; `Report` and 5 subclasses | only `bl.domain` (reports may read registries) |
| `bl.registry` | `UserRegistry`, `PlanCatalog`, `ExerciseLibrary`, `FoodCatalog`, `AttendanceRegistry`, `Timetable` | `bl.domain`, `db` |
| `bl.service` | interfaces + `PaymentGatewayAdapter`, `PaymentResult`, `NotificationAdapter`, `Notification` | `bl.domain`, `db` (only `NotificationStore`) |
| `db` | `Database`, `UserStore`, `PlanStore`, `ExerciseStore`, `FoodStore`, `TimetableStore`, `AttendanceStore`, `NotificationStore`, `Seeder` | `bl.domain`, JDBC |
| `app` | `App`, `AppContext`, `Session` | everything (wires the objects) |

### What the import audit found (real cross-package imports)

- **Kept:** no Swing, AWT or `java.sql` import in `bl/`; nothing in `bl/` or `db/` imports `ui`; the domain imports nothing from `bl.controller`, `bl.service` or `db`; controllers import the service **interfaces** plus `PaymentResult` (a value returned by the interface), never `PaymentGatewayAdapter` or `NotificationAdapter` — except `SessionController` (documented exception: Demo toggles and inbox).
- **Allowed exceptions (documented in `docs/architecture.md` §2 and §11):** `db.Seeder` drives the registries to build demo data; `db.NotificationStore` stores `bl.service.Notification`; `bl.domain.report.*` read the registries; `bl.domain.Admin` keeps its `Report` list.
- **Outside the strict rule table:** `ui.MainFrame` and the three home screens import `app.AppContext` (to call its `newXController()` factories, as architecture §5.6 intends); `bl.controller.RegistrationController` and `SessionController` import `app.Session` (the logged-in user); `ui.common.InboxScreen` reads `bl.service.Notification` objects returned by `SessionController.getInbox()`.

## How a call flows

```
Screen button ──► Dialogs.attempt(...) ──► Controller event (bl.controller)
                                             │  1. asks registries for objects (bl.registry)
                                             │  2. calls domain operations (rules live here)
                                             │  3. calls IPaymentGateway / INotificationService
                                             │  4. registry.save()  ──► Store.saveAll ──► Database.transaction
                                             ▼     (DELETE + INSERT of the owned tables, one transaction)
                                   returns a domain object or throws GymSyncException
Screen shows the result (getters only) or the error dialog
```

A new controller object is created every time a screen opens (`AppContext.newXController()`), so state of one use-case run never leaks into the next.

## How the app is wired (`app/AppContext.java`)

`App.main` (`app/App.java`) installs the theme (`ui/Theme.install()`), creates `new AppContext("data/gymsync.db")` and opens `ui/MainFrame`. The `AppContext` constructor:

1. `new Database(dbPath)` — creates the folder, runs `schema.sql`, adds `notifications.is_read` if missing.
2. Creates the registries with their stores, passing lookups instead of registries: `new UserRegistry(new UserStore(db), planCatalog::findPlan, exerciseLibrary::findExercise, foodCatalog::findFood)`, `new Timetable(new TimetableStore(db), users::findTrainer)`, `new AttendanceRegistry(new AttendanceStore(db), users::findUser)`, `new NotificationAdapter(new NotificationStore(db), users::findUser)`.
3. The only `new PaymentGatewayAdapter()` in the code (field initializer, line 51).
4. Loads in order: plans, exercises, foods, users, timetable, attendance, notifications; then `notifier.retryFailed()`.
5. If there are no members: `Seeder.seed(...)` (demo data, then every `save()`).
6. Factory methods for the UI: `newSessionController()`, `newRegistrationController()`, `newGoalController()`, `newWorkoutController()`, `newMealController()`, `newProgressController()`, `newTrainerProgressController()`, `newPlanController()`, `newFeedbackController()`, `newAttendanceController()`, `newTrainerAssignmentController()`, `newMembershipController()`, `newScheduleController()`, `newReportController()`. They look up the logged-in member/trainer/admin **by id** (`users.findMemberById`, `findTrainer`, `findAdmin`), never by casting the `User`.

## Worked example end to end — UC-09: cancel a membership with a refund

Scenario (verified in the UI run, `07-testing.md`): admin opens **Memberships**, picks Zara's ACTIVE Quarterly membership (started today, paid Rs 11,000 by card), chooses **CANCEL**, enters a reason and clicks **Confirm**.

| # | Layer / class | What happens |
|---|---|---|
| 1 | `ui/admin/MembershipsScreen` | **Open membership** → `controller.selectMembership(id)`; the screen shows the plan, dates, payments and the actions from `getAvailableActions()` (BR-5 for ACTIVE: CHANGE_PLAN, RENEW, FREEZE, SUSPEND, CANCEL). |
| 2 | `MembershipsScreen` → `MembershipController.selectAction("CANCEL")` | returns `Membership.getActionRules("CANCEL")` + "Refund due now: Rs 11,000." (from `Membership.calculateRefund()`). |
| 3 | `MembershipsScreen` → `MembershipController.confirmAction(id, "CANCEL", reason, …)` | checks the membership/action were selected and the reason is not blank. |
| 4 | `bl/domain/Membership.calculateRefund()` | Information Expert, BR-8: started 0 days ago ≤ 7 → full amount of the last APPROVED payment = 11,000. |
| 5 | `Membership.cancel(reason)` | status → CANCELLED. |
| 6 | `MembershipController.payRefund(11000)` (private, SD UC-09 Part 3) | `membership.getLastPayment()` → `payment.createRefund(11000)` (Creator; new `Refund`, status PENDING) → `payment.getTransactionId()` |
| 7 | `IPaymentGateway.processRefund(txId, 11000)` → `bl/service/PaymentGatewayAdapter` | simulated gateway: online → logs `[Gateway GYMSYNC-001] refund …` to the console and returns `PaymentResult(approved, "RF-…")`; offline → `PaymentResult(false, …, "Payment gateway did not respond")`. |
| 8 | `Refund.markPaid(…)` or `Refund.markPending()` | PAID when approved, PENDING when rejected / no response (10a). |
| 9 | `INotificationService.notify(member, "Your membership was updated (cancel): status CANCELLED, ends …. Refund Rs 11,000 is paid.")` → `NotificationAdapter` | creates a `Notification` (channel IN_APP), marks it SENT (or FAILED when the Demo switch is off), and saves it at once (`NotificationStore.saveAll`). |
| 10 | `users.save()` → `db/UserStore.saveAll` → `Database.transaction` | one transaction: DELETE all rows of the 17 user-owned tables, INSERT the current objects (the membership row now CANCELLED, the new `refunds` row PAID). |
| 11 | back in the screen | dialog "Done. Status CANCELLED, ends 2027-02-25. / Refund Rs 11,000: PAID."; the membership is reopened and now offers no actions. |

## Simulated external systems and the Demo menu

**Payment gateway** — `bl/service/PaymentGatewayAdapter.java` implements `IPaymentGateway`. `processPayment` / `processRefund` return an approved `PaymentResult` with a transaction id `TX-<n>` / `RF-<n>` (a counter started from the clock, not saved) and print a line to the console (private `authorize` / `refund`). When switched offline they return `approved = false` with the reason "Payment gateway did not respond". No card data is stored (BR-1).

**Notification service** — `bl/service/NotificationAdapter.java` implements `INotificationService`. `notify(user, message)` creates a `Notification` (channel `IN_APP`), "sends" it (console line `[Notify IN_APP] …`) and marks it SENT; when offline it is marked FAILED. Every notification is saved immediately. FAILED ones are sent again by `retryFailed()`: at start-up, right after a login, and as soon as the service is switched back online. The receiver reads them in **Account → Inbox**; the delivery status is not shown there.

**Demo menu** — `ui/MainFrame.java`: **Demo → Payment gateway offline** and **Demo → Notification service offline** are check boxes. They call `SessionController.setPaymentGatewayOnline(...)` / `setNotificationsOnline(...)`, which call `setOnline(...)` on the adapters. The boxes show the adapters' real state; both start **online** at every launch (the flag is not saved). While a switch is off, the header band shows "Demo: payments offline" / "Demo: notifications offline". This is how extensions UC-01 8a and UC-09 10a are demonstrated.

## UI shell

- `ui/MainFrame.java`: one window (1180 × 760). Menu bar on its own row (Account, Demo); dark header band with "GymSync" and "<name> - <Role>"; a `CardLayout` with the login card, the register card and the role home.
- `ui/HomeScreen.java`: sidebar of toggle buttons (the open screen is shown in the accent colour) and a content area that shows one screen in a card.
- `ui/Theme.java`: FlatLaf light, accent `#2a78d6`, rounded buttons, 28 px table rows with zebra stripes and bold headers.

# GymSync

A Java Swing desktop app for a gym: members register, buy memberships, set goals and log workouts and meals; trainers assign plans and send feedback; the admin runs the front desk, trainer assignments, memberships, the timetable and reports. SDA semester project (Section F: Huzaifa Raheem i250574, Kashif Khan i250812). The code follows the D3 use cases, the D4 SSDs and the D5 class and sequence diagrams.

## Run it

Needs **JDK 17 or newer** and **Maven 3.9+** (or the Maven built into IntelliJ / Eclipse / VS Code).

```
mvn compile                    # build
mvn test                       # 97 unit and flow tests
mvn exec:java                  # run the app
mvn package                    # build target/gymsync.jar
java -jar target/gymsync.jar   # run the jar (no Maven needed on that machine, only Java 17+)
```

On first start the app creates `data/gymsync.db` (SQLite) and fills it with demo data. **To reset the demo data, close the app and delete `data/gymsync.db`.** Exported reports go to `exports/`.

## Demo accounts

| ID | Role | Email | Password | What it shows |
|---|---|---|---|---|
| 1 | Admin | admin@gymsync.pk | admin123 | front desk, assignments, memberships, timetable, reports |
| 2 | Trainer (strength) | ali.trainer@gymsync.pk | trainer123 | has Ahmed and Ayesha |
| 3 | Trainer (cardio) | sana.trainer@gymsync.pk | trainer123 | has Bilal |
| 4 | Trainer (yoga, ON_LEAVE) | omar.trainer@gymsync.pk | trainer123 | refused at the front desk and in schedules |
| 5 | Member | ahmed@gymsync.pk | member123 | 6 weeks of workouts, meals, weights and visits; active goal and plan |
| 6 | Member (FROZEN) | ayesha@gymsync.pk | member123 | refused at the front desk |
| 7 | Member (EXPIRED) | bilal@gymsync.pk | member123 | can renew or buy a new membership |

The IDs are what the front desk scans. The **Demo** menu simulates the external systems being down: *Payment gateway offline* (payments fail, refunds stay pending) and *Notification service offline* (messages are kept as FAILED and sent at the next start). **Account > Inbox** shows each user's notifications.

## Demo script (about 10 minutes)

1. **Register (UC-01).** On the login screen click *Register as new member*. Try `ahmed@gymsync.pk` as the email: refused (4a). Register properly, pick *Quarterly*. Turn on *Demo > Payment gateway offline*, click *Confirm payment*: it fails and the membership stays inactive (8a). Turn it off and pay again: the dashboard shows the receipt and status; the inbox has the confirmation.
2. **Set goal (UC-02).** In *My Progress* record a weight (e.g. 80). In *Set Fitness Goal* choose WEIGHT_LOSS, target 70 in 2 weeks: warning and a safer target (6b). Confirm to keep it (it is marked for the trainer), or use the safer target.
3. **Log workout (UC-03).** Only *Custom workout* is offered (3a: no plan yet). Add two exercises and watch the total volume and calories; submit to see the weekly summary.
4. **Log meal (UC-04).** Lunch: search *biryani*, 4 servings; add *lassi*; confirm: the day passes the 2,000 kcal target, so a notice is shown and the meal is still saved (12a).
5. **Progress (UC-05).** Log in as Ahmed, open *My Progress*: totals, four charts (click one for the records), goal % complete and expected finish date.
6. **Trainer (UC-06, UC-07, UC-05 1a).** Log in as Ali. *Assign Plan*: type member ID 7 (Bilal) → access denied (2a); pick Ahmed, type BOTH from TEMPLATE, add an exercise, set food targets (try 900 kcal → rejected, 8a), confirm. *Send Feedback* to Ahmed with a ready-made message. *Member Progress* → Ahmed.
7. **Front desk (UC-12).** Log in as Admin. Scan 5 (Ahmed): confirm identity, check in. Scan 2 (Ali): check in. Scan 5 again: it becomes a check-out (2c). Scan 6 (Ayesha): refused, FROZEN (2b).
8. **Assign trainer (UC-08).** Search the new member. View trainers: Sana is not present today. Select Sana → warning (6a) with Ali offered; select Ali, write the reason, confirm. Member and trainer are notified.
9. **Memberships (UC-09).** Ahmed: FREEZE for one month; afterwards FREEZE is no longer offered (10b). New member: CANCEL → full refund (within 7 days), PAID. With the gateway offline, cancel Ayesha → refund PENDING (10a). *Membership Plans* at the bottom adds or removes plans (3a).
10. **Schedules (UC-10).** *Add entry*: CLASS with Sana in Studio A, repeat WEEKLY_4 → 4 entries (5a). Submit the same slot again → clash details (6a). Choose Omar → on leave, other trainers suggested (6b).
11. **Reports (UC-11).** INCOME for the last 30 days → table, totals, chart; export CSV. Set the end date before the start date → error (6a).
12. **Code.** `User` → `Member`/`Trainer`/`Admin` overrides of `canCheckIn()` used in `AttendanceController.scanId`; `Report.create` + `collectData()`; controllers holding only `IPaymentGateway` / `INotificationService`.

## Project structure

```
src/main/java/com/gymsync/
  App.java                     entry point (FlatLaf, AppContext, MainFrame)
  app/                         AppContext (composition root, controller factories), Session
  bl/controller/                  12 use-case controllers (one public method per SSD event) + SessionController
  bl/domain/                      User, Member, Trainer, Admin and the other domain classes (Information Experts)
  bl/domain/report/               Report and its 5 subclasses
  bl/registry/                    6 Pure Fabrication registries (load everything, snapshot save)
  bl/service/                     IPaymentGateway, INotificationService and their simulated adapters
  db/                 Database (SQLite), one store per registry, Seeder (demo data)
  ui/                          MainFrame, LoginPanel, shared Swing helpers; ui/member|trainer|admin|common screens
src/main/resources/schema.sql  database schema
src/test/java/com/gymsync/     domain unit tests, one flow test per use case, persistence and adapter tests
docs/                          prd.md, architecture.md (Appendix A = class checklist), plan.md, memory.md,
                               consistency-report.md (code vs design, generated by tools/consistency.py)
deliverables/                  D3, D4, D5 PDFs
```

## Where the OOP principles and GRASP patterns are

| Principle / pattern | Where |
|---|---|
| Encapsulation | All fields private (protected only where the diagram shows `#`, e.g. [User](src/main/java/com/gymsync/bl/domain/User.java)); lists returned as read-only copies; state changes only through named operations such as `Membership.freeze`, `FitnessGoal.markReplaced` |
| Abstraction | abstract [User](src/main/java/com/gymsync/bl/domain/User.java), abstract [Report](src/main/java/com/gymsync/bl/domain/report/Report.java), interfaces [IPaymentGateway](src/main/java/com/gymsync/bl/service/IPaymentGateway.java), [INotificationService](src/main/java/com/gymsync/bl/service/INotificationService.java) |
| Inheritance | `Member`/`Trainer`/`Admin extends User`; five reports `extends Report` (e.g. [IncomeReport](src/main/java/com/gymsync/bl/domain/report/IncomeReport.java)); the adapters implement the interfaces |
| Polymorphism | `canCheckIn()` called on a `User` in [AttendanceController.scanId](src/main/java/com/gymsync/bl/controller/AttendanceController.java); `Report.generate()` calls the abstract `collectData()`; `Report.create(type)` picks the subclass from a map; [MainFrame](src/main/java/com/gymsync/ui/MainFrame.java) picks the home screen from a map keyed by `getRole()`. No `instanceof` and no `if`/`switch` on type anywhere ([consistency report §3](docs/consistency-report.md)) |
| Controller | the 12 classes in [bl/controller/](src/main/java/com/gymsync/bl/controller/), e.g. [RegistrationController](src/main/java/com/gymsync/bl/controller/RegistrationController.java); step numbers of the sequence diagrams are commented in each method |
| Creator | [Member](src/main/java/com/gymsync/bl/domain/Member.java) creates Membership, FitnessGoal, WorkoutLog, MealLog, TrainerAssignment, ProgressSummary; Membership → Payment → Refund; WorkoutLog → WorkoutEntry; MealLog → MealItem; [Trainer](src/main/java/com/gymsync/bl/domain/Trainer.java) → TrainingPlan, Feedback; TrainingPlan → PlanExercise; registries create what they hold |
| Information Expert | `Membership.calculateRefund()`, `MembershipPlan.calculateEndDate()`, `WorkoutEntry.getVolume()`, `Food.getNutritionFor()`, `FitnessGoal.getPercentComplete()`, `ScheduleEntry.clashesWith()`, `Trainer.hasCapacity()`, `AttendanceRecord.calculateDuration()` |
| Pure Fabrication | the 6 classes in [bl/registry/](src/main/java/com/gymsync/bl/registry/) and the stores in [db/](src/main/java/com/gymsync/db/) |
| Indirection, Protected Variations | controllers use only `IPaymentGateway` / `INotificationService`; [AppContext](src/main/java/com/gymsync/app/AppContext.java) is the only place the adapters are created |
| Low Coupling, High Cohesion | the layer rules in `docs/architecture.md` §2: `ui` → `bl` (controllers → domain, registries, service interfaces) → `db`; SQL only in `db` |

## Checks

- `mvn test`: domain rules (business rules BR-1 to BR-20), one flow test per use case (main scenario and the extensions drawn in the sequence diagrams), save/reload round trip, adapters.
- [docs/consistency-report.md](docs/consistency-report.md): every Appendix A class, field, operation and association (439 + 80 items), every sequence-diagram message (216), the OOP audit and every `// addition:` (all listed in architecture §11). 0 problems.

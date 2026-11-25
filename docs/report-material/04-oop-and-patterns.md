# 04 - OOP principles and design patterns

All snippets are copied from the code (line numbers in the heading); paths are relative to `src/main/java/com/gymsync/`.

## 1. OOP principles

### Encapsulation

**a) Private state, changed only through named operations.** All domain fields are `private` (or `protected` where the class diagram shows `#`). `Membership` has no setters for its status or dates; they change only through `activate`, `freeze`, `renew`, `suspend`, `cancel`, `changePlan`.

**b) Read-only views of internal lists** — `bl/domain/Member.java:244-245`
```java
    public List<TrainingPlan> getPlans() {
        return List.copyOf(plans);
    }
```
Every list getter in the domain and registries returns `List.copyOf(...)`, so callers cannot add to or remove from the internal list.

**c) Creator-only constructors.** Objects that must be created by their "whole" have package-private constructors, e.g. `Membership(Member, MembershipPlan)` is only reachable through `Member.addMembership` (`bl/domain/Member.java:76-80`, shown under Creator). The UI never calls a state-changing domain method; it calls controllers (checked in `06-architecture.md`).

### Abstraction

**a) Abstract `User`** — `bl/domain/User.java:13-20, 90-92`
```java
public abstract class User {

    protected int userId;
    protected String name;
    protected String email;
    protected String phone;
    protected String passwordHash;
    protected String photoPath;
    ...
    public abstract String getRole();

    public abstract boolean canCheckIn();
}
```
**b) Abstract `Report`** with the abstract step `collectData` — `bl/domain/report/Report.java:109`
```java
    protected abstract void collectData(UserRegistry users, AttendanceRegistry attendance);
```
**c) Interfaces for the external systems** — `bl/service/IPaymentGateway.java` (`processPayment`, `processRefund`) and `bl/service/INotificationService.java` (`notify`). Controllers only know these interfaces.

### Inheritance

| Parent | Children | Files |
|---|---|---|
| `User` (abstract) | `Member`, `Trainer`, `Admin` | `bl/domain/Member.java:13` `public class Member extends User {`, `Trainer.java:10`, `Admin.java` |
| `Report` (abstract) | `MembershipReport`, `IncomeReport`, `AttendanceReport`, `TrainerWorkloadReport`, `MemberActivityReport` | `bl/domain/report/IncomeReport.java:16` `public class IncomeReport extends Report {` |
| `IPaymentGateway`, `INotificationService` (interfaces) | `PaymentGatewayAdapter`, `NotificationAdapter` | `bl/service/PaymentGatewayAdapter.java:7` `public class PaymentGatewayAdapter implements IPaymentGateway {` |
| `ui/HomeScreen` (UI base class) | `MemberHome`, `TrainerHome`, `AdminHome` | `ui/member/MemberHome.java` `extends HomeScreen` |

### Polymorphism

**a) The same call, three behaviours.** Each subclass overrides `canCheckIn()` (BR-17):
```java
// bl/domain/Member.java:72-74
    public boolean canCheckIn() {
        return getActiveMembership() != null;
    }
// bl/domain/Trainer.java:58-60
    public boolean canCheckIn() {
        return ACTIVE.equals(status);
    }
// bl/domain/Admin.java:38-40
    public boolean canCheckIn() {
        return true;
    }
```
**Polymorphic call through the parent type** — `bl/controller/AttendanceController.java:36-49` (UC-12 front desk; `u` is a `User`, never cast):
```java
        User u = users.findUser(personId);
        ...
        if (open == null) {
            u.getRole();
            boolean allowed = u.canCheckIn(); // polymorphism, no type check
            if (!allowed) { // break 2b
                throw new GymSyncException("Check-in refused for " + u.getName() + ": " + getStatusText()
                        + ". Send the member to Memberships to renew.");
            }
        }
```
(`u.getRole()` is called because the sequence diagram draws it; its result is not used.) The test `UserTest.roleAndCheckInArePolymorphic` builds a `List<User>` of two members, two trainers and an admin and checks `getRole()` and `canCheckIn()` through the `User` reference.

**b) Template method + overriding** — `Report.generate` calls the abstract `collectData`, which each of the five subclasses overrides (`bl/domain/report/Report.java:100-107`, shown under Template Method).

**c) Choosing a home screen without type checks** — `ui/MainFrame.java:43` and `:96`
```java
    private final Map<String, Function<User, JComponent>> homes;
    ...
        home = homes.get(user.getRole()).apply(user);
```

## 2. GRASP patterns

### Controller
One controller per use case receives the system events (one public method per SSD event): 12 classes in `bl/controller/` (+ `SessionController` for login, inbox and the Demo menu). Example — `bl/controller/RegistrationController.java:77-95` (UC-01 steps 7-9, abbreviated):
```java
    public Payment confirmPayment(int planId, String paymentMethod) {
        ...
        Membership ms = member.addMembership(selectedPlan);
        Payment p = ms.addPayment(total, paymentMethod);
        PaymentResult result = paymentGateway.processPayment(total, paymentMethod);
        if (!result.isApproved()) { // break 8a
            p.markFailed(result.getReason());
            users.save(); // the failed payment is recorded
            throw new GymSyncException("Payment failed: " + result.getReason()
                    + ". Your membership is not active yet. Try again.");
        }
        p.markApproved(result.getTransactionId());
        ms.activate(LocalDate.now());
        ...
```
The controller only coordinates; the rules sit in the domain classes it calls.

### Information Expert
**a)** `Membership` owns its dates and payments, so it calculates the refund (BR-8) — `bl/domain/Membership.java:194-206`
```java
    public double calculateRefund() {
        Payment paid = getLastPayment();
        if (paid == null || startDate == null) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        if (ChronoUnit.DAYS.between(startDate, today) <= FULL_REFUND_DAYS) {
            return paid.getAmount();
        }
        double totalDays = ChronoUnit.DAYS.between(startDate, endDate);
        double unusedDays = Math.max(0, ChronoUnit.DAYS.between(today, endDate));
        return totalDays <= 0 ? 0 : unusedDays / totalDays * paid.getAmount() * (1 - REFUND_FEE);
    }
```
**b)** `WorkoutEntry.getVolume()` — `bl/domain/WorkoutEntry.java:34-36`: `return sets * reps * weight;`
**c)** `ScheduleEntry.clashesWith` (BR-16) — `bl/domain/ScheduleEntry.java:56-63`
```java
    public boolean clashesWith(ScheduleEntry other) {
        if (other == this || CANCELLED.equals(status) || CANCELLED.equals(other.status) || !date.equals(other.date)) {
            return false;
        }
        boolean overlaps = startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
        boolean sameTrainer = leader != null && leader == other.leader;
        return overlaps && (area == other.area || sameTrainer);
    }
```
Others: `Trainer.hasCapacity()` (`bl/domain/Trainer.java:82-84`), `MembershipPlan.calculateEndDate`, `Food.getNutritionFor`, `FitnessGoal.getPercentComplete/isRealistic`, `AttendanceRecord.calculateDuration`.

### Creator
The "whole" creates its parts and keeps them:
```java
// bl/domain/Member.java:76-80
    public Membership addMembership(MembershipPlan plan) {
        Membership membership = new Membership(this, plan);
        memberships.add(membership);
        return membership;
    }
// bl/domain/Membership.java:108-112
    public Payment addPayment(double amount, String method) {
        Payment payment = new Payment(this, amount, method);
        payments.add(payment);
        return payment;
    }
```
Also: `Payment.createRefund` → `Refund`; `WorkoutLog.addEntry` → `WorkoutEntry`; `MealLog.addItem` → `MealItem`; `Trainer.createPlan` → `TrainingPlan`; `Trainer.createFeedback` → `Feedback`; `TrainingPlan.addPlanExercise` → `PlanExercise`; `Member.buildProgressSummary` → `ProgressSummary`; registries create what they hold (`UserRegistry.createMember`, `AttendanceRegistry.createCheckIn`, `Timetable.createEntry`).

### Low Coupling
Controllers depend on registries and on the two service **interfaces**, not on the adapter classes or the database: `bl/controller/RegistrationController.java:31-32`
```java
    private final IPaymentGateway paymentGateway;
    private final INotificationService notifier;
```
The UI imports only controllers, `ui` helpers and domain getters (import audit in `06-architecture.md`); there is no Swing, AWT or `java.sql` import anywhere in `bl/`.

### High Cohesion
Each class has one job: `bl/registry/FoodCatalog.java` only holds and searches foods; `db/FoodStore.java` only loads/saves the `foods` table; `ui/member/LogMealScreen.java` only shows UC-04; `bl/domain/NutritionInfo.java` is an immutable value with `add`. Controllers coordinate; rules are in the domain; SQL is only in `db/`.

### Protected Variations
The external systems may change (a real gateway, SMS); the variation is hidden behind interfaces. The only place the concrete adapters are created is `app/AppContext.java:51`:
```java
    private final PaymentGatewayAdapter paymentGateway = new PaymentGatewayAdapter();
```
Replacing the simulated gateway means changing this line only.

### Pure Fabrication
Classes that are not in the problem domain but keep the design clean: the six registries in `bl/registry/` (`UserRegistry`, `PlanCatalog`, `ExerciseLibrary`, `FoodCatalog`, `AttendanceRegistry`, `Timetable`) and the data classes in `db/` (`Database`, the seven stores, `Seeder`).

### Indirection
Controllers reach the external systems through the adapters (`IPaymentGateway` → `PaymentGatewayAdapter`, `INotificationService` → `NotificationAdapter`) and reach the database through the registries (`users.save()` → `UserStore.saveAll` → `Database.transaction`). The UI gets its controllers through `AppContext.newXController()` factory methods instead of building them.

### Polymorphism (GRASP)
Behaviour that varies by type is put in overridden methods: `canCheckIn()` / `getRole()` in `User` subclasses, `collectData()` in the five reports, `processPayment()` / `notify()` behind the interfaces. No `if`/`switch` on type anywhere (checks below).

## 3. GoF patterns (only those that really exist)

### Adapter
`bl/service/PaymentGatewayAdapter.java:7-22` adapts the (simulated) external gateway to the interface the controllers expect; `NotificationAdapter` does the same for notifications.
```java
public class PaymentGatewayAdapter implements IPaymentGateway {

    public static final String NO_RESPONSE = "Payment gateway did not respond";

    private String merchantId = "GYMSYNC-001";
    private boolean online = true;
    ...
    @Override
    public PaymentResult processPayment(double amount, String method) {
        if (!online) {
            return new PaymentResult(false, null, NO_RESPONSE);
        }
        authorize(amount, method);
        return new PaymentResult(true, "TX-" + nextNumber++, null);
    }
```

### Template Method
`Report.generate` fixes the steps; subclasses fill in `collectData` — `bl/domain/report/Report.java:100-109`
```java
    public void generate(UserRegistry users, AttendanceRegistry attendance) {
        columns.clear();
        rows.clear();
        totals.clear();
        chart.clear();
        collectData(users, attendance);
        generatedOn = LocalDateTime.now();
    }

    protected abstract void collectData(UserRegistry users, AttendanceRegistry attendance);
```

### Factory Method (static factory)
`Report.create(type)` returns the right subclass without an `if`/`switch` — `bl/domain/report/Report.java:41-46, 68-74`. Strictly this is a *static factory method* (one creator method picking the product from a map), not the classic GoF variant where subclasses override the creator.
```java
    private static final Map<String, Supplier<Report>> TYPES = Map.of(
            MEMBERSHIP, MembershipReport::new,
            INCOME, IncomeReport::new,
            ATTENDANCE, AttendanceReport::new,
            TRAINER_WORKLOAD, TrainerWorkloadReport::new,
            MEMBER_ACTIVITY, MemberActivityReport::new);
    ...
    public static Report create(String reportType) {
        Supplier<Report> maker = TYPES.get(reportType);
        if (maker == null) {
            throw new IllegalArgumentException("Unknown report type: " + reportType);
        }
        return maker.get();
    }
```
`AppContext.newXController()` methods (`app/AppContext.java`) are also simple factory methods (a new controller each time a screen opens).

### Observer (from Swing, not written by us)
Every screen registers listeners (`button.addActionListener(e -> ...)`, list/table selection listeners, a `DocumentListener` for the feedback character counter in `ui/trainer/SendFeedbackScreen.java`). This is Swing's built-in Observer mechanism; the project does not implement its own Observer.

Not present: Singleton, Strategy, Decorator, Command, State (status values are `String` constants, as in the class diagram).

## 4. Results of the checks (run on the current code)

| Check | Command / tool | Result |
|---|---|---|
| `instanceof` | grep in `src/main` and `src/test` | **0** occurrences |
| Casts to domain types | `tools/consistency.py` audit (`(Member)`, `(Trainer)`, `(User)`, `(Report)`, …) | **0**. The only casts are primitive (`(int)`, `(long)`, `(double)`) |
| Public non-final fields | grep `public <type> <name>;` outside constants | **0** (public fields are only `static final` constants) |
| Public setters outside the UI | grep `public void set…(` | **11**: 5 are operations in the class diagram (`Feedback.setMessage`, `ProgressSummary.setVisitCount`, `TrainingPlan.setFoodTargets`, `WorkoutLog.setNotes`, `Report.setFilters`); 6 are listed additions (`SessionController.setPaymentGatewayOnline/setNotificationsOnline`, `TrainerAssignmentController.setSubstituteReason`, `TrainerAssignment.setReason`, `NotificationAdapter.setOnline`, `PaymentGatewayAdapter.setOnline`) |
| `if`/`switch` on role or class | grep `getRole()` and `switch (` | **none**. `getRole()` is used only as a map key (`MainFrame.homes`) and for display text. The 7 `switch` statements switch on business values: goal type (`FitnessGoal.java:73, 87`, `Member.java:89`), action type (`Membership.java:146`), chart id (`ProgressSummary.java:63, 82`), day of week (`db/Seeder.java:114`) |
| Abstract classes / interfaces | | `User`, `Report` abstract; `IPaymentGateway`, `INotificationService` interfaces |
| Design match | `tools/consistency.py` → `docs/consistency-report.md` | 439/439 Appendix A items, 80/80 association checks, 216/216 sequence-diagram messages, 153/153 additions listed in §11 |

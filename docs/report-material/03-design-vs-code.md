# 03 - Design vs code

Source of the design: the D5 class diagram (Appendix A of `docs/architecture.md`, generated from the .drawio, which itself is not in the repository) and the D5 sequence diagrams (`deliverables/Deliverable 5/I250812_I250574_F.pdf`, pages 21-38; the .puml files are not in the repository). All checks below were generated from the code by `tools/consistency.py` (full detail: `docs/consistency-report.md`) and by the fact script used for this folder.

## Summary

| Check | Result |
|---|---|
| Classes in the class diagram | 55, all found in code |
| Fields and operations in Appendix A | 439 items, 0 missing (name, visibility, parameters, return type) |
| Associations / compositions / inheritance edges | 70 edges, all implemented (80 field/keyword checks, 0 missing) |
| Sequence-diagram messages | 216 checked, 0 missing, 0 out of order |
| Code marked `// addition:` | 153 marks, all listed in architecture.md §11 |

Status words: **matches** = every field and operation of the diagram exists with the same signature; **+ additions** = matches, and the class also has extra public/protected methods allowed by architecture §11 (getters, restore constructors, helpers). No class **differs** (no diagram item is missing or renamed).

## 1. Class diagram -> code

| Package (diagram) | Class | File | Status | Extra methods (additions) |
|---|---|---|---|---|
| controller | ReportController | `src/main/java/com/gymsync/bl/controller/ReportController.java` | matches + additions | `getPlans`, `getTrainers` |
| controller | ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java` | matches + additions | `getAssignedMembers`, `getExpectedFinishDate`, `getGoal`, `getMember`, `getRemaining`, `recordWeight`, `selectMemberProgress` |
| controller | AttendanceController | `src/main/java/com/gymsync/bl/controller/AttendanceController.java` | matches + additions | `getRecord`, `getStatusText`, `searchPeople` |
| controller | TrainerAssignmentController | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java` | matches + additions | `getAlternatives`, `getCurrentTrainer`, `getGoal`, `isPresentToday`, `setSubstituteReason` |
| controller | MembershipController | `src/main/java/com/gymsync/bl/controller/MembershipController.java` | matches + additions | `addPlan`, `getAvailableActions`, `getPlans`, `getRefund`, `removePlan`, `selectNewPlan` |
| controller | RegistrationController | `src/main/java/com/gymsync/bl/controller/RegistrationController.java` | matches + additions | `getPaymentMethods`, `getPlanList`, `getTotal` |
| controller | FeedbackController | `src/main/java/com/gymsync/bl/controller/FeedbackController.java` | matches + additions | `getGoal`, `getReadyMadeMessages` |
| controller | ScheduleController | `src/main/java/com/gymsync/bl/controller/ScheduleController.java` | matches + additions | `cancelEntry`, `getAreas`, `getTrainers`, `viewWeek` |
| controller | PlanController | `src/main/java/com/gymsync/bl/controller/PlanController.java` | matches + additions | `getAssignedMembers`, `getCurrentPlan`, `getExercises`, `getGoal`, `getMember`, `getRecentProgress` |
| controller | WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java` | matches + additions | `addCustomExercise`, `getEstimatedCalories`, `hasPlan` |
| controller | MealController | `src/main/java/com/gymsync/bl/controller/MealController.java` | matches + additions | `addNewFood`, `getCalorieTarget`, `getDetails`, `isOverTarget` |
| controller | GoalController | `src/main/java/com/gymsync/bl/controller/GoalController.java` | matches + additions | `getCurrentValue`, `getSuggestedTarget`, `isRealistic` |
| registry | AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java` | matches + additions | `load`, `save` |
| registry | UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java` | matches + additions | `addAdmin`, `addTrainer`, `findAdmin`, `findByEmail`, `findMemberById`, `getAllTrainers`, `load`, `save`, `searchUsers` |
| registry | PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java` | matches + additions | `load`, `save` |
| registry | Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java` | matches + additions | `addArea`, `findEntry`, `getAreas`, `load`, `save` |
| registry | ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java` | matches + additions | `load`, `save` |
| registry | FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java` | matches + additions | `load`, `save` |
| service | IPaymentGateway | `src/main/java/com/gymsync/bl/service/IPaymentGateway.java` | matches | - |
| service | INotificationService | `src/main/java/com/gymsync/bl/service/INotificationService.java` | matches | - |
| service | PaymentGatewayAdapter | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java` | matches + additions | `isOnline`, `setOnline` |
| service | PaymentResult | `src/main/java/com/gymsync/bl/service/PaymentResult.java` | matches | - |
| service | NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java` | matches + additions | `getNotificationsFor`, `isOnline`, `load`, `markRead`, `retryFailed`, `save`, `setOnline` |
| service | Notification | `src/main/java/com/gymsync/bl/service/Notification.java` | matches + additions | `getChannel`, `getMessage`, `getNotificationId`, `getRecipient`, `getSentTime`, `getStatus`, `isRead`, `markRead` |
| domain | User | `src/main/java/com/gymsync/bl/domain/User.java` | matches + additions | `getPasswordHash`, `getPhotoPath`, `getUserId` |
| domain | Member | `src/main/java/com/gymsync/bl/domain/Member.java` | matches + additions | `addMeasurement`, `getAssignments`, `getDateOfBirth`, `getFeedback`, `getGoals`, `getMealLogs`, `getMeasurements`, `getMemberships`, `getPlans`, `getWorkoutLogs` |
| domain | Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java` | matches + additions | `getCreatedPlans`, `getGivenFeedback`, `getMaxMembers`, `getSpecialty`, `getStatus` |
| domain | Admin | `src/main/java/com/gymsync/bl/domain/Admin.java` | matches + additions | `addReport`, `getAccessLevel`, `getReports` |
| domain.report | Report | `src/main/java/com/gymsync/bl/domain/report/Report.java` | matches + additions | `addBar`, `addRow`, `addTotal`, `amount`, `filteredMembers`, `getChart`, `getColumns`, `getEndDate`, `getGeneratedOn`, `getMemberGroup`, `getPlanId`, `getReportId`, `getReportType`, `getRows`, `getStartDate`, `getTotals`, `getTrainerId`, `inRange`, `restore`, `setColumns` |
| domain.report | MembershipReport | `src/main/java/com/gymsync/bl/domain/report/MembershipReport.java` | matches | - |
| domain.report | IncomeReport | `src/main/java/com/gymsync/bl/domain/report/IncomeReport.java` | matches | - |
| domain.report | AttendanceReport | `src/main/java/com/gymsync/bl/domain/report/AttendanceReport.java` | matches | - |
| domain.report | TrainerWorkloadReport | `src/main/java/com/gymsync/bl/domain/report/TrainerWorkloadReport.java` | matches | - |
| domain.report | MemberActivityReport | `src/main/java/com/gymsync/bl/domain/report/MemberActivityReport.java` | matches | - |
| domain | AttendanceRecord | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java` | matches + additions | `getAttendanceId`, `getCheckInTime`, `getCheckOutTime`, `getPerson`, `getVisitDuration` |
| domain | ScheduleEntry | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java` | matches + additions | `getArea`, `getCapacity`, `getDate`, `getEndTime`, `getEntryId`, `getEntryType`, `getLeader`, `getStartTime`, `getStatus` |
| domain | GymArea | `src/main/java/com/gymsync/bl/domain/GymArea.java` | matches + additions | `getAreaId`, `getAreaName`, `getCapacity` |
| domain | BodyMeasurement | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java` | matches + additions | `getDate`, `getMeasurementId` |
| domain | FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java` | matches + additions | `getCreatedOn`, `getGoalId`, `getStartValue`, `getStatus`, `getSuggestedTarget`, `getTargetDate`, `getTargetValue`, `isFlaggedForTrainer` |
| domain | ProgressSummary | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java` | matches + additions | `getAvgDailyCalories`, `getChartData`, `getEndDate`, `getStartDate`, `getTrainingVolume`, `getVisitCount`, `getWeightTrend`, `getWorkoutsPerWeek` |
| domain | Membership | `src/main/java/com/gymsync/bl/domain/Membership.java` | matches + additions | `getEndDate`, `getFrozenUntil`, `getMembershipId`, `getPlan`, `getStartDate` |
| domain | WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java` | matches + additions | `getCaloriesBurned`, `getDate`, `getEntries`, `getNotes`, `getStatus`, `getTotalVolume`, `getWorkoutId`, `isComplete` |
| domain | MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java` | matches + additions | `getDate`, `getItems`, `getMealId`, `getMealType`, `getStatus`, `isComplete` |
| domain | TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java` | matches + additions | `getAssignmentId`, `getEndDate`, `getMember`, `getReason`, `getStartDate`, `getTrainer`, `setReason` |
| domain | Feedback | `src/main/java/com/gymsync/bl/domain/Feedback.java` | matches + additions | `getFeedbackId`, `getFeedbackType`, `getMember`, `getMessage`, `getReply`, `getSentTime`, `getTopic` |
| domain | TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java` | matches + additions | `getCarbsTarget`, `getEndDate`, `getFatTarget`, `getMember`, `getPlanExercises`, `getPlanId`, `getPlanType`, `getProteinTarget`, `getStartDate`, `getStatus` |
| domain | MembershipPlan | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java` | matches + additions | `getDurationMonths`, `getPlanId`, `getPlanName` |
| domain | Payment | `src/main/java/com/gymsync/bl/domain/Payment.java` | matches + additions | `getAmount`, `getMembership`, `getMethod`, `getPaymentDate`, `getPaymentId`, `getRefund`, `getStatus` |
| domain | Refund | `src/main/java/com/gymsync/bl/domain/Refund.java` | matches + additions | `getAmount`, `getRefundDate`, `getRefundId`, `getStatus` |
| domain | WorkoutEntry | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java` | matches + additions | `getDistance`, `getDuration`, `getExercise`, `getReps`, `getSets`, `getWeight` |
| domain | MealItem | `src/main/java/com/gymsync/bl/domain/MealItem.java` | matches + additions | `getFood`, `getPortionSize` |
| domain | Food | `src/main/java/com/gymsync/bl/domain/Food.java` | matches + additions | `getCalories`, `getCarbs`, `getFat`, `getFoodId`, `getName`, `getProtein`, `getServingSize` |
| domain | NutritionInfo | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java` | matches + additions | `getCarbs`, `getFat`, `getProtein` |
| domain | PlanExercise | `src/main/java/com/gymsync/bl/domain/PlanExercise.java` | matches + additions | `getDayNumber`, `getExercise`, `getReps`, `getRestSeconds`, `getSets` |
| domain | Exercise | `src/main/java/com/gymsync/bl/domain/Exercise.java` | matches + additions | `getExerciseId`, `getName`, `getType` |

### Classes in the code that are not in the class diagram

Allowed by architecture §11.1 (wiring, persistence, UI are "not drawn" in D5):

- `src/main/java/com/gymsync/app/App.java`
- `src/main/java/com/gymsync/app/AppContext.java`
- `src/main/java/com/gymsync/app/Session.java`
- `src/main/java/com/gymsync/bl/controller/GymSyncException.java`
- `src/main/java/com/gymsync/bl/controller/SessionController.java`
- `src/main/java/com/gymsync/bl/domain/Ids.java`
- `src/main/java/com/gymsync/db/AttendanceStore.java`
- `src/main/java/com/gymsync/db/Database.java`
- `src/main/java/com/gymsync/db/ExerciseStore.java`
- `src/main/java/com/gymsync/db/FoodStore.java`
- `src/main/java/com/gymsync/db/NotificationStore.java`
- `src/main/java/com/gymsync/db/PlanStore.java`
- `src/main/java/com/gymsync/db/Seeder.java`
- `src/main/java/com/gymsync/db/TimetableStore.java`
- `src/main/java/com/gymsync/db/UserStore.java`
- `src/main/java/com/gymsync/ui/BarChartPanel.java`
- `src/main/java/com/gymsync/ui/Dialogs.java`
- `src/main/java/com/gymsync/ui/Form.java`
- `src/main/java/com/gymsync/ui/Format.java`
- `src/main/java/com/gymsync/ui/HomeScreen.java`
- `src/main/java/com/gymsync/ui/LoginPanel.java`
- `src/main/java/com/gymsync/ui/MainFrame.java`
- `src/main/java/com/gymsync/ui/Theme.java`
- `src/main/java/com/gymsync/ui/admin/AdminHome.java`
- `src/main/java/com/gymsync/ui/admin/AssignTrainerScreen.java`
- `src/main/java/com/gymsync/ui/admin/FrontDeskScreen.java`
- `src/main/java/com/gymsync/ui/admin/MembershipsScreen.java`
- `src/main/java/com/gymsync/ui/admin/ReportsScreen.java`
- `src/main/java/com/gymsync/ui/admin/ScheduleScreen.java`
- `src/main/java/com/gymsync/ui/common/InboxScreen.java`
- `src/main/java/com/gymsync/ui/member/LogMealScreen.java`
- `src/main/java/com/gymsync/ui/member/LogWorkoutScreen.java`
- `src/main/java/com/gymsync/ui/member/MemberHome.java`
- `src/main/java/com/gymsync/ui/member/ProgressScreen.java`
- `src/main/java/com/gymsync/ui/member/RegisterScreen.java`
- `src/main/java/com/gymsync/ui/member/SetGoalScreen.java`
- `src/main/java/com/gymsync/ui/trainer/AssignPlanScreen.java`
- `src/main/java/com/gymsync/ui/trainer/SendFeedbackScreen.java`
- `src/main/java/com/gymsync/ui/trainer/TrainerHome.java`

## 2. Sequence diagrams -> controller methods

"Messages checked" counts every message drawn in that diagram. "Sent by the controller" = sent in the controller method in drawn order (or its private helper); "inside a callee" = a message between domain objects that the controller does not send itself (e.g. `WorkoutLog -> WorkoutEntry.getVolume()`), verified to exist in that class. D5 has 18 sequence diagrams; "UC-09 Refund (Part 3)" is a `ref` frame used by Part 2, so its 7 messages are counted in the UC-09 Part 2 row (21 messages) and checked against `confirmAction` and its private helper `payRefund`.

| Diagram (D5) | Controller and methods | Messages checked | Sent by the controller | Inside a callee | Matches | Differences in the code |
|---|---|---|---|---|---|---|
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | RegistrationController: selectRegister, submitRegistration, selectPlan | 9 | 8 | 1 | yes | Before `isEmailOrPhoneUsed`, `submitRegistration` also checks the fields and password rule (extension 4b, not drawn) and, after `createMember`, logs the member in (`Session.start`) and saves (`users.save()`). `selectPlan` throws if the plan no longer exists. |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | RegistrationController.confirmPayment | 14 | 11 | 3 | yes | Extra guard "Select a plan before paying". On 8a the failed payment is saved (`users.save()`) before the error is thrown. Each retry after 8a creates a new PENDING membership (as drawn: `addMembership` then `addPayment`). |
| UC-01 Register and Purchase Membership (Part 3: View dashboard, step 10) | RegistrationController.viewDashboard | 3 | 3 | 0 | yes | Returns null when the member has no active membership (the screen then offers "Buy membership"). |
| UC-02 Set Fitness Goal | GoalController: selectSetFitnessGoal, selectGoalType, submitGoal, confirmGoal | 11 | 11 | 0 | yes | Guards when steps are skipped. 6b: `isRealistic()` result is kept; the screen shows the warning and `getSuggestedTarget()` (an addition). If kept, `activate()` sets `flaggedForTrainer`. |
| UC-03 Log Workout | WorkoutController: selectLogWorkout, chooseWorkoutType, enterExercise, submitWorkout | 16 | 15 | 1 | yes | `FROM_PLAN` without a plan falls back to the library (3a). Domain exceptions for bad values (6a) and an empty workout are turned into `GymSyncException`. The weekly summary starts on Monday of the current week. |
| UC-04 Log Meals | MealController: selectLogMeal, selectMealType, searchFood, selectFood, addFood, confirmMeal | 19 | 17 | 2 | yes | `addFood` uses the food chosen in `selectFood` (no second `findFood`) and rejects a portion <= 0 (9a). 12a is returned as `isOverTarget()`; the screen shows the notice. |
| UC-05 View Member Progress | ProgressController: selectMyProgress, selectDateRange, viewGoalProgress, selectChart | 15 | 15 | 0 | yes | `selectDateRange` also rejects an end date before the start date. `calculate()` runs twice (once inside `Member.buildProgressSummary`, once after `setVisitCount`, as drawn). 6a returns 0 with `getGoal() == null`. 1a (trainer view) is the addition `selectMemberProgress`. |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | PlanController: selectAssignPlan, choosePlanType | 10 | 10 | 0 | yes | The member summary (goal, last-7-days progress, current plan) is returned through getters. TEMPLATE with no earlier plan of that type gives an empty plan. |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | PlanController: addExercise, setFoodTargets, confirmAssignment | 13 | 10 | 3 | yes | `addExercise` validates day/sets/reps/rest. `confirmAssignment` re-checks `validate()`. "On the start date p.activate()" is done when `Member.getCurrentPlan()` is next called (no timer). 10a (replace now or later) is not built. |
| UC-07 Send Feedback | FeedbackController: selectSendFeedback, selectMember, chooseFeedbackTopic, submitFeedback | 15 | 14 | 1 | yes | `selectMember` also refuses a member not assigned to the trainer. Message order in `submitFeedback` matches the drawing. |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | TrainerAssignmentController: searchMember, viewTrainers, selectTrainer | 12 | 12 | 0 | yes | Presence is kept per trainer for the screen. 4a (no trainer available) only shows a message. 6a: the alternatives list is computed and a reason becomes required at confirmation. |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | TrainerAssignmentController.confirmAssignment | 8 | 4 | 4 | yes | Old assignment closed with `close(today)` as drawn. The 6a reason is stored with the addition `TrainerAssignment.setReason`. |
| UC-09 Manage Memberships (Part 1: steps 1-8) | MembershipController: selectMemberships, searchMember, selectMembership, selectAction | 10 | 10 | 0 | yes | `selectAction` adds the refund due (CANCEL) or the charge (RENEW) to the rules text. |
| UC-09 Manage Memberships (Part 2: steps 9-11) | MembershipController.confirmAction | 21 | 16 | 5 | yes | CHANGE_PLAN: `applyAction` only checks the rule; the controller then calls `changePlan(newPlan)` (plan chosen with the addition `selectNewPlan`). SUSPEND and CANCEL need a reason. |
| UC-10 Manage Schedules | ScheduleController: selectSchedules, selectAddEntry, submitEntry, confirmChange | 13 | 11 | 2 | yes | Before the loop: area/time/capacity check and trainer status check (6b, not drawn). Clashes of all repeat dates are collected, then one error (6a). One notification lists all dates. |
| UC-11 Generate Reports | ReportController: selectReports, selectReportType, generateReport, exportReport | 13 | 8 | 5 | yes | `generateReport` also adds the report to `Admin.reports` and saves (report history). Generating again starts a new Report object. |
| UC-12 Record Attendance | AttendanceController: scanId, confirmIdentity, confirmCheckIn, confirmCheckOut | 14 | 14 | 0 | yes | `u.getRole()` is called (as drawn) but its result is not used. `confirmCheckOut` turns 10a (time before check-in) into an error. Guards when a step is skipped. |

## 3. Domain model: associations, multiplicities and implementing fields

Rule (architecture §4): the role name at an association end is the field kept by the class at the other end.

| Source [multiplicity role] | Kind and label | Target [multiplicity role] | Implemented by |
|---|---|---|---|
| Member [ ] | extends | User [ ] | `class Member extends User` (src/main/java/com/gymsync/bl/domain/Member.java:13) |
| Trainer [ ] | extends | User [ ] | `class Trainer extends User` (src/main/java/com/gymsync/bl/domain/Trainer.java:10) |
| Admin [ ] | extends | User [ ] | `class Admin extends User` (src/main/java/com/gymsync/bl/domain/Admin.java:12) |
| MembershipReport [ ] | extends | Report [ ] | `class MembershipReport extends Report` (src/main/java/com/gymsync/bl/domain/report/MembershipReport.java:15) |
| IncomeReport [ ] | extends | Report [ ] | `class IncomeReport extends Report` (src/main/java/com/gymsync/bl/domain/report/IncomeReport.java:16) |
| AttendanceReport [ ] | extends | Report [ ] | `class AttendanceReport extends Report` (src/main/java/com/gymsync/bl/domain/report/AttendanceReport.java:16) |
| TrainerWorkloadReport [ ] | extends | Report [ ] | `class TrainerWorkloadReport extends Report` (src/main/java/com/gymsync/bl/domain/report/TrainerWorkloadReport.java:11) |
| MemberActivityReport [ ] | extends | Report [ ] | `class MemberActivityReport extends Report` (src/main/java/com/gymsync/bl/domain/report/MemberActivityReport.java:10) |
| PaymentGatewayAdapter [ ] | realizes | IPaymentGateway [ ] | `class PaymentGatewayAdapter implements IPaymentGateway` (src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:7) |
| NotificationAdapter [ ] | realizes | INotificationService [ ] | `class NotificationAdapter implements INotificationService` (src/main/java/com/gymsync/bl/service/NotificationAdapter.java:16) |
| Member [1 member] | composition purchases | Membership [0..* memberships] | `Member.memberships` (src/main/java/com/gymsync/bl/domain/Member.java:19); `Membership.member` (src/main/java/com/gymsync/bl/domain/Membership.java:53) |
| Membership [0..* ] | assoc-> defined by | MembershipPlan [1 plan] | `Membership.plan` (src/main/java/com/gymsync/bl/domain/Membership.java:54) |
| Membership [1 membership] | composition is paid by | Payment [1..* payments] | `Membership.payments` (src/main/java/com/gymsync/bl/domain/Membership.java:55); `Payment.membership` (src/main/java/com/gymsync/bl/domain/Payment.java:21) |
| Payment [1 payment] | composition may get | Refund [0..1 refund] | `Payment.refund` (src/main/java/com/gymsync/bl/domain/Payment.java:20); `Refund.payment` (src/main/java/com/gymsync/bl/domain/Refund.java:18) |
| Member [1 ] | composition sets | FitnessGoal [0..* goals] | `Member.goals` (src/main/java/com/gymsync/bl/domain/Member.java:20) |
| Member [1 ] | composition has | BodyMeasurement [0..* measurements] | `Member.measurements` (src/main/java/com/gymsync/bl/domain/Member.java:21) |
| Member [1 ] | composition logs | WorkoutLog [0..* workoutLogs] | `Member.workoutLogs` (src/main/java/com/gymsync/bl/domain/Member.java:22) |
| WorkoutLog [1 log] | composition contains | WorkoutEntry [1..* entries] | `WorkoutLog.entries` (src/main/java/com/gymsync/bl/domain/WorkoutLog.java:22); `WorkoutEntry.log` (src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:14) |
| WorkoutEntry [0..* ] | assoc-> performs | Exercise [1 exercise] | `WorkoutEntry.exercise` (src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:13) |
| Member [1 ] | composition logs | MealLog [0..* mealLogs] | `Member.mealLogs` (src/main/java/com/gymsync/bl/domain/Member.java:23) |
| MealLog [1 mealLog] | composition contains | MealItem [1..* items] | `MealLog.items` (src/main/java/com/gymsync/bl/domain/MealLog.java:24); `MealItem.mealLog` (src/main/java/com/gymsync/bl/domain/MealItem.java:10) |
| MealItem [0..* ] | assoc-> refers to | Food [1 food] | `MealItem.food` (src/main/java/com/gymsync/bl/domain/MealItem.java:9) |
| Food [ ] | dependency «create» | NutritionInfo [ ] | `new NutritionInfo(...)` in Food (src/main/java/com/gymsync/bl/domain/Food.java:46) |
| Member [ ] | dependency «create» | ProgressSummary [ ] | `new ProgressSummary(...)` in Member (src/main/java/com/gymsync/bl/domain/Member.java:175) |
| Member [1 member] | assoc<-> is given | TrainerAssignment [0..* assignments] | `Member.assignments` (src/main/java/com/gymsync/bl/domain/Member.java:24); `TrainerAssignment.member` (src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:15) |
| Trainer [1 trainer] | assoc<-> handles | TrainerAssignment [0..* assignments] | `Trainer.assignments` (src/main/java/com/gymsync/bl/domain/Trainer.java:21); `TrainerAssignment.trainer` (src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:16) |
| Trainer [1 ] | assoc-> creates | TrainingPlan [0..* createdPlans] | `Trainer.createdPlans` (src/main/java/com/gymsync/bl/domain/Trainer.java:22) |
| Member [1 member] | assoc<-> follows | TrainingPlan [0..* plans] | `Member.plans` (src/main/java/com/gymsync/bl/domain/Member.java:25); `TrainingPlan.member` (src/main/java/com/gymsync/bl/domain/TrainingPlan.java:37) |
| TrainingPlan [1 plan] | composition includes | PlanExercise [0..* planExercises] | `TrainingPlan.planExercises` (src/main/java/com/gymsync/bl/domain/TrainingPlan.java:38); `PlanExercise.plan` (src/main/java/com/gymsync/bl/domain/PlanExercise.java:13) |
| PlanExercise [0..* ] | assoc-> uses | Exercise [1 exercise] | `PlanExercise.exercise` (src/main/java/com/gymsync/bl/domain/PlanExercise.java:12) |
| Trainer [1 ] | assoc-> gives | Feedback [0..* givenFeedback] | `Trainer.givenFeedback` (src/main/java/com/gymsync/bl/domain/Trainer.java:23) |
| Member [1 member] | assoc<-> receives | Feedback [0..* feedback] | `Member.feedback` (src/main/java/com/gymsync/bl/domain/Member.java:26); `Feedback.member` (src/main/java/com/gymsync/bl/domain/Feedback.java:27) |
| AttendanceRecord [0..* ] | assoc-> records visit of | User [1 person] | `AttendanceRecord.person` (src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:15) |
| ScheduleEntry [0..* ] | assoc-> is held in | GymArea [1 area] | `ScheduleEntry.area` (src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:26) |
| ScheduleEntry [0..* ] | assoc-> is led by | Trainer [0..1 leader] | `ScheduleEntry.leader` (src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:27) |
| Admin [1 ] | assoc-> generates | Report [0..* reports] | `Admin.reports` (src/main/java/com/gymsync/bl/domain/Admin.java:17) |
| Notification [0..* ] | assoc-> is sent to | User [1 recipient] | `Notification.recipient` (src/main/java/com/gymsync/bl/service/Notification.java:23) |
| NotificationAdapter [1 ] | assoc-> creates | Notification [0..* notifications] | `NotificationAdapter.notifications` (src/main/java/com/gymsync/bl/service/NotificationAdapter.java:21) |
| PaymentGatewayAdapter [ ] | dependency «create» | PaymentResult [ ] | `new PaymentResult(...)` in PaymentGatewayAdapter (src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:18) |
| UserRegistry [1 ] | aggregation holds | User [0..* users] | `UserRegistry.users` (src/main/java/com/gymsync/bl/registry/UserRegistry.java:26) |
| PlanCatalog [1 ] | aggregation holds | MembershipPlan [0..* plans] | `PlanCatalog.plans` (src/main/java/com/gymsync/bl/registry/PlanCatalog.java:14) |
| ExerciseLibrary [1 ] | aggregation holds | Exercise [0..* exercises] | `ExerciseLibrary.exercises` (src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:14) |
| FoodCatalog [1 ] | aggregation holds | Food [0..* foods] | `FoodCatalog.foods` (src/main/java/com/gymsync/bl/registry/FoodCatalog.java:14) |
| AttendanceRegistry [1 ] | aggregation holds | AttendanceRecord [0..* records] | `AttendanceRegistry.records` (src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:18) |
| Timetable [1 ] | aggregation holds | ScheduleEntry [0..* entries] | `Timetable.entries` (src/main/java/com/gymsync/bl/registry/Timetable.java:21) |
| Timetable [1 ] | aggregation holds | GymArea [0..* areas] | `Timetable.areas` (src/main/java/com/gymsync/bl/registry/Timetable.java:22) |
| RegistrationController [ ] | assoc-> | UserRegistry [1 users] | `RegistrationController.users` (src/main/java/com/gymsync/bl/controller/RegistrationController.java:29) |
| RegistrationController [ ] | assoc-> | PlanCatalog [1 planCatalog] | `RegistrationController.planCatalog` (src/main/java/com/gymsync/bl/controller/RegistrationController.java:30) |
| RegistrationController [ ] | assoc-> | IPaymentGateway [1 paymentGateway] | `RegistrationController.paymentGateway` (src/main/java/com/gymsync/bl/controller/RegistrationController.java:31) |
| RegistrationController [ ] | assoc-> | INotificationService [1 notifier] | `RegistrationController.notifier` (src/main/java/com/gymsync/bl/controller/RegistrationController.java:32) |
| WorkoutController [ ] | assoc-> | ExerciseLibrary [1 library] | `WorkoutController.library` (src/main/java/com/gymsync/bl/controller/WorkoutController.java:27) |
| MealController [ ] | assoc-> | FoodCatalog [1 foodCatalog] | `MealController.foodCatalog` (src/main/java/com/gymsync/bl/controller/MealController.java:27) |
| ProgressController [ ] | assoc-> | AttendanceRegistry [1 attendance] | `ProgressController.attendance` (src/main/java/com/gymsync/bl/controller/ProgressController.java:28) |
| PlanController [ ] | assoc-> | ExerciseLibrary [1 library] | `PlanController.library` (src/main/java/com/gymsync/bl/controller/PlanController.java:31) |
| PlanController [ ] | assoc-> | INotificationService [1 notifier] | `PlanController.notifier` (src/main/java/com/gymsync/bl/controller/PlanController.java:32) |
| FeedbackController [ ] | assoc-> | INotificationService [1 notifier] | `FeedbackController.notifier` (src/main/java/com/gymsync/bl/controller/FeedbackController.java:39) |
| TrainerAssignmentController [ ] | assoc-> | UserRegistry [1 users] | `TrainerAssignmentController.users` (src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:30) |
| TrainerAssignmentController [ ] | assoc-> | AttendanceRegistry [1 attendance] | `TrainerAssignmentController.attendance` (src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:31) |
| TrainerAssignmentController [ ] | assoc-> | INotificationService [1 notifier] | `TrainerAssignmentController.notifier` (src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:32) |
| MembershipController [ ] | assoc-> | UserRegistry [1 users] | `MembershipController.users` (src/main/java/com/gymsync/bl/controller/MembershipController.java:29) |
| MembershipController [ ] | assoc-> | IPaymentGateway [1 paymentGateway] | `MembershipController.paymentGateway` (src/main/java/com/gymsync/bl/controller/MembershipController.java:31) |
| MembershipController [ ] | assoc-> | INotificationService [1 notifier] | `MembershipController.notifier` (src/main/java/com/gymsync/bl/controller/MembershipController.java:32) |
| ScheduleController [ ] | assoc-> | Timetable [1 timetable] | `ScheduleController.timetable` (src/main/java/com/gymsync/bl/controller/ScheduleController.java:29) |
| ScheduleController [ ] | assoc-> | UserRegistry [1 users] | `ScheduleController.users` (src/main/java/com/gymsync/bl/controller/ScheduleController.java:30) |
| ScheduleController [ ] | assoc-> | INotificationService [1 notifier] | `ScheduleController.notifier` (src/main/java/com/gymsync/bl/controller/ScheduleController.java:31) |
| ReportController [ ] | assoc-> | UserRegistry [1 users] | `ReportController.users` (src/main/java/com/gymsync/bl/controller/ReportController.java:30) |
| ReportController [ ] | assoc-> | AttendanceRegistry [1 attendance] | `ReportController.attendance` (src/main/java/com/gymsync/bl/controller/ReportController.java:31) |
| ReportController [ ] | assoc-> | Report [1 report] | `ReportController.report` (src/main/java/com/gymsync/bl/controller/ReportController.java:27) |
| AttendanceController [ ] | assoc-> | UserRegistry [1 users] | `AttendanceController.users` (src/main/java/com/gymsync/bl/controller/AttendanceController.java:26) |
| AttendanceController [ ] | assoc-> | AttendanceRegistry [1 attendance] | `AttendanceController.attendance` (src/main/java/com/gymsync/bl/controller/AttendanceController.java:27) |

## 4. Everything marked `// addition:` in the code

Each line below is a code location marked as an addition beyond the class diagram, with the architecture §11 item that allows it and the reason written in the code.

| Class | Where | §11 item | Reason (from the code) |
|---|---|---|---|
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:17` | §11.5 | "generates" association |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:24` | §11.4 | restore constructor, used only by stores |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:42` | §11.5 | (group header) |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:47` | §11.5 | (group header) |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:52` | §11.4 | getter for display and persistence |
| AppContext | `src/main/java/com/gymsync/app/AppContext.java:37` | §11.1 | composition root. Opens the database, builds and loads the registries in the |
| AttendanceController | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:88` | §11.8 | multi-value returns (rule §5.3) and the 2a search ---- |
| AttendanceRecord | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:23` | §11.4 | restore constructor, used only by stores |
| AttendanceRecord | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:51` | §11.4 | getters for display and persistence |
| AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:22` | §11.3 | store + user lookup (UserRegistry loads first) |
| AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:28` | §11.3 | (group header) |
| AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:34` | §11.3 | (group header) |
| AttendanceStore | `src/main/java/com/gymsync/db/AttendanceStore.java:12` | §11.1 | reads and snapshot-saves table attendance_records for AttendanceRegistry. |
| BodyMeasurement | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:20` | §11.4 | restore constructor, used only by stores |
| BodyMeasurement | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:32` | §11.4 | getters for display and persistence |
| Database | `src/main/java/com/gymsync/db/Database.java:22` | §11.1 | the SQLite file. Runs schema.sql on open and gives each load/save one connection |
| Database | `src/main/java/com/gymsync/db/Database.java:50` | §11.9 | files made before the inbox "read" flag get the column, existing rows unread |
| Exercise | `src/main/java/com/gymsync/bl/domain/Exercise.java:18` | §11.4 | restore constructor, used only by stores |
| Exercise | `src/main/java/com/gymsync/bl/domain/Exercise.java:25` | §11.4 | getters for display and persistence |
| ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:17` | §11.3 | (group header) |
| ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:22` | §11.3 | (group header) |
| ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:28` | §11.3 | (group header) |
| ExerciseStore | `src/main/java/com/gymsync/db/ExerciseStore.java:10` | §11.1 | reads and snapshot-saves table exercises for ExerciseLibrary. |
| Feedback | `src/main/java/com/gymsync/bl/domain/Feedback.java:36` | §11.4 | restore constructor, used only by stores. Links both the trainer and the member. |
| Feedback | `src/main/java/com/gymsync/bl/domain/Feedback.java:67` | §11.4 | getters for display and persistence |
| FeedbackController | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:42` | §11.8b | UserRegistry is needed only for save() (architecture §9) |
| FeedbackController | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:98` | §11.8 | multi-value returns (rule §5.3) ---- |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:32` | §11.5 | needed by estimateFinishDate |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:33` | §11.5 | UC-02 6b |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:44` | §11.4 | restore constructor, used only by stores (and the seeder for a past createdOn) |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:82` | §11.5 | UC-02 6b, the safest target the BR-10 limits allow by the target date |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:138` | §11.4 | getters for display and persistence |
| Food | `src/main/java/com/gymsync/bl/domain/Food.java:27` | §11.4 | restore constructor, used only by stores |
| Food | `src/main/java/com/gymsync/bl/domain/Food.java:49` | §11.4 | getters for display and persistence |
| FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:17` | §11.3 | (group header) |
| FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:22` | §11.3 | (group header) |
| FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:28` | §11.3 | (group header) |
| FoodStore | `src/main/java/com/gymsync/db/FoodStore.java:10` | §11.1 | reads and snapshot-saves table foods for FoodCatalog. |
| GoalController | `src/main/java/com/gymsync/bl/controller/GoalController.java:26` | §11.8b | UserRegistry is needed only for save() (architecture §9) |
| GoalController | `src/main/java/com/gymsync/bl/controller/GoalController.java:74` | §11.8 | multi-value returns (rule §5.3) ---- |
| GymArea | `src/main/java/com/gymsync/bl/domain/GymArea.java:18` | §11.4 | restore constructor, used only by stores |
| GymArea | `src/main/java/com/gymsync/bl/domain/GymArea.java:25` | §11.4 | getters for display and persistence |
| GymSyncException | `src/main/java/com/gymsync/bl/controller/GymSyncException.java:4` | §11.1 | a "break" frame of a sequence diagram. The message is shown to the user as is. |
| Ids | `src/main/java/com/gymsync/bl/domain/Ids.java:7` | §11.4 | hands out the next id per table. Stores call seed() after loading. |
| MealController | `src/main/java/com/gymsync/bl/controller/MealController.java:30` | §11.8b | UserRegistry is needed only for save() (architecture §9) |
| MealController | `src/main/java/com/gymsync/bl/controller/MealController.java:97` | §11.8 | UC-04 6a, a new food with approximate values |
| MealController | `src/main/java/com/gymsync/bl/controller/MealController.java:108` | §11.8 | multi-value returns (rule §5.3) ---- |
| MealItem | `src/main/java/com/gymsync/bl/domain/MealItem.java:24` | §11.4 | getters for display and persistence |
| MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java:32` | §11.4 | restore constructor, used only by stores |
| MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java:41` | §11.4 | used by MealItem's constructor |
| MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java:65` | §11.4 | getters for display and persistence |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:33` | §11.4 | restore constructor, used only by stores |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:40` | §11.4 | used by the restore constructors of the parts |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:236` | §11.6 | (group header) |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:243` | §11.6 | read-only lists |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:272` | §11.4 | getters for display and persistence |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:52` | §11.5 | BR-6 |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:63` | §11.4 | restore constructor, used only by stores |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:76` | §11.4 | used by Payment's restore constructor |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:212` | §11.4 | getters for display and persistence |
| MembershipController | `src/main/java/com/gymsync/bl/controller/MembershipController.java:34` | §11.8b | PlanCatalog for CHANGE_PLAN and 3a (manage plans) |
| MembershipController | `src/main/java/com/gymsync/bl/controller/MembershipController.java:134` | §11.8 | CHANGE_PLAN plan choice, 3a plans, multi-value returns ---- |
| MembershipPlan | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:22` | §11.4 | restore constructor, used only by stores |
| MembershipPlan | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:39` | §11.4 | getters for display and persistence |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:22` | §11.9 | unread messages are shown in bold in the inbox |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:33` | §11.4 | restore constructor, used only by NotificationStore |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:45` | §11.9 | the receiver opened the message in the inbox |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:50` | §11.9 | (group header) |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:64` | §11.4 | getters for display and persistence |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:26` | §11.9 | store + user lookup (UserRegistry loads first) |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:46` | §11.9 | ---- |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:48` | §11.9 | Demo toggle; back online, the messages that failed meanwhile are sent now |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:56` | §11.9 | the Demo menu shows the real state; always true at start-up (not saved) |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:61` | §11.9 | the inbox marks a message read when it is opened |
| NotificationStore | `src/main/java/com/gymsync/db/NotificationStore.java:12` | §11.1 | reads and snapshot-saves table notifications for NotificationAdapter. |
| NutritionInfo | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:29` | §11.4 | getters for display |
| Payment | `src/main/java/com/gymsync/bl/domain/Payment.java:31` | §11.4 | restore constructor, used only by stores (and the seeder for past dates) |
| Payment | `src/main/java/com/gymsync/bl/domain/Payment.java:44` | §11.4 | used by Refund's restore constructor |
| Payment | `src/main/java/com/gymsync/bl/domain/Payment.java:68` | §11.4 | getters for display and persistence |
| PaymentGatewayAdapter | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:33` | §11.9 | Demo menu toggle |
| PaymentGatewayAdapter | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:38` | §11.9 | the Demo menu shows the real state; always true at start-up (not saved) |
| PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:17` | §11.3 | (group header) |
| PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:22` | §11.3 | (group header) |
| PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:28` | §11.3 | (group header) |
| PlanController | `src/main/java/com/gymsync/bl/controller/PlanController.java:35` | §11.8b | UserRegistry is needed only for save() (architecture §9) |
| PlanController | `src/main/java/com/gymsync/bl/controller/PlanController.java:116` | §11.8 | lists for the screen and multi-value returns (rule §5.3) ---- |
| PlanExercise | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:26` | §11.4 | getters for display and persistence |
| PlanStore | `src/main/java/com/gymsync/db/PlanStore.java:10` | §11.1 | reads and snapshot-saves table membership_plans for PlanCatalog. |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:26` | §11.8 | UC-05 1a; null in the member's own view |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:32` | §11.8b | UserRegistry is needed only for recordWeight's save() |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:40` | §11.8 | UC-05 1a, the trainer picks one of the assigned members; others are denied |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:50` | §11.8 | the trainer's member list for 1a |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:98` | §11.8 | records today's body weight (weight goals need it) |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:110` | §11.8 | multi-value returns (rule §5.3) ---- |
| ProgressSummary | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:78` | §11.7 | bars for one chart, in date order. Workouts and volume per week (label = the |
| ProgressSummary | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:109` | §11.4 | getters for display |
| Refund | `src/main/java/com/gymsync/bl/domain/Refund.java:27` | §11.4 | restore constructor, used only by stores |
| Refund | `src/main/java/com/gymsync/bl/domain/Refund.java:46` | §11.4 | getters for display and persistence |
| RegistrationController | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:107` | §11.8 | multi-value returns of the SSD (rule §5.3) ---- |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:57` | §11.5 | report result |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:76` | §11.4 | restore for stores (a factory, because the subclass is chosen by type) |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:138` | §11.5 | used by subclasses in collectData() |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:175` | §11.5 | the bar chart shown with the table |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:180` | §11.5 | getters for the result |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:193` | §11.4 | getters for display and persistence |
| ReportController | `src/main/java/com/gymsync/bl/controller/ReportController.java:34` | §11.8b | the admin keeps the report history; PlanCatalog lists the plan filter |
| ReportController | `src/main/java/com/gymsync/bl/controller/ReportController.java:87` | §11.8 | filter lists ---- |
| ScheduleController | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:92` | §11.8 | 3a cancel, other weeks, form lists ---- |
| ScheduleEntry | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:41` | §11.4 | restore constructor, used only by stores |
| ScheduleEntry | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:69` | §11.4 | getters for display and persistence |
| Seeder | `src/main/java/com/gymsync/db/Seeder.java:38` | §11.1 | demo data from prd.md §8, built with the normal domain methods, then saved. |
| Session | `src/main/java/com/gymsync/app/Session.java:6` | §11.1 | the logged-in user (the "logged in" precondition of UC-02 to UC-12). |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:13` | §11.2 | login, logout, inbox and the Demo menu toggles. Not a use-case controller, so it |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:55` | §11.2 | Demo menu toggle |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:60` | §11.2 | Demo menu toggle; switching back online sends the FAILED messages |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:65` | §11.2 | the Demo menu and header show the real state (online at every start) |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:70` | §11.2 | (group header) |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:75` | §11.2 | the inbox marks a message read when the receiver opens it |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:26` | §11.3 | store + trainer lookup (UserRegistry loads first) |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:32` | §11.3 | (group header) |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:41` | §11.3 | (group header) |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:78` | §11.3 | UC-10 3a, cancel an entry by id |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:83` | §11.3 | the area list of the entry form |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:88` | §11.3 | Timetable creates the areas it holds (used by the seeder) |
| TimetableStore | `src/main/java/com/gymsync/db/TimetableStore.java:15` | §11.1 | reads and snapshot-saves tables gym_areas and schedule_entries for Timetable. |
| Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java:33` | §11.4 | restore constructor, used only by stores |
| Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java:42` | §11.4 | used by restore constructors of TrainingPlan and Feedback |
| Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java:113` | §11.4 | getters for display and persistence |
| TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:26` | §11.4 | restore constructor, used only by stores. Links both sides. |
| TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:39` | §11.5 | UC-08 6a, why a substitute trainer was chosen |
| TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:53` | §11.4 | getters for display and persistence |
| TrainerAssignmentController | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:111` | §11.8 | multi-value returns (rule §5.3) and the 6a reason ---- |
| TrainerAssignmentController | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:129` | §11.8d | UC-08 6a, the substitute's reason |
| TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:46` | §11.4 | restore constructor, used only by stores. Links both the trainer and the member. |
| TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:61` | §11.4 | used by PlanExercise's constructor |
| TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:128` | §11.4 | getters for display and persistence |
| User | `src/main/java/com/gymsync/bl/domain/User.java:30` | §11.4 | restore constructor, used only by stores |
| User | `src/main/java/com/gymsync/bl/domain/User.java:40` | §11.4 | getters for display and persistence |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:27` | §11.3 | typed lists |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:37` | §11.3 | store + lookups into the catalogs loaded before it (architecture §6 start-up order) |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:46` | §11.3 | (group header) |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:58` | §11.3 | (group header) |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:77` | §11.3 | matches ID, email, phone or full name exactly, else the first partial name match. |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:126` | §11.3 | ---- |
| UserStore | `src/main/java/com/gymsync/db/UserStore.java:35` | §11.1 | reads and snapshot-saves the tables owned by UserRegistry (architecture §6). |
| WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:30` | §11.8b | UserRegistry is needed only for save() (architecture §9) |
| WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:84` | §11.8 | UC-03 5a, a new exercise typed by the member |
| WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:94` | §11.8 | multi-value returns (rule §5.3) ---- |
| WorkoutEntry | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:24` | §11.4 | restore constructor, used only by stores |
| WorkoutEntry | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:38` | §11.4 | getters for display and persistence |
| WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:29` | §11.4 | restore constructor, used only by stores |
| WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:41` | §11.4 | used by WorkoutEntry's restore constructor |
| WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:80` | §11.4 | getters for display and persistence |

# GymSync - Consistency report (code vs design)

Generated from `docs/architecture.md` Appendix A, the D5 sequence diagrams (`deliverables/Deliverable 5`, pages 21-38) and the source in `src/main/java`. Re-generate after code changes (needs `pip install pypdf`), do not edit by hand: `python tools/consistency.py . "deliverables/Deliverable 5/I250812_I250574_F.pdf" <folder with pypdf>`.

## Summary

| Check | Items | Problems |
|---|---|---|
| 1a. Classes, fields, operations (Appendix A) | 439 | 0 |
| 1b. Associations, compositions, inheritance (edge list) | 80 | 0 |
| 2. Sequence-diagram messages vs controller methods | 216 | 0 ❌, 0 ⚠️ |
| 3. OOP audit (instanceof, casts, public fields, role/class switches) | - | 0 |
| 3. Public setters | 11 | 0 |
| 4. `// addition:` marks listed in architecture §11 | 153 | 0 |

## 1a. Classes, fields and operations

| Class | Item | Status | Where |
|---|---|---|---|
| ReportController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:20` |
| ReportController | `- report : Report` | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:27` |
| ReportController | `+ selectReports() : List<String>` | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:43` |
| ReportController | `+ selectReportType(reportType : String) : void` | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:48` |
| ReportController | `+ generateReport(startDate : Date, endDate : Date, planId : int, trainerId : int, memberGroup : String) : Report` | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:57` |
| ReportController | `+ exportReport(format : String) : File` | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:76` |
| ProgressController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:17` |
| ProgressController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:21` |
| ProgressController | `- summary : ProgressSummary` | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:22` |
| ProgressController | `+ selectMyProgress() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:56` |
| ProgressController | `+ selectDateRange(startDate : Date, endDate : Date) : ProgressSummary` | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:61` |
| ProgressController | `+ viewGoalProgress() : double` | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:74` |
| ProgressController | `+ selectChart(chartId : String) : List<String>` | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:91` |
| AttendanceController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:18` |
| AttendanceController | `- person : User` | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:23` |
| AttendanceController | `- record : AttendanceRecord` | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:24` |
| AttendanceController | `+ scanId(personId : int) : User` | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:35` |
| AttendanceController | `+ confirmIdentity(personId : int) : String` | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:55` |
| AttendanceController | `+ confirmCheckIn(personId : int) : AttendanceRecord` | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:61` |
| AttendanceController | `+ confirmCheckOut(personId : int) : AttendanceRecord` | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:73` |
| TrainerAssignmentController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:19` |
| TrainerAssignmentController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:21` |
| TrainerAssignmentController | `- trainer : Trainer` | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:22` |
| TrainerAssignmentController | `+ searchMember(keyword : String) : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:41` |
| TrainerAssignmentController | `+ viewTrainers(memberId : int) : List<Trainer>` | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:53` |
| TrainerAssignmentController | `+ selectTrainer(trainerId : int) : boolean` | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:69` |
| TrainerAssignmentController | `+ confirmAssignment(memberId : int, trainerId : int, startDate : Date, endDate : Date) : TrainerAssignment` | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:88` |
| MembershipController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:21` |
| MembershipController | `- membership : Membership` | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:23` |
| MembershipController | `+ selectMemberships() : List<Member>` | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:44` |
| MembershipController | `+ searchMember(keyword : String) : List<Member>` | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:49` |
| MembershipController | `+ selectMembership(membershipId : int) : Membership` | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:54` |
| MembershipController | `+ selectAction(actionType : String) : String` | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:69` |
| MembershipController | `+ confirmAction(membershipId : int, actionType : String, reason : String, startDate : Date, endDate : Date) : void` | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:84` |
| RegistrationController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:21` |
| RegistrationController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:25` |
| RegistrationController | `- selectedPlan : MembershipPlan` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:26` |
| RegistrationController | `- total : double` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:27` |
| RegistrationController | `+ selectRegister() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:47` |
| RegistrationController | `+ submitRegistration(name : String, email : String, phone : String, dateOfBirth : Date, password : String) : int` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:52` |
| RegistrationController | `+ selectPlan(planId : int) : MembershipPlan` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:66` |
| RegistrationController | `+ confirmPayment(planId : int, paymentMethod : String) : Payment` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:77` |
| RegistrationController | `+ viewDashboard() : Membership` | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:99` |
| FeedbackController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:19` |
| FeedbackController | `- trainer : Trainer` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:34` |
| FeedbackController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:35` |
| FeedbackController | `- feedback : Feedback` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:36` |
| FeedbackController | `+ selectSendFeedback() : List<Member>` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:50` |
| FeedbackController | `+ selectMember(memberId : int) : ProgressSummary` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:59` |
| FeedbackController | `+ chooseFeedbackTopic(topic : String, feedbackType : String) : void` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:73` |
| FeedbackController | `+ submitFeedback(message : String) : DateTime` | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:81` |
| ScheduleController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:19` |
| ScheduleController | `- newEntries : List<ScheduleEntry>` | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:26` |
| ScheduleController | `- trainer : Trainer` | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:27` |
| ScheduleController | `+ selectSchedules() : List<ScheduleEntry>` | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:40` |
| ScheduleController | `+ selectAddEntry() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:45` |
| ScheduleController | `+ submitEntry(entryType : String, trainerId : int, areaId : int, date : Date, startTime : Time, endTime : Time, capacity : int, repeat : String) : List<ScheduleEntry>` | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:51` |
| ScheduleController | `+ confirmChange() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:75` |
| PlanController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:19` |
| PlanController | `- trainer : Trainer` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:24` |
| PlanController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:25` |
| PlanController | `- plan : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:26` |
| PlanController | `- currentPlan : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:27` |
| PlanController | `+ selectAssignPlan(memberId : int) : void` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:44` |
| PlanController | `+ choosePlanType(planType : String, planSource : String) : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:58` |
| PlanController | `+ addExercise(dayNumber : int, exerciseId : int, sets : int, reps : int, restSeconds : int) : void` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:74` |
| PlanController | `+ setFoodTargets(calories : double, protein : double, carbs : double, fat : double) : boolean` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:87` |
| PlanController | `+ confirmAssignment(startDate : Date, endDate : Date) : void` | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:101` |
| WorkoutController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:18` |
| WorkoutController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:23` |
| WorkoutController | `- workoutLog : WorkoutLog` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:24` |
| WorkoutController | `- plan : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:25` |
| WorkoutController | `+ selectLogWorkout() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:38` |
| WorkoutController | `+ chooseWorkoutType(workoutType : String) : List<Exercise>` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:43` |
| WorkoutController | `+ enterExercise(exerciseId : int, sets : int, reps : int, weight : double) : double` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:52` |
| WorkoutController | `+ submitWorkout(notes : String) : ProgressSummary` | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:68` |
| MealController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:16` |
| MealController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:20` |
| MealController | `- mealLog : MealLog` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:21` |
| MealController | `- selectedFood : Food` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:22` |
| MealController | `+ selectLogMeal() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:38` |
| MealController | `+ selectMealType(mealType : String) : List<Food>` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:43` |
| MealController | `+ searchFood(keyword : String) : List<Food>` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:49` |
| MealController | `+ selectFood(foodId : int) : Food` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:54` |
| MealController | `+ addFood(foodId : int, portionSize : double) : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:65` |
| MealController | `+ confirmMeal() : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:81` |
| GoalController | (class) | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:13` |
| GoalController | `- member : Member` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:18` |
| GoalController | `- goal : FitnessGoal` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:19` |
| GoalController | `- goalType : String` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:20` |
| GoalController | `- currentValue : double` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:21` |
| GoalController | `+ selectSetFitnessGoal() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:33` |
| GoalController | `+ selectGoalType(goalType : String) : double` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:38` |
| GoalController | `+ submitGoal(targetValue : double, targetDate : Date) : FitnessGoal` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:45` |
| GoalController | `+ confirmGoal() : void` | ✅ | `src/main/java/com/gymsync/bl/controller/GoalController.java:62` |
| AttendanceRegistry | (class) | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:16` |
| AttendanceRegistry | `- records : List<AttendanceRecord>` | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:18` |
| AttendanceRegistry | `+ findOpenRecord(person : User) : AttendanceRecord` | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:40` |
| AttendanceRegistry | `+ createCheckIn(person : User, time : DateTime) : AttendanceRecord` | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:47` |
| AttendanceRegistry | `+ isPresent(person : User, date : Date) : boolean` | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:54` |
| AttendanceRegistry | `+ countVisits(person : User, startDate : Date, endDate : Date) : int` | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:58` |
| AttendanceRegistry | `+ getRecords(startDate : Date, endDate : Date) : List<AttendanceRecord>` | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:63` |
| UserRegistry | (class) | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:24` |
| UserRegistry | `- users : List<User>` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:26` |
| UserRegistry | `+ isEmailOrPhoneUsed(email : String, phone : String) : boolean` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:63` |
| UserRegistry | `+ createMember(name : String, email : String, phone : String, dateOfBirth : Date, password : String) : Member` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:67` |
| UserRegistry | `+ findUser(userId : int) : User` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:73` |
| UserRegistry | `+ findMember(keyword : String) : Member` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:78` |
| UserRegistry | `+ searchMembers(keyword : String) : List<Member>` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:88` |
| UserRegistry | `+ getAllMembers() : List<Member>` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:97` |
| UserRegistry | `+ findTrainer(trainerId : int) : Trainer` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:101` |
| UserRegistry | `+ getActiveTrainers() : List<Trainer>` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:105` |
| UserRegistry | `+ findMembership(membershipId : int) : Membership` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:109` |
| UserRegistry | `+ getPayments(startDate : Date, endDate : Date) : List<Payment>` | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:118` |
| PlanCatalog | (class) | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:12` |
| PlanCatalog | `- plans : List<MembershipPlan>` | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:14` |
| PlanCatalog | `+ getPlans() : List<MembershipPlan>` | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:33` |
| PlanCatalog | `+ findPlan(planId : int) : MembershipPlan` | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:37` |
| PlanCatalog | `+ addPlan(planName : String, durationMonths : int, price : double) : MembershipPlan` | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:41` |
| PlanCatalog | `+ removePlan(planId : int) : void` | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:47` |
| Timetable | (class) | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:19` |
| Timetable | `- entries : List<ScheduleEntry>` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:21` |
| Timetable | `- areas : List<GymArea>` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:22` |
| Timetable | `+ getWeek(date : Date) : List<ScheduleEntry>` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:47` |
| Timetable | `+ findArea(areaId : int) : GymArea` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:56` |
| Timetable | `+ createEntry(entryType : String, trainer : Trainer, area : GymArea, date : Date, startTime : Time, endTime : Time, capacity : int) : ScheduleEntry` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:61` |
| Timetable | `+ findClashes(entry : ScheduleEntry) : List<ScheduleEntry>` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:66` |
| Timetable | `+ addEntry(entry : ScheduleEntry) : void` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:70` |
| Timetable | `+ removeEntry(entry : ScheduleEntry) : void` | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:74` |
| ExerciseLibrary | (class) | ✅ | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:12` |
| ExerciseLibrary | `- exercises : List<Exercise>` | ✅ | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:14` |
| ExerciseLibrary | `+ getExercises() : List<Exercise>` | ✅ | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:33` |
| ExerciseLibrary | `+ findExercise(exerciseId : int) : Exercise` | ✅ | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:37` |
| ExerciseLibrary | `+ addCustomExercise(name : String, type : String) : Exercise` | ✅ | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:41` |
| FoodCatalog | (class) | ✅ | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:12` |
| FoodCatalog | `- foods : List<Food>` | ✅ | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:14` |
| FoodCatalog | `+ searchFood(keyword : String) : List<Food>` | ✅ | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:34` |
| FoodCatalog | `+ findFood(foodId : int) : Food` | ✅ | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:39` |
| FoodCatalog | `+ addFood(food : Food) : void` | ✅ | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:43` |
| IPaymentGateway | (class) | ✅ | `src/main/java/com/gymsync/bl/service/IPaymentGateway.java:6` |
| IPaymentGateway | `+ processPayment(amount : double, method : String) : PaymentResult` | ✅ | `src/main/java/com/gymsync/bl/service/IPaymentGateway.java:8` |
| IPaymentGateway | `+ processRefund(transactionId : String, amount : double) : PaymentResult` | ✅ | `src/main/java/com/gymsync/bl/service/IPaymentGateway.java:10` |
| INotificationService | (class) | ✅ | `src/main/java/com/gymsync/bl/service/INotificationService.java:9` |
| INotificationService | `+ notify(user : User, message : String) : boolean` | ✅ | `src/main/java/com/gymsync/bl/service/INotificationService.java:12` |
| PaymentGatewayAdapter | (class) | ✅ | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:7` |
| PaymentGatewayAdapter | `- merchantId : String` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:11` |
| PaymentGatewayAdapter | `+ processPayment(amount : double, method : String) : PaymentResult` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:16` |
| PaymentGatewayAdapter | `+ processRefund(transactionId : String, amount : double) : PaymentResult` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:25` |
| PaymentResult | (class) | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:6` |
| PaymentResult | `- approved : boolean` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:8` |
| PaymentResult | `- transactionId : String` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:9` |
| PaymentResult | `- reason : String` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:10` |
| PaymentResult | `+ isApproved() : boolean` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:18` |
| PaymentResult | `+ getTransactionId() : String` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:22` |
| PaymentResult | `+ getReason() : String` | ✅ | `src/main/java/com/gymsync/bl/service/PaymentResult.java:26` |
| NotificationAdapter | (class) | ✅ | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:16` |
| NotificationAdapter | `- channel : String` | ✅ | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:20` |
| NotificationAdapter | `+ notify(user : User, message : String) : boolean` | ✅ | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:33` |
| Notification | (class) | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:11` |
| Notification | `- notificationId : int` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:17` |
| Notification | `- message : String` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:18` |
| Notification | `- channel : String` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:19` |
| Notification | `- sentTime : DateTime` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:20` |
| Notification | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:21` |
| Notification | `+ markSent() : void` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:55` |
| Notification | `+ markFailed() : void` | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:60` |
| User | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:13` |
| User | `# userId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:15` |
| User | `# name : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:16` |
| User | `# email : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:17` |
| User | `# phone : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:18` |
| User | `# passwordHash : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:19` |
| User | `# photoPath : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:20` |
| User | `+ getName() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:53` |
| User | `+ getEmail() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:57` |
| User | `+ getPhone() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:61` |
| User | `+ checkPassword(password : String) : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:65` |
| User | `# hashPassword(password : String) : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:74` |
| User | `{abstract} + getRole() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:90` |
| User | `{abstract} + canCheckIn() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/User.java:92` |
| Member | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:13` |
| Member | `- dateOfBirth : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:18` |
| Member | `+ getRole() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:66` |
| Member | `+ canCheckIn() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:72` |
| Member | `+ addMembership(plan : MembershipPlan) : Membership` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:76` |
| Member | `+ getActiveMembership() : Membership` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:82` |
| Member | `+ getCurrentValue(goalType : String) : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:87` |
| Member | `+ createGoal(goalType : String, startValue : double, targetValue : double, targetDate : Date) : FitnessGoal` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:111` |
| Member | `+ getActiveGoal() : FitnessGoal` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:118` |
| Member | `+ getActiveGoal(goalType : String) : FitnessGoal` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:122` |
| Member | `+ createWorkoutLog(date : Date) : WorkoutLog` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:137` |
| Member | `+ createMealLog(date : Date, mealType : String) : MealLog` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:143` |
| Member | `+ getRecentFoods() : List<Food>` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:150` |
| Member | `+ getDailyTotals(date : Date) : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:161` |
| Member | `+ getCalorieTarget() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:169` |
| Member | `+ buildProgressSummary(startDate : Date, endDate : Date) : ProgressSummary` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:174` |
| Member | `+ getCurrentPlan() : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:187` |
| Member | `+ assignPlan(plan : TrainingPlan) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:210` |
| Member | `+ getCurrentTrainer() : Trainer` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:214` |
| Member | `+ assignTrainer(trainer : Trainer, startDate : Date, endDate : Date) : TrainerAssignment` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:223` |
| Member | `+ addFeedback(feedback : Feedback) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:232` |
| Trainer | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:10` |
| Trainer | `- specialty : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:18` |
| Trainer | `- maxMembers : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:19` |
| Trainer | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:20` |
| Trainer | `+ getRole() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:52` |
| Trainer | `+ canCheckIn() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:58` |
| Trainer | `+ getAssignedMembers() : List<Member>` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:62` |
| Trainer | `+ findAssignedMember(memberId : int) : Member` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:70` |
| Trainer | `+ getMemberCount() : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:78` |
| Trainer | `+ hasCapacity() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:82` |
| Trainer | `+ getTemplate(planType : String) : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:87` |
| Trainer | `+ addAssignment(assignment : TrainerAssignment) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:97` |
| Trainer | `+ createPlan(member : Member, planType : String) : TrainingPlan` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:101` |
| Trainer | `+ createFeedback(member : Member, topic : String, feedbackType : String) : Feedback` | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:107` |
| Admin | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Admin.java:12` |
| Admin | `- accessLevel : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Admin.java:16` |
| Admin | `+ getRole() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Admin.java:32` |
| Admin | `+ canCheckIn() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Admin.java:38` |
| Report | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:26` |
| Report | `# reportId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:48` |
| Report | `# reportType : String` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:49` |
| Report | `# startDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:50` |
| Report | `# endDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:51` |
| Report | `# planId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:52` |
| Report | `# trainerId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:53` |
| Report | `# memberGroup : String` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:54` |
| Report | `# generatedOn : DateTime` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:55` |
| Report | `{static} + create(reportType : String) : Report` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:68` |
| Report | `+ setFilters(startDate : Date, endDate : Date, planId : int, trainerId : int, memberGroup : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:87` |
| Report | `+ validateFilters() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:96` |
| Report | `+ generate(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:100` |
| Report | `{abstract} # collectData(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:109` |
| Report | `+ export(format : String) : File` | ✅ | `src/main/java/com/gymsync/bl/domain/report/Report.java:112` |
| MembershipReport | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/report/MembershipReport.java:15` |
| MembershipReport | `# collectData(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/MembershipReport.java:22` |
| IncomeReport | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/report/IncomeReport.java:16` |
| IncomeReport | `# collectData(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/IncomeReport.java:23` |
| AttendanceReport | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/report/AttendanceReport.java:16` |
| AttendanceReport | `# collectData(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/AttendanceReport.java:23` |
| TrainerWorkloadReport | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/report/TrainerWorkloadReport.java:11` |
| TrainerWorkloadReport | `# collectData(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/TrainerWorkloadReport.java:18` |
| MemberActivityReport | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/report/MemberActivityReport.java:10` |
| MemberActivityReport | `# collectData(users : UserRegistry, attendance : AttendanceRegistry) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/report/MemberActivityReport.java:17` |
| AttendanceRecord | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:9` |
| AttendanceRecord | `- attendanceId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:11` |
| AttendanceRecord | `- checkInTime : DateTime` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:12` |
| AttendanceRecord | `- checkOutTime : DateTime` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:13` |
| AttendanceRecord | `- visitDuration : int` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:14` |
| AttendanceRecord | `+ isOpen() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:33` |
| AttendanceRecord | `+ checkOut(time : DateTime) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:38` |
| AttendanceRecord | `+ calculateDuration() : int` | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:47` |
| ScheduleEntry | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:10` |
| ScheduleEntry | `- entryId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:19` |
| ScheduleEntry | `- entryType : String` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:20` |
| ScheduleEntry | `- date : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:21` |
| ScheduleEntry | `- startTime : Time` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:22` |
| ScheduleEntry | `- endTime : Time` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:23` |
| ScheduleEntry | `- capacity : int` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:24` |
| ScheduleEntry | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:25` |
| ScheduleEntry | `+ clashesWith(other : ScheduleEntry) : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:56` |
| ScheduleEntry | `+ cancel() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:65` |
| GymArea | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/GymArea.java:6` |
| GymArea | `- areaId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/GymArea.java:8` |
| GymArea | `- areaName : String` | ✅ | `src/main/java/com/gymsync/bl/domain/GymArea.java:9` |
| GymArea | `- capacity : int` | ✅ | `src/main/java/com/gymsync/bl/domain/GymArea.java:10` |
| BodyMeasurement | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:8` |
| BodyMeasurement | `- measurementId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:10` |
| BodyMeasurement | `- date : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:11` |
| BodyMeasurement | `- weight : double` | ✅ | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:12` |
| BodyMeasurement | `+ getWeight() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:28` |
| FitnessGoal | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:10` |
| FitnessGoal | `- goalId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:26` |
| FitnessGoal | `- goalType : String` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:27` |
| FitnessGoal | `- startValue : double` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:28` |
| FitnessGoal | `- targetValue : double` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:29` |
| FitnessGoal | `- targetDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:30` |
| FitnessGoal | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:31` |
| FitnessGoal | `+ getGoalType() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:58` |
| FitnessGoal | `+ validate() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:63` |
| FitnessGoal | `+ isRealistic() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:71` |
| FitnessGoal | `+ activate() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:97` |
| FitnessGoal | `+ markReplaced() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:102` |
| FitnessGoal | `+ getPercentComplete(currentValue : double) : double` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:107` |
| FitnessGoal | `+ getRemaining(currentValue : double) : double` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:115` |
| FitnessGoal | `+ estimateFinishDate(currentValue : double) : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:120` |
| ProgressSummary | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:18` |
| ProgressSummary | `- startDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:28` |
| ProgressSummary | `- endDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:29` |
| ProgressSummary | `- workoutsPerWeek : double` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:30` |
| ProgressSummary | `- trainingVolume : double` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:31` |
| ProgressSummary | `- avgDailyCalories : double` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:32` |
| ProgressSummary | `- weightTrend : double` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:33` |
| ProgressSummary | `- visitCount : int` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:34` |
| ProgressSummary | `- workoutLogs : List<WorkoutLog>` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:35` |
| ProgressSummary | `- mealLogs : List<MealLog>` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:36` |
| ProgressSummary | `- measurements : List<BodyMeasurement>` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:37` |
| ProgressSummary | `+ calculate() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:48` |
| ProgressSummary | `+ setVisitCount(count : int) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:57` |
| ProgressSummary | `+ getDetailedRecords(chartId : String) : List<String>` | ✅ | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:62` |
| Membership | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:13` |
| Membership | `- membershipId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:48` |
| Membership | `- startDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:49` |
| Membership | `- endDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:50` |
| Membership | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:51` |
| Membership | `+ activate(startDate : Date) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:81` |
| Membership | `+ isActive() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:87` |
| Membership | `+ getStatus() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:92` |
| Membership | `+ getMember() : Member` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:104` |
| Membership | `+ addPayment(amount : double, method : String) : Payment` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:108` |
| Membership | `+ getPaymentHistory() : List<Payment>` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:114` |
| Membership | `+ getLastPayment() : Payment` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:119` |
| Membership | `+ getAvailableActions() : List<String>` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:129` |
| Membership | `+ getActionRules(actionType : String) : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:133` |
| Membership | `+ applyAction(actionType : String, reason : String, startDate : Date, endDate : Date) : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:142` |
| Membership | `+ changePlan(plan : MembershipPlan) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:161` |
| Membership | `+ renew() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:169` |
| Membership | `+ freeze(startDate : Date, endDate : Date) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:177` |
| Membership | `+ suspend(reason : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:189` |
| Membership | `+ calculateRefund() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:194` |
| Membership | `+ cancel(reason : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:208` |
| WorkoutLog | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:11` |
| WorkoutLog | `- workoutId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:16` |
| WorkoutLog | `- date : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:17` |
| WorkoutLog | `- notes : String` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:18` |
| WorkoutLog | `- totalVolume : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:19` |
| WorkoutLog | `- caloriesBurned : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:20` |
| WorkoutLog | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:21` |
| WorkoutLog | `+ addEntry(exercise : Exercise, sets : int, reps : int, weight : double) : WorkoutEntry` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:47` |
| WorkoutLog | `+ calculateTotalVolume() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:56` |
| WorkoutLog | `+ estimateCalories() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:62` |
| WorkoutLog | `+ setNotes(notes : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:68` |
| WorkoutLog | `+ complete() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:72` |
| MealLog | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:10` |
| MealLog | `- mealId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:20` |
| MealLog | `- date : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:21` |
| MealLog | `- mealType : String` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:22` |
| MealLog | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:23` |
| MealLog | `+ addItem(food : Food, portionSize : double) : MealItem` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:47` |
| MealLog | `+ calculateTotals() : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:54` |
| MealLog | `+ complete() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:58` |
| TrainerAssignment | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:9` |
| TrainerAssignment | `- assignmentId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:11` |
| TrainerAssignment | `- startDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:12` |
| TrainerAssignment | `- endDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:13` |
| TrainerAssignment | `- reason : String` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:14` |
| TrainerAssignment | `+ close(endDate : Date) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:44` |
| TrainerAssignment | `+ isActive() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:48` |
| Feedback | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:9` |
| Feedback | `- feedbackId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:21` |
| Feedback | `- topic : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:22` |
| Feedback | `- feedbackType : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:23` |
| Feedback | `- message : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:24` |
| Feedback | `- sentTime : DateTime` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:25` |
| Feedback | `- reply : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:26` |
| Feedback | `+ setMessage(message : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:50` |
| Feedback | `+ validate() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:55` |
| Feedback | `+ markSent() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:59` |
| Feedback | `+ addReply(text : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:63` |
| TrainingPlan | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:11` |
| TrainingPlan | `- planId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:28` |
| TrainingPlan | `- planType : String` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:29` |
| TrainingPlan | `- startDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:30` |
| TrainingPlan | `- endDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:31` |
| TrainingPlan | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:32` |
| TrainingPlan | `- dailyCalorieTarget : double` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:33` |
| TrainingPlan | `- proteinTarget : double` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:34` |
| TrainingPlan | `- carbsTarget : double` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:35` |
| TrainingPlan | `- fatTarget : double` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:36` |
| TrainingPlan | `+ copyFrom(source : TrainingPlan) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:67` |
| TrainingPlan | `+ addPlanExercise(dayNumber : int, exercise : Exercise, sets : int, reps : int, restSeconds : int) : PlanExercise` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:77` |
| TrainingPlan | `+ setFoodTargets(calories : double, protein : double, carbs : double, fat : double) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:81` |
| TrainingPlan | `+ validate() : boolean` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:89` |
| TrainingPlan | `+ schedule(startDate : Date, endDate : Date) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:102` |
| TrainingPlan | `+ activate() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:111` |
| TrainingPlan | `+ archive() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:115` |
| TrainingPlan | `+ getExercises() : List<Exercise>` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:120` |
| TrainingPlan | `+ getDailyCalorieTarget() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:124` |
| MembershipPlan | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:8` |
| MembershipPlan | `- planId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:10` |
| MembershipPlan | `- planName : String` | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:11` |
| MembershipPlan | `- durationMonths : int` | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:12` |
| MembershipPlan | `- price : double` | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:13` |
| MembershipPlan | `+ getPrice() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:30` |
| MembershipPlan | `+ calculateEndDate(startDate : Date) : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:35` |
| Payment | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:8` |
| Payment | `- paymentId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:14` |
| Payment | `- amount : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:15` |
| Payment | `- method : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:16` |
| Payment | `- paymentDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:17` |
| Payment | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:18` |
| Payment | `- transactionId : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:19` |
| Payment | `+ markApproved(transactionId : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:49` |
| Payment | `+ markFailed(reason : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:55` |
| Payment | `+ createRefund(amount : double) : Refund` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:59` |
| Payment | `+ getTransactionId() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:64` |
| Refund | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:9` |
| Refund | `- refundId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:14` |
| Refund | `- amount : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:15` |
| Refund | `- refundDate : Date` | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:16` |
| Refund | `- status : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:17` |
| Refund | `+ markPaid(transactionId : String) : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:38` |
| Refund | `+ markPending() : void` | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:42` |
| WorkoutEntry | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:6` |
| WorkoutEntry | `- sets : int` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:8` |
| WorkoutEntry | `- reps : int` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:9` |
| WorkoutEntry | `- weight : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:10` |
| WorkoutEntry | `- duration : int` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:11` |
| WorkoutEntry | `- distance : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:12` |
| WorkoutEntry | `+ getVolume() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:34` |
| MealItem | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/MealItem.java:6` |
| MealItem | `- portionSize : double` | ✅ | `src/main/java/com/gymsync/bl/domain/MealItem.java:8` |
| MealItem | `+ getNutrition() : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/domain/MealItem.java:20` |
| Food | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:7` |
| Food | `- foodId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:9` |
| Food | `- name : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:10` |
| Food | `- servingSize : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:11` |
| Food | `- calories : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:12` |
| Food | `- protein : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:13` |
| Food | `- carbs : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:14` |
| Food | `- fat : double` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:15` |
| Food | `+ getDetails() : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:39` |
| Food | `+ getNutritionFor(portionSize : double) : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:45` |
| NutritionInfo | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:6` |
| NutritionInfo | `- calories : double` | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:8` |
| NutritionInfo | `- protein : double` | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:9` |
| NutritionInfo | `- carbs : double` | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:10` |
| NutritionInfo | `- fat : double` | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:11` |
| NutritionInfo | `+ add(other : NutritionInfo) : NutritionInfo` | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:20` |
| NutritionInfo | `+ getCalories() : double` | ✅ | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:25` |
| PlanExercise | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:6` |
| PlanExercise | `- dayNumber : int` | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:8` |
| PlanExercise | `- sets : int` | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:9` |
| PlanExercise | `- reps : int` | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:10` |
| PlanExercise | `- restSeconds : int` | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:11` |
| Exercise | (class) | ✅ | `src/main/java/com/gymsync/bl/domain/Exercise.java:6` |
| Exercise | `- exerciseId : int` | ✅ | `src/main/java/com/gymsync/bl/domain/Exercise.java:8` |
| Exercise | `- name : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Exercise.java:9` |
| Exercise | `- type : String` | ✅ | `src/main/java/com/gymsync/bl/domain/Exercise.java:10` |

## 1b. Associations, compositions and inheritance

Rule (architecture §4): the role name at an association end is the field kept by the class at the other end.

| Edge | Checked | Status | Where |
|---|---|---|---|
| `Member [] --extends --> User []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:13` |
| `Trainer [] --extends --> User []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:10` |
| `Admin [] --extends --> User []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/Admin.java:12` |
| `MembershipReport [] --extends --> Report []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/report/MembershipReport.java:15` |
| `IncomeReport [] --extends --> Report []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/report/IncomeReport.java:16` |
| `AttendanceReport [] --extends --> Report []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/report/AttendanceReport.java:16` |
| `TrainerWorkloadReport [] --extends --> Report []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/report/TrainerWorkloadReport.java:11` |
| `MemberActivityReport [] --extends --> Report []` | extends | ✅ | `src/main/java/com/gymsync/bl/domain/report/MemberActivityReport.java:10` |
| `PaymentGatewayAdapter [] --realizes --> IPaymentGateway []` | implements | ✅ | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:7` |
| `NotificationAdapter [] --realizes --> INotificationService []` | implements | ✅ | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:16` |
| `Member [1 member] --composition purchases--> Membership [0..* memberships]` | Member.memberships | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:19` |
| `Member [1 member] --composition purchases--> Membership [0..* memberships]` | Membership.member | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:53` |
| `Membership [0..*] --assoc-> defined by--> MembershipPlan [1 plan]` | Membership.plan | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:54` |
| `Membership [1 membership] --composition is paid by--> Payment [1..* payments]` | Membership.payments | ✅ | `src/main/java/com/gymsync/bl/domain/Membership.java:55` |
| `Membership [1 membership] --composition is paid by--> Payment [1..* payments]` | Payment.membership | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:21` |
| `Payment [1 payment] --composition may get--> Refund [0..1 refund]` | Payment.refund | ✅ | `src/main/java/com/gymsync/bl/domain/Payment.java:20` |
| `Payment [1 payment] --composition may get--> Refund [0..1 refund]` | Refund.payment | ✅ | `src/main/java/com/gymsync/bl/domain/Refund.java:18` |
| `Member [1] --composition sets--> FitnessGoal [0..* goals]` | Member.goals | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:20` |
| `Member [1] --composition has--> BodyMeasurement [0..* measurements]` | Member.measurements | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:21` |
| `Member [1] --composition logs--> WorkoutLog [0..* workoutLogs]` | Member.workoutLogs | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:22` |
| `WorkoutLog [1 log] --composition contains--> WorkoutEntry [1..* entries]` | WorkoutLog.entries | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:22` |
| `WorkoutLog [1 log] --composition contains--> WorkoutEntry [1..* entries]` | WorkoutEntry.log | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:14` |
| `WorkoutEntry [0..*] --assoc-> performs--> Exercise [1 exercise]` | WorkoutEntry.exercise | ✅ | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:13` |
| `Member [1] --composition logs--> MealLog [0..* mealLogs]` | Member.mealLogs | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:23` |
| `MealLog [1 mealLog] --composition contains--> MealItem [1..* items]` | MealLog.items | ✅ | `src/main/java/com/gymsync/bl/domain/MealLog.java:24` |
| `MealLog [1 mealLog] --composition contains--> MealItem [1..* items]` | MealItem.mealLog | ✅ | `src/main/java/com/gymsync/bl/domain/MealItem.java:10` |
| `MealItem [0..*] --assoc-> refers to--> Food [1 food]` | MealItem.food | ✅ | `src/main/java/com/gymsync/bl/domain/MealItem.java:9` |
| `Food [] --dependency «create»--> NutritionInfo []` | creates new NutritionInfo | ✅ | `src/main/java/com/gymsync/bl/domain/Food.java:46` |
| `Member [] --dependency «create»--> ProgressSummary []` | creates new ProgressSummary | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:175` |
| `Member [1 member] --assoc<-> is given--> TrainerAssignment [0..* assignments]` | Member.assignments | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:24` |
| `Member [1 member] --assoc<-> is given--> TrainerAssignment [0..* assignments]` | TrainerAssignment.member | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:15` |
| `Trainer [1 trainer] --assoc<-> handles--> TrainerAssignment [0..* assignments]` | Trainer.assignments | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:21` |
| `Trainer [1 trainer] --assoc<-> handles--> TrainerAssignment [0..* assignments]` | TrainerAssignment.trainer | ✅ | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:16` |
| `Trainer [1] --assoc-> creates--> TrainingPlan [0..* createdPlans]` | Trainer.createdPlans | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:22` |
| `Member [1 member] --assoc<-> follows--> TrainingPlan [0..* plans]` | Member.plans | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:25` |
| `Member [1 member] --assoc<-> follows--> TrainingPlan [0..* plans]` | TrainingPlan.member | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:37` |
| `TrainingPlan [1 plan] --composition includes--> PlanExercise [0..* planExercises]` | TrainingPlan.planExercises | ✅ | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:38` |
| `TrainingPlan [1 plan] --composition includes--> PlanExercise [0..* planExercises]` | PlanExercise.plan | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:13` |
| `PlanExercise [0..*] --assoc-> uses--> Exercise [1 exercise]` | PlanExercise.exercise | ✅ | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:12` |
| `Trainer [1] --assoc-> gives--> Feedback [0..* givenFeedback]` | Trainer.givenFeedback | ✅ | `src/main/java/com/gymsync/bl/domain/Trainer.java:23` |
| `Member [1 member] --assoc<-> receives--> Feedback [0..* feedback]` | Member.feedback | ✅ | `src/main/java/com/gymsync/bl/domain/Member.java:26` |
| `Member [1 member] --assoc<-> receives--> Feedback [0..* feedback]` | Feedback.member | ✅ | `src/main/java/com/gymsync/bl/domain/Feedback.java:27` |
| `AttendanceRecord [0..*] --assoc-> records visit of--> User [1 person]` | AttendanceRecord.person | ✅ | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:15` |
| `ScheduleEntry [0..*] --assoc-> is held in--> GymArea [1 area]` | ScheduleEntry.area | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:26` |
| `ScheduleEntry [0..*] --assoc-> is led by--> Trainer [0..1 leader]` | ScheduleEntry.leader | ✅ | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:27` |
| `Admin [1] --assoc-> generates--> Report [0..* reports]` | Admin.reports | ✅ | `src/main/java/com/gymsync/bl/domain/Admin.java:17` |
| `Notification [0..*] --assoc-> is sent to--> User [1 recipient]` | Notification.recipient | ✅ | `src/main/java/com/gymsync/bl/service/Notification.java:23` |
| `NotificationAdapter [1] --assoc-> creates--> Notification [0..* notifications]` | NotificationAdapter.notifications | ✅ | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:21` |
| `PaymentGatewayAdapter [] --dependency «create»--> PaymentResult []` | creates new PaymentResult | ✅ | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:18` |
| `UserRegistry [1] --aggregation holds--> User [0..* users]` | UserRegistry.users | ✅ | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:26` |
| `PlanCatalog [1] --aggregation holds--> MembershipPlan [0..* plans]` | PlanCatalog.plans | ✅ | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:14` |
| `ExerciseLibrary [1] --aggregation holds--> Exercise [0..* exercises]` | ExerciseLibrary.exercises | ✅ | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:14` |
| `FoodCatalog [1] --aggregation holds--> Food [0..* foods]` | FoodCatalog.foods | ✅ | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:14` |
| `AttendanceRegistry [1] --aggregation holds--> AttendanceRecord [0..* records]` | AttendanceRegistry.records | ✅ | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:18` |
| `Timetable [1] --aggregation holds--> ScheduleEntry [0..* entries]` | Timetable.entries | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:21` |
| `Timetable [1] --aggregation holds--> GymArea [0..* areas]` | Timetable.areas | ✅ | `src/main/java/com/gymsync/bl/registry/Timetable.java:22` |
| `RegistrationController [] --assoc-> --> UserRegistry [1 users]` | RegistrationController.users | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:29` |
| `RegistrationController [] --assoc-> --> PlanCatalog [1 planCatalog]` | RegistrationController.planCatalog | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:30` |
| `RegistrationController [] --assoc-> --> IPaymentGateway [1 paymentGateway]` | RegistrationController.paymentGateway | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:31` |
| `RegistrationController [] --assoc-> --> INotificationService [1 notifier]` | RegistrationController.notifier | ✅ | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:32` |
| `WorkoutController [] --assoc-> --> ExerciseLibrary [1 library]` | WorkoutController.library | ✅ | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:27` |
| `MealController [] --assoc-> --> FoodCatalog [1 foodCatalog]` | MealController.foodCatalog | ✅ | `src/main/java/com/gymsync/bl/controller/MealController.java:27` |
| `ProgressController [] --assoc-> --> AttendanceRegistry [1 attendance]` | ProgressController.attendance | ✅ | `src/main/java/com/gymsync/bl/controller/ProgressController.java:28` |
| `PlanController [] --assoc-> --> ExerciseLibrary [1 library]` | PlanController.library | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:31` |
| `PlanController [] --assoc-> --> INotificationService [1 notifier]` | PlanController.notifier | ✅ | `src/main/java/com/gymsync/bl/controller/PlanController.java:32` |
| `FeedbackController [] --assoc-> --> INotificationService [1 notifier]` | FeedbackController.notifier | ✅ | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:39` |
| `TrainerAssignmentController [] --assoc-> --> UserRegistry [1 users]` | TrainerAssignmentController.users | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:30` |
| `TrainerAssignmentController [] --assoc-> --> AttendanceRegistry [1 attendance]` | TrainerAssignmentController.attendance | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:31` |
| `TrainerAssignmentController [] --assoc-> --> INotificationService [1 notifier]` | TrainerAssignmentController.notifier | ✅ | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:32` |
| `MembershipController [] --assoc-> --> UserRegistry [1 users]` | MembershipController.users | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:29` |
| `MembershipController [] --assoc-> --> IPaymentGateway [1 paymentGateway]` | MembershipController.paymentGateway | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:31` |
| `MembershipController [] --assoc-> --> INotificationService [1 notifier]` | MembershipController.notifier | ✅ | `src/main/java/com/gymsync/bl/controller/MembershipController.java:32` |
| `ScheduleController [] --assoc-> --> Timetable [1 timetable]` | ScheduleController.timetable | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:29` |
| `ScheduleController [] --assoc-> --> UserRegistry [1 users]` | ScheduleController.users | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:30` |
| `ScheduleController [] --assoc-> --> INotificationService [1 notifier]` | ScheduleController.notifier | ✅ | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:31` |
| `ReportController [] --assoc-> --> UserRegistry [1 users]` | ReportController.users | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:30` |
| `ReportController [] --assoc-> --> AttendanceRegistry [1 attendance]` | ReportController.attendance | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:31` |
| `ReportController [] --assoc-> --> Report [1 report]` | ReportController.report | ✅ | `src/main/java/com/gymsync/bl/controller/ReportController.java:27` |
| `AttendanceController [] --assoc-> --> UserRegistry [1 users]` | AttendanceController.users | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:26` |
| `AttendanceController [] --assoc-> --> AttendanceRegistry [1 attendance]` | AttendanceController.attendance | ✅ | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:27` |

## 2. Sequence diagrams vs controller methods

Each system event is a public controller method. Every message drawn after it is checked: sent by that method in the drawn order, sent from a private helper, or sent inside a callee (the diagram also shows messages between domain objects). Step numbers are commented in the code (`// SD UC-xx step n`).

| Diagram | Message | Status | Note |
|---|---|---|---|
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | **RegistrationController.selectRegister()** | ✅ | system event |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | **RegistrationController.submitRegistration()** | ✅ | system event |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | `isEmailOrPhoneUsed()` | ✅ | sent in `submitRegistration()` in drawn order |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | `createMember()` | ✅ | sent in `submitRegistration()` in drawn order |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | `hashPassword()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | `getPlans()` | ✅ | sent from a private helper of RegistrationController |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | **RegistrationController.selectPlan()** | ✅ | system event |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | `findPlan()` | ✅ | sent in `selectPlan()` in drawn order |
| UC-01 Register and Purchase Membership (Part 1: Register and choose a plan, steps 1-6) | `getPrice()` | ✅ | sent in `selectPlan()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | **RegistrationController.confirmPayment()** | ✅ | system event |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `addMembership()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `addPayment()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `processPayment()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `authorize()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `isApproved()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `markFailed()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `getReason()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `markApproved()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `getTransactionId()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `activate()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `calculateEndDate()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `notify()` | ✅ | sent in `confirmPayment()` in drawn order |
| UC-01 Register and Purchase Membership (Part 2: Pay, steps 7-9) | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-01 Register and Purchase Membership (Part 3: View dashboard, step 10) | **RegistrationController.viewDashboard()** | ✅ | system event |
| UC-01 Register and Purchase Membership (Part 3: View dashboard, step 10) | `getActiveMembership()` | ✅ | sent in `viewDashboard()` in drawn order |
| UC-01 Register and Purchase Membership (Part 3: View dashboard, step 10) | `getStatus()` | ✅ | sent in `viewDashboard()` in drawn order |
| UC-02 Set Fitness Goal | **GoalController.selectSetFitnessGoal()** | ✅ | system event |
| UC-02 Set Fitness Goal | **GoalController.selectGoalType()** | ✅ | system event |
| UC-02 Set Fitness Goal | `getCurrentValue()` | ✅ | sent in `selectGoalType()` in drawn order |
| UC-02 Set Fitness Goal | **GoalController.submitGoal()** | ✅ | system event |
| UC-02 Set Fitness Goal | `createGoal()` | ✅ | sent in `submitGoal()` in drawn order |
| UC-02 Set Fitness Goal | `validate()` | ✅ | sent in `submitGoal()` in drawn order |
| UC-02 Set Fitness Goal | `isRealistic()` | ✅ | sent in `submitGoal()` in drawn order |
| UC-02 Set Fitness Goal | **GoalController.confirmGoal()** | ✅ | system event |
| UC-02 Set Fitness Goal | `getActiveGoal()` | ✅ | sent in `confirmGoal()` in drawn order |
| UC-02 Set Fitness Goal | `markReplaced()` | ✅ | sent in `confirmGoal()` in drawn order |
| UC-02 Set Fitness Goal | `activate()` | ✅ | sent in `confirmGoal()` in drawn order |
| UC-03 Log Workout | **WorkoutController.selectLogWorkout()** | ✅ | system event |
| UC-03 Log Workout | `getCurrentPlan()` | ✅ | sent in `selectLogWorkout()` in drawn order |
| UC-03 Log Workout | **WorkoutController.chooseWorkoutType()** | ✅ | system event |
| UC-03 Log Workout | `createWorkoutLog()` | ✅ | sent in `chooseWorkoutType()` in drawn order |
| UC-03 Log Workout | `getExercises()` | ✅ | sent in `chooseWorkoutType()` in drawn order |
| UC-03 Log Workout | `getExercises()` | ✅ | sent in `chooseWorkoutType()` in drawn order |
| UC-03 Log Workout | **WorkoutController.enterExercise()** | ✅ | system event |
| UC-03 Log Workout | `findExercise()` | ✅ | sent in `enterExercise()` in drawn order |
| UC-03 Log Workout | `addEntry()` | ✅ | sent in `enterExercise()` in drawn order |
| UC-03 Log Workout | `calculateTotalVolume()` | ✅ | sent in `enterExercise()` in drawn order |
| UC-03 Log Workout | `getVolume()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-03 Log Workout | `estimateCalories()` | ✅ | sent in `enterExercise()` in drawn order |
| UC-03 Log Workout | **WorkoutController.submitWorkout()** | ✅ | system event |
| UC-03 Log Workout | `setNotes()` | ✅ | sent in `submitWorkout()` in drawn order |
| UC-03 Log Workout | `complete()` | ✅ | sent in `submitWorkout()` in drawn order |
| UC-03 Log Workout | `buildProgressSummary()` | ✅ | sent in `submitWorkout()` in drawn order |
| UC-04 Log Meals | **MealController.selectLogMeal()** | ✅ | system event |
| UC-04 Log Meals | **MealController.selectMealType()** | ✅ | system event |
| UC-04 Log Meals | `createMealLog()` | ✅ | sent in `selectMealType()` in drawn order |
| UC-04 Log Meals | `getRecentFoods()` | ✅ | sent in `selectMealType()` in drawn order |
| UC-04 Log Meals | **MealController.searchFood()** | ✅ | system event |
| UC-04 Log Meals | **MealController.searchFood()** | ✅ | system event |
| UC-04 Log Meals | **MealController.selectFood()** | ✅ | system event |
| UC-04 Log Meals | `findFood()` | ✅ | sent in `selectFood()` in drawn order |
| UC-04 Log Meals | `getDetails()` | ✅ | sent in `selectFood()` in drawn order |
| UC-04 Log Meals | **MealController.addFood()** | ✅ | system event |
| UC-04 Log Meals | `addItem()` | ✅ | sent in `addFood()` in drawn order |
| UC-04 Log Meals | `calculateTotals()` | ✅ | sent in `addFood()` in drawn order |
| UC-04 Log Meals | `getNutrition()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-04 Log Meals | `getNutritionFor()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-04 Log Meals | **MealController.confirmMeal()** | ✅ | system event |
| UC-04 Log Meals | `complete()` | ✅ | sent in `confirmMeal()` in drawn order |
| UC-04 Log Meals | `getDailyTotals()` | ✅ | sent in `confirmMeal()` in drawn order |
| UC-04 Log Meals | `getCalorieTarget()` | ✅ | sent in `confirmMeal()` in drawn order |
| UC-04 Log Meals | `getCalories()` | ✅ | sent in `confirmMeal()` in drawn order |
| UC-05 View Member Progress | **ProgressController.selectMyProgress()** | ✅ | system event |
| UC-05 View Member Progress | **ProgressController.selectDateRange()** | ✅ | system event |
| UC-05 View Member Progress | `buildProgressSummary()` | ✅ | sent in `selectDateRange()` in drawn order |
| UC-05 View Member Progress | `countVisits()` | ✅ | sent in `selectDateRange()` in drawn order |
| UC-05 View Member Progress | `setVisitCount()` | ✅ | sent in `selectDateRange()` in drawn order |
| UC-05 View Member Progress | `calculate()` | ✅ | sent in `selectDateRange()` in drawn order |
| UC-05 View Member Progress | **ProgressController.viewGoalProgress()** | ✅ | system event |
| UC-05 View Member Progress | `getActiveGoal()` | ✅ | sent in `viewGoalProgress()` in drawn order |
| UC-05 View Member Progress | `getGoalType()` | ✅ | sent in `viewGoalProgress()` in drawn order |
| UC-05 View Member Progress | `getCurrentValue()` | ✅ | sent in `viewGoalProgress()` in drawn order |
| UC-05 View Member Progress | `getPercentComplete()` | ✅ | sent in `viewGoalProgress()` in drawn order |
| UC-05 View Member Progress | `getRemaining()` | ✅ | sent in `viewGoalProgress()` in drawn order |
| UC-05 View Member Progress | `estimateFinishDate()` | ✅ | sent in `viewGoalProgress()` in drawn order |
| UC-05 View Member Progress | **ProgressController.selectChart()** | ✅ | system event |
| UC-05 View Member Progress | `getDetailedRecords()` | ✅ | sent in `selectChart()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | **PlanController.selectAssignPlan()** | ✅ | system event |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `findAssignedMember()` | ✅ | sent in `selectAssignPlan()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `getActiveGoal()` | ✅ | sent in `selectAssignPlan()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `buildProgressSummary()` | ✅ | sent in `selectAssignPlan()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `getCurrentPlan()` | ✅ | sent in `selectAssignPlan()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | **PlanController.choosePlanType()** | ✅ | system event |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `createPlan()` | ✅ | sent in `choosePlanType()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `getTemplate()` | ✅ | sent in `choosePlanType()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `copyFrom()` | ✅ | sent in `choosePlanType()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 1: steps 1-4) | `copyFrom()` | ✅ | sent in `choosePlanType()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | **PlanController.addExercise()** | ✅ | system event |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `findExercise()` | ✅ | sent in `addExercise()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `addPlanExercise()` | ✅ | sent in `addExercise()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | **PlanController.setFoodTargets()** | ✅ | system event |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | **PlanController.setFoodTargets()** | ✅ | system event |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `validate()` | ✅ | sent in `setFoodTargets()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | **PlanController.confirmAssignment()** | ✅ | system event |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `schedule()` | ✅ | sent in `confirmAssignment()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `assignPlan()` | ✅ | sent in `confirmAssignment()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `activate()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `archive()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `notify()` | ✅ | sent in `confirmAssignment()` in drawn order |
| UC-06 Assign Workout and Nutrition Plan (Part 2: steps 5-11) | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-07 Send Feedback | **FeedbackController.selectSendFeedback()** | ✅ | system event |
| UC-07 Send Feedback | `getAssignedMembers()` | ✅ | sent in `selectSendFeedback()` in drawn order |
| UC-07 Send Feedback | **FeedbackController.selectMember()** | ✅ | system event |
| UC-07 Send Feedback | `findAssignedMember()` | ✅ | sent in `selectMember()` in drawn order |
| UC-07 Send Feedback | `buildProgressSummary()` | ✅ | sent in `selectMember()` in drawn order |
| UC-07 Send Feedback | `getActiveGoal()` | ✅ | sent in `selectMember()` in drawn order |
| UC-07 Send Feedback | **FeedbackController.chooseFeedbackTopic()** | ✅ | system event |
| UC-07 Send Feedback | `createFeedback()` | ✅ | sent in `chooseFeedbackTopic()` in drawn order |
| UC-07 Send Feedback | **FeedbackController.submitFeedback()** | ✅ | system event |
| UC-07 Send Feedback | `setMessage()` | ✅ | sent in `submitFeedback()` in drawn order |
| UC-07 Send Feedback | `validate()` | ✅ | sent in `submitFeedback()` in drawn order |
| UC-07 Send Feedback | `addFeedback()` | ✅ | sent in `submitFeedback()` in drawn order |
| UC-07 Send Feedback | `notify()` | ✅ | sent in `submitFeedback()` in drawn order |
| UC-07 Send Feedback | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-07 Send Feedback | `markSent()` | ✅ | sent in `submitFeedback()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | **TrainerAssignmentController.searchMember()** | ✅ | system event |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `findMember()` | ✅ | sent in `searchMember()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `getActiveGoal()` | ✅ | sent in `searchMember()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `getCurrentTrainer()` | ✅ | sent in `searchMember()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | **TrainerAssignmentController.viewTrainers()** | ✅ | system event |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `getActiveTrainers()` | ✅ | sent in `viewTrainers()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `getMemberCount()` | ✅ | sent in `viewTrainers()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `isPresent()` | ✅ | sent in `viewTrainers()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | **TrainerAssignmentController.selectTrainer()** | ✅ | system event |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `findTrainer()` | ✅ | sent in `selectTrainer()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `hasCapacity()` | ✅ | sent in `selectTrainer()` in drawn order |
| UC-08 Assign Trainer to Member (Part 1: steps 1-6) | `isPresent()` | ✅ | sent in `selectTrainer()` in drawn order |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | **TrainerAssignmentController.confirmAssignment()** | ✅ | system event |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `assignTrainer()` | ✅ | sent in `confirmAssignment()` in drawn order |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `close()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `addAssignment()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `notify()` | ✅ | sent in `confirmAssignment()` in drawn order |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `notify()` | ✅ | sent in `confirmAssignment()` in drawn order |
| UC-08 Assign Trainer to Member (Part 2: steps 7-9) | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-09 Manage Memberships (Part 1: steps 1-8) | **MembershipController.selectMemberships()** | ✅ | system event |
| UC-09 Manage Memberships (Part 1: steps 1-8) | `getAllMembers()` | ✅ | sent in `selectMemberships()` in drawn order |
| UC-09 Manage Memberships (Part 1: steps 1-8) | **MembershipController.searchMember()** | ✅ | system event |
| UC-09 Manage Memberships (Part 1: steps 1-8) | `searchMembers()` | ✅ | sent in `searchMember()` in drawn order |
| UC-09 Manage Memberships (Part 1: steps 1-8) | **MembershipController.selectMembership()** | ✅ | system event |
| UC-09 Manage Memberships (Part 1: steps 1-8) | `findMembership()` | ✅ | sent in `selectMembership()` in drawn order |
| UC-09 Manage Memberships (Part 1: steps 1-8) | `getPaymentHistory()` | ✅ | sent in `selectMembership()` in drawn order |
| UC-09 Manage Memberships (Part 1: steps 1-8) | `getAvailableActions()` | ✅ | sent in `selectMembership()` in drawn order |
| UC-09 Manage Memberships (Part 1: steps 1-8) | **MembershipController.selectAction()** | ✅ | system event |
| UC-09 Manage Memberships (Part 1: steps 1-8) | `getActionRules()` | ✅ | sent in `selectAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | **MembershipController.confirmAction()** | ✅ | system event |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `calculateRefund()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `cancel()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `applyAction()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `applyAction()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `changePlan()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `renew()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `freeze()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `suspend()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `getMember()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `notify()` | ✅ | sent in `confirmAction()` in drawn order |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `getLastPayment()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `createRefund()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `getTransactionId()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `processRefund()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `refund()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `isApproved()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `markPaid()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `getTransactionId()` | ✅ | sent from a private helper of MembershipController |
| UC-09 Manage Memberships (Part 2: steps 9-11) | `markPending()` | ✅ | sent from a private helper of MembershipController |
| UC-10 Manage Schedules | **ScheduleController.selectSchedules()** | ✅ | system event |
| UC-10 Manage Schedules | `getWeek()` | ✅ | sent in `selectSchedules()` in drawn order |
| UC-10 Manage Schedules | **ScheduleController.selectAddEntry()** | ✅ | system event |
| UC-10 Manage Schedules | **ScheduleController.submitEntry()** | ✅ | system event |
| UC-10 Manage Schedules | `findTrainer()` | ✅ | sent in `submitEntry()` in drawn order |
| UC-10 Manage Schedules | `findArea()` | ✅ | sent in `submitEntry()` in drawn order |
| UC-10 Manage Schedules | `createEntry()` | ✅ | sent in `submitEntry()` in drawn order |
| UC-10 Manage Schedules | `findClashes()` | ✅ | sent in `submitEntry()` in drawn order |
| UC-10 Manage Schedules | `clashesWith()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-10 Manage Schedules | **ScheduleController.confirmChange()** | ✅ | system event |
| UC-10 Manage Schedules | `addEntry()` | ✅ | sent in `confirmChange()` in drawn order |
| UC-10 Manage Schedules | `notify()` | ✅ | sent in `confirmChange()` in drawn order |
| UC-10 Manage Schedules | `send()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-11 Generate Reports | **ReportController.selectReports()** | ✅ | system event |
| UC-11 Generate Reports | **ReportController.selectReportType()** | ✅ | system event |
| UC-11 Generate Reports | `create()` | ✅ | create message (constructor via its Creator, or Report.create) |
| UC-11 Generate Reports | **ReportController.generateReport()** | ✅ | system event |
| UC-11 Generate Reports | `setFilters()` | ✅ | sent in `generateReport()` in drawn order |
| UC-11 Generate Reports | `validateFilters()` | ✅ | sent in `generateReport()` in drawn order |
| UC-11 Generate Reports | `generate()` | ✅ | sent in `generateReport()` in drawn order |
| UC-11 Generate Reports | `collectData()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-11 Generate Reports | `collectData()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-11 Generate Reports | `getPayments()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-11 Generate Reports | `getRecords()` | ✅ | sent inside a callee (domain/registry/service), not by the controller |
| UC-11 Generate Reports | **ReportController.exportReport()** | ✅ | system event |
| UC-11 Generate Reports | `export()` | ✅ | sent in `exportReport()` in drawn order |
| UC-12 Record Attendance | **AttendanceController.scanId()** | ✅ | system event |
| UC-12 Record Attendance | `findUser()` | ✅ | sent in `scanId()` in drawn order |
| UC-12 Record Attendance | `findOpenRecord()` | ✅ | sent in `scanId()` in drawn order |
| UC-12 Record Attendance | `getRole()` | ✅ | sent in `scanId()` in drawn order |
| UC-12 Record Attendance | `canCheckIn()` | ✅ | sent in `scanId()` in drawn order |
| UC-12 Record Attendance | **AttendanceController.confirmIdentity()** | ✅ | system event |
| UC-12 Record Attendance | **AttendanceController.confirmCheckIn()** | ✅ | system event |
| UC-12 Record Attendance | `createCheckIn()` | ✅ | sent in `confirmCheckIn()` in drawn order |
| UC-12 Record Attendance | **AttendanceController.scanId()** | ✅ | system event |
| UC-12 Record Attendance | `findUser()` | ✅ | sent in `scanId()` in drawn order |
| UC-12 Record Attendance | `findOpenRecord()` | ✅ | sent in `scanId()` in drawn order |
| UC-12 Record Attendance | **AttendanceController.confirmCheckOut()** | ✅ | system event |
| UC-12 Record Attendance | `checkOut()` | ✅ | sent in `confirmCheckOut()` in drawn order |
| UC-12 Record Attendance | `calculateDuration()` | ✅ | sent in `confirmCheckOut()` in drawn order |

## 3. OOP audit

No `instanceof`, no casts to domain types, no public non-final fields, no `if`/`switch` on the role or class. Role-based choices use maps (`MainFrame.homes`, `Report.TYPES`) and overriding (`getRole`, `canCheckIn`, `collectData`).

### Public setters

Classes of the design (UI screens are not in the class diagram).

| Class | Setter | Status | Why allowed | Where |
|---|---|---|---|---|
| Feedback | `setMessage` | ✅ | in Appendix A | `src/main/java/com/gymsync/bl/domain/Feedback.java:50` |
| NotificationAdapter | `setOnline` | ✅ | marked // addition | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:49` |
| PaymentGatewayAdapter | `setOnline` | ✅ | marked // addition | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:34` |
| ProgressSummary | `setVisitCount` | ✅ | in Appendix A | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:57` |
| Report | `setFilters` | ✅ | in Appendix A | `src/main/java/com/gymsync/bl/domain/report/Report.java:87` |
| SessionController | `setPaymentGatewayOnline` | ✅ | marked // addition | `src/main/java/com/gymsync/bl/controller/SessionController.java:56` |
| SessionController | `setNotificationsOnline` | ✅ | marked // addition | `src/main/java/com/gymsync/bl/controller/SessionController.java:61` |
| TrainerAssignment | `setReason` | ✅ | marked // addition | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:40` |
| TrainerAssignmentController | `setSubstituteReason` | ✅ | marked // addition | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:130` |
| TrainingPlan | `setFoodTargets` | ✅ | in Appendix A | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:81` |
| WorkoutLog | `setNotes` | ✅ | in Appendix A | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:68` |

## 4. Code marked `// addition:`

Every addition must be listed in architecture §11.

| Class | Where | Section | Status | What |
|---|---|---|---|---|
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:17` | §11.5 | ✅ | "generates" association |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:24` | §11.4 | ✅ | restore constructor, used only by stores |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:42` | §11.5 | ✅ | - |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:47` | §11.5 | ✅ | - |
| Admin | `src/main/java/com/gymsync/bl/domain/Admin.java:52` | §11.4 | ✅ | getter for display and persistence |
| AppContext | `src/main/java/com/gymsync/app/AppContext.java:37` | §11.1 | ✅ | composition root. Opens the database, builds and loads the registries in the |
| AttendanceController | `src/main/java/com/gymsync/bl/controller/AttendanceController.java:88` | §11.8 | ✅ | multi-value returns (rule §5.3) and the 2a search ---- |
| AttendanceRecord | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:23` | §11.4 | ✅ | restore constructor, used only by stores |
| AttendanceRecord | `src/main/java/com/gymsync/bl/domain/AttendanceRecord.java:51` | §11.4 | ✅ | getters for display and persistence |
| AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:22` | §11.3 | ✅ | store + user lookup (UserRegistry loads first) |
| AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:28` | §11.3 | ✅ | - |
| AttendanceRegistry | `src/main/java/com/gymsync/bl/registry/AttendanceRegistry.java:34` | §11.3 | ✅ | - |
| AttendanceStore | `src/main/java/com/gymsync/db/AttendanceStore.java:12` | §11.1 | ✅ | reads and snapshot-saves table attendance_records for AttendanceRegistry. |
| BodyMeasurement | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:20` | §11.4 | ✅ | restore constructor, used only by stores |
| BodyMeasurement | `src/main/java/com/gymsync/bl/domain/BodyMeasurement.java:32` | §11.4 | ✅ | getters for display and persistence |
| Database | `src/main/java/com/gymsync/db/Database.java:22` | §11.1 | ✅ | the SQLite file. Runs schema.sql on open and gives each load/save one connection |
| Database | `src/main/java/com/gymsync/db/Database.java:50` | §11.9 | ✅ | files made before the inbox "read" flag get the column, existing rows unread |
| Exercise | `src/main/java/com/gymsync/bl/domain/Exercise.java:18` | §11.4 | ✅ | restore constructor, used only by stores |
| Exercise | `src/main/java/com/gymsync/bl/domain/Exercise.java:25` | §11.4 | ✅ | getters for display and persistence |
| ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:17` | §11.3 | ✅ | - |
| ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:22` | §11.3 | ✅ | - |
| ExerciseLibrary | `src/main/java/com/gymsync/bl/registry/ExerciseLibrary.java:28` | §11.3 | ✅ | - |
| ExerciseStore | `src/main/java/com/gymsync/db/ExerciseStore.java:10` | §11.1 | ✅ | reads and snapshot-saves table exercises for ExerciseLibrary. |
| Feedback | `src/main/java/com/gymsync/bl/domain/Feedback.java:36` | §11.4 | ✅ | restore constructor, used only by stores. Links both the trainer and the member. |
| Feedback | `src/main/java/com/gymsync/bl/domain/Feedback.java:67` | §11.4 | ✅ | getters for display and persistence |
| FeedbackController | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:42` | §11.8b | ✅ | UserRegistry is needed only for save() (architecture §9) |
| FeedbackController | `src/main/java/com/gymsync/bl/controller/FeedbackController.java:98` | §11.8 | ✅ | multi-value returns (rule §5.3) ---- |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:32` | §11.5 | ✅ | needed by estimateFinishDate |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:33` | §11.5 | ✅ | UC-02 6b |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:44` | §11.4 | ✅ | restore constructor, used only by stores (and the seeder for a past createdOn) |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:82` | §11.5 | ✅ | UC-02 6b, the safest target the BR-10 limits allow by the target date |
| FitnessGoal | `src/main/java/com/gymsync/bl/domain/FitnessGoal.java:138` | §11.4 | ✅ | getters for display and persistence |
| Food | `src/main/java/com/gymsync/bl/domain/Food.java:27` | §11.4 | ✅ | restore constructor, used only by stores |
| Food | `src/main/java/com/gymsync/bl/domain/Food.java:49` | §11.4 | ✅ | getters for display and persistence |
| FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:17` | §11.3 | ✅ | - |
| FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:22` | §11.3 | ✅ | - |
| FoodCatalog | `src/main/java/com/gymsync/bl/registry/FoodCatalog.java:28` | §11.3 | ✅ | - |
| FoodStore | `src/main/java/com/gymsync/db/FoodStore.java:10` | §11.1 | ✅ | reads and snapshot-saves table foods for FoodCatalog. |
| GoalController | `src/main/java/com/gymsync/bl/controller/GoalController.java:26` | §11.8b | ✅ | UserRegistry is needed only for save() (architecture §9) |
| GoalController | `src/main/java/com/gymsync/bl/controller/GoalController.java:74` | §11.8 | ✅ | multi-value returns (rule §5.3) ---- |
| GymArea | `src/main/java/com/gymsync/bl/domain/GymArea.java:18` | §11.4 | ✅ | restore constructor, used only by stores |
| GymArea | `src/main/java/com/gymsync/bl/domain/GymArea.java:25` | §11.4 | ✅ | getters for display and persistence |
| GymSyncException | `src/main/java/com/gymsync/bl/controller/GymSyncException.java:4` | §11.1 | ✅ | a "break" frame of a sequence diagram. The message is shown to the user as is. |
| Ids | `src/main/java/com/gymsync/bl/domain/Ids.java:7` | §11.4 | ✅ | hands out the next id per table. Stores call seed() after loading. |
| MealController | `src/main/java/com/gymsync/bl/controller/MealController.java:30` | §11.8b | ✅ | UserRegistry is needed only for save() (architecture §9) |
| MealController | `src/main/java/com/gymsync/bl/controller/MealController.java:97` | §11.8 | ✅ | UC-04 6a, a new food with approximate values |
| MealController | `src/main/java/com/gymsync/bl/controller/MealController.java:108` | §11.8 | ✅ | multi-value returns (rule §5.3) ---- |
| MealItem | `src/main/java/com/gymsync/bl/domain/MealItem.java:24` | §11.4 | ✅ | getters for display and persistence |
| MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java:32` | §11.4 | ✅ | restore constructor, used only by stores |
| MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java:41` | §11.4 | ✅ | used by MealItem's constructor |
| MealLog | `src/main/java/com/gymsync/bl/domain/MealLog.java:65` | §11.4 | ✅ | getters for display and persistence |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:33` | §11.4 | ✅ | restore constructor, used only by stores |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:40` | §11.4 | ✅ | used by the restore constructors of the parts |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:236` | §11.6 | ✅ | - |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:243` | §11.6 | ✅ | read-only lists |
| Member | `src/main/java/com/gymsync/bl/domain/Member.java:272` | §11.4 | ✅ | getters for display and persistence |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:52` | §11.5 | ✅ | BR-6 |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:63` | §11.4 | ✅ | restore constructor, used only by stores |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:76` | §11.4 | ✅ | used by Payment's restore constructor |
| Membership | `src/main/java/com/gymsync/bl/domain/Membership.java:212` | §11.4 | ✅ | getters for display and persistence |
| MembershipController | `src/main/java/com/gymsync/bl/controller/MembershipController.java:34` | §11.8b | ✅ | PlanCatalog for CHANGE_PLAN and 3a (manage plans) |
| MembershipController | `src/main/java/com/gymsync/bl/controller/MembershipController.java:134` | §11.8 | ✅ | CHANGE_PLAN plan choice, 3a plans, multi-value returns ---- |
| MembershipPlan | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:22` | §11.4 | ✅ | restore constructor, used only by stores |
| MembershipPlan | `src/main/java/com/gymsync/bl/domain/MembershipPlan.java:39` | §11.4 | ✅ | getters for display and persistence |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:22` | §11.9 | ✅ | unread messages are shown in bold in the inbox |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:33` | §11.4 | ✅ | restore constructor, used only by NotificationStore |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:45` | §11.9 | ✅ | the receiver opened the message in the inbox |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:50` | §11.9 | ✅ | - |
| Notification | `src/main/java/com/gymsync/bl/service/Notification.java:64` | §11.4 | ✅ | getters for display and persistence |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:26` | §11.9 | ✅ | store + user lookup (UserRegistry loads first) |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:46` | §11.9 | ✅ | ---- |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:48` | §11.9 | ✅ | Demo toggle; back online, the messages that failed meanwhile are sent now |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:56` | §11.9 | ✅ | the Demo menu shows the real state; always true at start-up (not saved) |
| NotificationAdapter | `src/main/java/com/gymsync/bl/service/NotificationAdapter.java:61` | §11.9 | ✅ | the inbox marks a message read when it is opened |
| NotificationStore | `src/main/java/com/gymsync/db/NotificationStore.java:12` | §11.1 | ✅ | reads and snapshot-saves table notifications for NotificationAdapter. |
| NutritionInfo | `src/main/java/com/gymsync/bl/domain/NutritionInfo.java:29` | §11.4 | ✅ | getters for display |
| Payment | `src/main/java/com/gymsync/bl/domain/Payment.java:31` | §11.4 | ✅ | restore constructor, used only by stores (and the seeder for past dates) |
| Payment | `src/main/java/com/gymsync/bl/domain/Payment.java:44` | §11.4 | ✅ | used by Refund's restore constructor |
| Payment | `src/main/java/com/gymsync/bl/domain/Payment.java:68` | §11.4 | ✅ | getters for display and persistence |
| PaymentGatewayAdapter | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:33` | §11.9 | ✅ | Demo menu toggle |
| PaymentGatewayAdapter | `src/main/java/com/gymsync/bl/service/PaymentGatewayAdapter.java:38` | §11.9 | ✅ | the Demo menu shows the real state; always true at start-up (not saved) |
| PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:17` | §11.3 | ✅ | - |
| PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:22` | §11.3 | ✅ | - |
| PlanCatalog | `src/main/java/com/gymsync/bl/registry/PlanCatalog.java:28` | §11.3 | ✅ | - |
| PlanController | `src/main/java/com/gymsync/bl/controller/PlanController.java:35` | §11.8b | ✅ | UserRegistry is needed only for save() (architecture §9) |
| PlanController | `src/main/java/com/gymsync/bl/controller/PlanController.java:116` | §11.8 | ✅ | lists for the screen and multi-value returns (rule §5.3) ---- |
| PlanExercise | `src/main/java/com/gymsync/bl/domain/PlanExercise.java:26` | §11.4 | ✅ | getters for display and persistence |
| PlanStore | `src/main/java/com/gymsync/db/PlanStore.java:10` | §11.1 | ✅ | reads and snapshot-saves table membership_plans for PlanCatalog. |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:26` | §11.8 | ✅ | UC-05 1a; null in the member's own view |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:32` | §11.8b | ✅ | UserRegistry is needed only for recordWeight's save() |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:40` | §11.8 | ✅ | UC-05 1a, the trainer picks one of the assigned members; others are denied |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:50` | §11.8 | ✅ | the trainer's member list for 1a |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:98` | §11.8 | ✅ | records today's body weight (weight goals need it) |
| ProgressController | `src/main/java/com/gymsync/bl/controller/ProgressController.java:110` | §11.8 | ✅ | multi-value returns (rule §5.3) ---- |
| ProgressSummary | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:78` | §11.7 | ✅ | bars for one chart, in date order. Workouts and volume per week (label = the |
| ProgressSummary | `src/main/java/com/gymsync/bl/domain/ProgressSummary.java:109` | §11.4 | ✅ | getters for display |
| Refund | `src/main/java/com/gymsync/bl/domain/Refund.java:27` | §11.4 | ✅ | restore constructor, used only by stores |
| Refund | `src/main/java/com/gymsync/bl/domain/Refund.java:46` | §11.4 | ✅ | getters for display and persistence |
| RegistrationController | `src/main/java/com/gymsync/bl/controller/RegistrationController.java:107` | §11.8 | ✅ | multi-value returns of the SSD (rule §5.3) ---- |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:57` | §11.5 | ✅ | report result |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:76` | §11.4 | ✅ | restore for stores (a factory, because the subclass is chosen by type) |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:138` | §11.5 | ✅ | used by subclasses in collectData() |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:175` | §11.5 | ✅ | the bar chart shown with the table |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:180` | §11.5 | ✅ | getters for the result |
| Report | `src/main/java/com/gymsync/bl/domain/report/Report.java:193` | §11.4 | ✅ | getters for display and persistence |
| ReportController | `src/main/java/com/gymsync/bl/controller/ReportController.java:34` | §11.8b | ✅ | the admin keeps the report history; PlanCatalog lists the plan filter |
| ReportController | `src/main/java/com/gymsync/bl/controller/ReportController.java:87` | §11.8 | ✅ | filter lists ---- |
| ScheduleController | `src/main/java/com/gymsync/bl/controller/ScheduleController.java:92` | §11.8 | ✅ | 3a cancel, other weeks, form lists ---- |
| ScheduleEntry | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:41` | §11.4 | ✅ | restore constructor, used only by stores |
| ScheduleEntry | `src/main/java/com/gymsync/bl/domain/ScheduleEntry.java:69` | §11.4 | ✅ | getters for display and persistence |
| Seeder | `src/main/java/com/gymsync/db/Seeder.java:38` | §11.1 | ✅ | demo data from prd.md §8, built with the normal domain methods, then saved. |
| Session | `src/main/java/com/gymsync/app/Session.java:6` | §11.1 | ✅ | the logged-in user (the "logged in" precondition of UC-02 to UC-12). |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:13` | §11.2 | ✅ | login, logout, inbox and the Demo menu toggles. Not a use-case controller, so it |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:55` | §11.2 | ✅ | Demo menu toggle |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:60` | §11.2 | ✅ | Demo menu toggle; switching back online sends the FAILED messages |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:65` | §11.2 | ✅ | the Demo menu and header show the real state (online at every start) |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:70` | §11.2 | ✅ | - |
| SessionController | `src/main/java/com/gymsync/bl/controller/SessionController.java:75` | §11.2 | ✅ | the inbox marks a message read when the receiver opens it |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:26` | §11.3 | ✅ | store + trainer lookup (UserRegistry loads first) |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:32` | §11.3 | ✅ | - |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:41` | §11.3 | ✅ | - |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:78` | §11.3 | ✅ | UC-10 3a, cancel an entry by id |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:83` | §11.3 | ✅ | the area list of the entry form |
| Timetable | `src/main/java/com/gymsync/bl/registry/Timetable.java:88` | §11.3 | ✅ | Timetable creates the areas it holds (used by the seeder) |
| TimetableStore | `src/main/java/com/gymsync/db/TimetableStore.java:15` | §11.1 | ✅ | reads and snapshot-saves tables gym_areas and schedule_entries for Timetable. |
| Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java:33` | §11.4 | ✅ | restore constructor, used only by stores |
| Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java:42` | §11.4 | ✅ | used by restore constructors of TrainingPlan and Feedback |
| Trainer | `src/main/java/com/gymsync/bl/domain/Trainer.java:113` | §11.4 | ✅ | getters for display and persistence |
| TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:26` | §11.4 | ✅ | restore constructor, used only by stores. Links both sides. |
| TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:39` | §11.5 | ✅ | UC-08 6a, why a substitute trainer was chosen |
| TrainerAssignment | `src/main/java/com/gymsync/bl/domain/TrainerAssignment.java:53` | §11.4 | ✅ | getters for display and persistence |
| TrainerAssignmentController | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:111` | §11.8 | ✅ | multi-value returns (rule §5.3) and the 6a reason ---- |
| TrainerAssignmentController | `src/main/java/com/gymsync/bl/controller/TrainerAssignmentController.java:129` | §11.8d | ✅ | UC-08 6a, the substitute's reason |
| TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:46` | §11.4 | ✅ | restore constructor, used only by stores. Links both the trainer and the member. |
| TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:61` | §11.4 | ✅ | used by PlanExercise's constructor |
| TrainingPlan | `src/main/java/com/gymsync/bl/domain/TrainingPlan.java:128` | §11.4 | ✅ | getters for display and persistence |
| User | `src/main/java/com/gymsync/bl/domain/User.java:30` | §11.4 | ✅ | restore constructor, used only by stores |
| User | `src/main/java/com/gymsync/bl/domain/User.java:40` | §11.4 | ✅ | getters for display and persistence |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:27` | §11.3 | ✅ | typed lists |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:37` | §11.3 | ✅ | store + lookups into the catalogs loaded before it (architecture §6 start-up order) |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:46` | §11.3 | ✅ | - |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:58` | §11.3 | ✅ | - |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:77` | §11.3 | ✅ | matches ID, email, phone or full name exactly, else the first partial name match. |
| UserRegistry | `src/main/java/com/gymsync/bl/registry/UserRegistry.java:126` | §11.3 | ✅ | ---- |
| UserStore | `src/main/java/com/gymsync/db/UserStore.java:35` | §11.1 | ✅ | reads and snapshot-saves the tables owned by UserRegistry (architecture §6). |
| WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:30` | §11.8b | ✅ | UserRegistry is needed only for save() (architecture §9) |
| WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:84` | §11.8 | ✅ | UC-03 5a, a new exercise typed by the member |
| WorkoutController | `src/main/java/com/gymsync/bl/controller/WorkoutController.java:94` | §11.8 | ✅ | multi-value returns (rule §5.3) ---- |
| WorkoutEntry | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:24` | §11.4 | ✅ | restore constructor, used only by stores |
| WorkoutEntry | `src/main/java/com/gymsync/bl/domain/WorkoutEntry.java:38` | §11.4 | ✅ | getters for display and persistence |
| WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:29` | §11.4 | ✅ | restore constructor, used only by stores |
| WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:41` | §11.4 | ✅ | used by WorkoutEntry's restore constructor |
| WorkoutLog | `src/main/java/com/gymsync/bl/domain/WorkoutLog.java:80` | §11.4 | ✅ | getters for display and persistence |

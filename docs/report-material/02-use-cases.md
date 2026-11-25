# 02 - Use cases as implemented

"Must" scope (from `docs/prd.md` §4) = main success scenario + the extensions drawn in the D5 sequence diagrams. "Should" = extensions that are not drawn. Every status below is "Done" for the Must scope; anything missing is listed under **Not implemented**. Messages are quoted from the code; the ones marked ✔ were also seen in the scripted UI run of `07-testing.md`.

Paths are relative to `src/main/java/com/gymsync/`. Saving: every controller saves at the end of its confirming event; a registry `save()` rewrites all tables it owns in one transaction (see `05-database.md`). Notifications are saved by the notification adapter on every `notify()`.

Common to all screens: every controller call is wrapped by `ui/Dialogs.attempt(...)`, which shows a `GymSyncException` message in an error dialog. Field parsing in `ui/Form.java` gives "Enter a number for <field>.", "Enter a whole number for <field>." or "Enter <field> as yyyy-MM-dd, for example 2026-12-31."

---

## UC-01 Register and Purchase Membership — **Status: Done**

- **Actor:** new user (becomes Member); supporting: Payment Gateway, Notification Service.
- **Screens:** `ui/LoginPanel.java` → `ui/member/RegisterScreen.java` → `ui/member/MemberHome.java` (Dashboard).
- **On screen:**
  1. Login screen: **Register as new member**.
  2. Form: **Name**, **Email**, **Phone**, **Date of birth** (yyyy-MM-dd), **Password** (with eye/reveal button) → **Create account**.
  3. Plan step: **Plan** (Monthly / Quarterly / Yearly) shows "Quarterly: 3 month(s). Total Rs 11,000."; **Payment method** (CARD, BANK_TRANSFER, MOBILE_WALLET) → **Confirm payment**.
  4. Success dialog, then the member's home with **Dashboard** (Plan, Status, Start date, End date, Receipt).
  5. A logged-in member without an active membership sees "You have no active membership…" and **Buy membership** on the Dashboard (same plan/payment steps). **Back to login** / **Back to dashboard** leaves the screen.
- **Controller** `bl/controller/RegistrationController.java`, in call order: `selectRegister()` → `submitRegistration(name, email, phone, dateOfBirth, password)` → `selectPlan(planId)` → `confirmPayment(planId, paymentMethod)` → `viewDashboard()`.
- **Domain / registry calls:** `UserRegistry.isEmailOrPhoneUsed`, `UserRegistry.createMember` (→ `new Member` → `User.hashPassword`, salted SHA-256), `Session.start`, `PlanCatalog.getPlans/findPlan`, `MembershipPlan.getPrice`, `Member.addMembership` (creates `Membership`, status PENDING), `Membership.addPayment` (creates `Payment`), `IPaymentGateway.processPayment`, `Payment.markApproved/markFailed`, `Membership.activate(today)` (→ `MembershipPlan.calculateEndDate`), `INotificationService.notify`, `Member.getActiveMembership`, `Membership.getStatus`.
- **Saved:** `users.save()` after `submitRegistration` (new member) and after `confirmPayment` (membership + payment, also when the payment failed); the confirmation notification.
- **Extensions implemented:**
  - **4a** email or phone already used — trigger: register with `ahmed@gymsync.pk` or phone `03004444444` → ✔ "This email or phone number is already registered. Log in instead, or use password recovery."
  - **4b** (should) field / password rules — "Fill in your name, phone and date of birth.", "Enter a valid email address, for example name@example.com.", "The password needs at least 8 characters, with a letter and a digit." (BR-2).
  - **8a** payment declined / gateway down — trigger: **Demo → Payment gateway offline**, then **Confirm payment** → ✔ "Payment failed: Payment gateway did not respond. Your membership is not active yet. Try again." The payment is stored as FAILED and the membership stays PENDING; switching the gateway back on and paying again works.
  - **9a** (should) notification fails → kept as FAILED and re-sent later (see UC-07 notes / `06-architecture.md`).
- **Success message:** ✔ "Payment approved. Receipt TX-140582 for Rs 11,000. / Your Quarterly membership is now active." (transaction number varies).
- **Not implemented / limitations:** the 4a message mentions "password recovery", but there is no password recovery feature. Each retry after 8a creates a new PENDING membership (as drawn), so the Memberships screen (UC-09) later lists the failed attempt too. No photo upload (placeholder).

## UC-02 Set Fitness Goal — **Status: Done**

- **Actor:** Member. **Screen:** `ui/member/SetGoalScreen.java` (sidebar **Set Fitness Goal**).
- **On screen:** **Goal type** (WEIGHT_LOSS, MUSCLE_GAIN, STRENGTH, ENDURANCE, WORKOUTS_PER_WEEK) → **Current value** is filled in → **Target value**, **Target date** → **Check goal** → summary (and for 6b a warning plus **Use the safer target**) → **Confirm goal**.
- **Controller** `bl/controller/GoalController.java`: `selectSetFitnessGoal()` → `selectGoalType(goalType)` → `submitGoal(targetValue, targetDate)` → `confirmGoal()`.
- **Domain calls:** `Member.getCurrentValue` (BR-9: latest weight / heaviest lift in 30 days / workouts in 30 or 7 days), `Member.createGoal` (creates `FitnessGoal`), `FitnessGoal.validate`, `FitnessGoal.isRealistic`, `FitnessGoal.getSuggestedTarget` (addition), `Member.getActiveGoal(type)`, `FitnessGoal.markReplaced`, `FitnessGoal.activate` (sets `flaggedForTrainer` when unrealistic).
- **Saved:** `users.save()` in `confirmGoal` (`fitness_goals`; the replaced goal gets status REPLACED).
- **Validation (BR-10):** target date in the future, target > 0, below the start for WEIGHT_LOSS and above it otherwise; realistic = at most 1 kg/week loss, 0.5 kg/week gain, 7 workouts/week.
- **Extensions implemented:**
  - **6a** — trigger: target 90 with current 80 (WEIGHT_LOSS) → ✔ "Check the target. The date must be in the future, and the target must be below your current value for weight loss (above it otherwise). If your current weight shows 0, record your weight in My Progress first."
  - **6b** — trigger: 80 → 70 kg in 2 weeks → ✔ "WEIGHT_LOSS: from 80 to 70 by … Warning: this target is not realistic. A safer target is 78. Use it, or confirm to keep yours (your trainer will be told)." Keeping it: ✔ "Goal saved as Active. Your trainer can see it, marked as ambitious." The trainer sees "(marked: target may not be realistic)" in Assign Plan.
  - **8a** no trainer yet → the goal is saved anyway (flow test `goalIsSavedEvenWithoutATrainer8a`).
- **Not implemented / limitations:** a new member has no body weight, so a weight goal starts from 0 until a weight is recorded in **My Progress → Record weight (kg)**; the 6a message tells the user this.

## UC-03 Log Workout — **Status: Done**

- **Actor:** Member. **Screen:** `ui/member/LogWorkoutScreen.java` (sidebar **Log Workout**).
- **On screen:** today's date in the title; options **From my plan** / **Custom workout** → **Start workout** → **Exercise**, **Sets**, **Reps**, **Weight (kg, 0 = body weight)** → **Add exercise** (repeat; table and label "Total volume … kg, about … kcal") → optional **New exercise...** → **Notes** → **Submit workout** → weekly summary dialog.
- **Controller** `bl/controller/WorkoutController.java`: `selectLogWorkout()` → `chooseWorkoutType(workoutType)` → `enterExercise(exerciseId, sets, reps, weight)` (repeated) → `submitWorkout(notes)`; addition `addCustomExercise(name, type)` for 5a.
- **Domain / registry calls:** `Member.getCurrentPlan` (BR-20 activation), `Member.createWorkoutLog` (creates `WorkoutLog`), `TrainingPlan.getExercises` or `ExerciseLibrary.getExercises`, `ExerciseLibrary.findExercise`, `WorkoutLog.addEntry` (creates `WorkoutEntry`), `WorkoutLog.calculateTotalVolume` (→ `WorkoutEntry.getVolume`), `WorkoutLog.estimateCalories`, `setNotes`, `complete`, `Member.buildProgressSummary` (this week).
- **Saved:** `users.save()` in `submitWorkout` (`workout_logs`, `workout_entries`); 5a saves the library (`exercises`).
- **Rules (BR-11):** volume = sets × reps × weight; calories ≈ 0.1 × volume + 4 × total sets; sets and reps > 0, weight ≥ 0.
- **Extensions implemented:**
  - **3a** no plan → **From my plan** is disabled and "No plan assigned yet: custom workout only." is shown (✔ disabled for a new member).
  - **5a** (should) **New exercise...** adds a typed exercise to the library ("Type the exercise name." if empty).
  - **6a** (should) — trigger: sets -1 → ✔ "Sets and reps must be above 0 and weight cannot be negative."
- **Other messages:** "Choose a workout type first.", "Add at least one exercise before submitting the workout." Success ✔ "Workout saved. / This week: 1 workout(s), training volume 3,000 kg."
- **Not implemented / limitations:** 8a (saving fails → keep draft). `WorkoutEntry` has `duration` and `distance` (from the diagram) but the screen never fills them, so cardio is logged as sets/reps/weight. An abandoned (not submitted) workout stays in memory as DRAFT until restart and is never saved.

## UC-04 Log Meals — **Status: Done**

- **Actor:** Member. **Screen:** `ui/member/LogMealScreen.java` (sidebar **Log Meals**).
- **On screen:** **Meal type** (BREAKFAST, LUNCH, DINNER, SNACK) → **Start meal** (list shows "Recent foods") → **Find food** + **Search** (list "Search results") → click a food (its details appear, e.g. "Roti (1 piece): 120 kcal, protein 3.0 g, carbs 25.0 g, fat 1.0 g") → **Portion (servings)** → **Add food** (label "This meal: … kcal, protein … g, carbs … g, fat … g") → repeat → **Confirm meal**. **New food...** opens a small form (Name, Serving size, Calories, Protein, Carbs, Fat).
- **Controller** `bl/controller/MealController.java`: `selectLogMeal()` → `selectMealType(mealType)` → `searchFood(keyword)` → `selectFood(foodId)` → `addFood(foodId, portionSize)` → `confirmMeal()`; addition `addNewFood(...)` for 6a.
- **Domain / registry calls:** `Member.createMealLog` (creates `MealLog`), `Member.getRecentFoods`, `FoodCatalog.searchFood/findFood`, `Food.getDetails`, `MealLog.addItem` (creates `MealItem`), `MealLog.calculateTotals` (→ `MealItem.getNutrition` → `Food.getNutritionFor`), `MealLog.complete`, `Member.getDailyTotals`, `Member.getCalorieTarget` (active plan's target, else 2,000 kcal, BR-12).
- **Saved:** `users.save()` in `confirmMeal` (`meal_logs`, `meal_items`); 6a saves the catalog (`foods`).
- **Extensions implemented:**
  - **12a** — trigger: Chicken Biryani × 4 + Lassi × 1 for a member with the 2,000 kcal default → ✔ "Meal saved. / Today: 2,220 kcal of your 2,000 kcal target. / Notice: you are over your daily calorie target."
  - **6a** (should) — trigger: search "halwa puri" → ✔ "No food found. Use 'New food...' to add it with approximate values."; the new food is saved to the catalog ("Give the food a name, and use 0 or more for each nutrient." on bad input).
  - **9a** (should) — trigger: portion 0 → ✔ "Portion must be above 0. Enter the number of servings, for example 1.5."
- **Other messages:** "Choose a meal type first.", "Select the food first." / "Select a food first.", "That food is not in the catalog. Search again or add it as a new food.", "Add at least one food before confirming the meal."
- **Not implemented:** 12b (saving fails → keep draft).

## UC-05 View Member Progress — **Status: Done**

- **Actor:** Member; Trainer for assigned members (extension 1a). **Screen:** `ui/member/ProgressScreen.java` (member: **My Progress**; trainer: **Member Progress → Member → Open progress**).
- **On screen:** **From** (today − 30 days) / **to** (today) → **Show**; totals line "Workouts per week … | Training volume … kg | Average daily calories … | Weight trend … kg"; goal line "Goal WEIGHT_LOSS (88 to 80 by …): 37.5% complete, 5 to go, expected finish …"; **Visits: N (details)**; four charts — Workouts per week, Training volume per week, Calories per day (bars) and Body weight (line) — each "click for details"; member only: weight field + **Record weight (kg)**.
- **Controller** `bl/controller/ProgressController.java`: `selectMyProgress()` → `selectDateRange(startDate, endDate)` → `viewGoalProgress()` → `selectChart(chartId)`; additions `selectMemberProgress(memberId)` (1a) and `recordWeight(weight)`.
- **Domain / registry calls:** `Member.buildProgressSummary` (creates `ProgressSummary`), `AttendanceRegistry.countVisits`, `ProgressSummary.setVisitCount/calculate/getChartData/getDetailedRecords`, `Member.getActiveGoal`, `FitnessGoal.getGoalType`, `Member.getCurrentValue`, `FitnessGoal.getPercentComplete/getRemaining/estimateFinishDate`, `Trainer.findAssignedMember` (1a), `Member.addMeasurement` (record weight).
- **Saved:** nothing for viewing; `recordWeight` saves `users` (`body_measurements`).
- **Extensions implemented:**
  - **6a** no active goal — trigger: log in as Bilal → ✔ "No active goal: totals only." plus a **Set Fitness Goal** button.
  - **1a** (should, built) — trainer picks an assigned member; an unassigned member gives "Access denied: this member is not assigned to you." (flow test); trainers do not see **Record weight** ("Only the member can record their own weight." if called).
- **Other messages:** "The end date must be on or after the start date.", "Choose a date range first.", "Enter your weight in kg, for example 72.5." When there is no progress yet: "not enough progress yet to estimate a finish date."
- **Not implemented:** 4a (no records → links; empty charts only show "No data for this period"), 8a (PDF export; out of scope in `docs/prd.md` §7).

## UC-06 Assign Workout and Nutrition Plan — **Status: Done**

- **Actor:** Trainer; supporting: Notification Service. **Screen:** `ui/trainer/AssignPlanScreen.java` (sidebar **Assign Plan**).
- **On screen:** **Member** (assigned members) or **or member ID** → **Select member** (summary: goal, last 7 days, current plan) → **Plan type** (WORKOUT, NUTRITION, BOTH) + **Source** (NEW, TEMPLATE, COPY_PREVIOUS) → **Create plan** (table filled for TEMPLATE / COPY_PREVIOUS) → **Exercise**, **Day**, **Sets**, **Reps**, **Rest (seconds)** → **Add exercise** → **Calories (kcal/day)**, **Protein (g)**, **Carbs (g)**, **Fat (g)** → **Check plan** → **Start date**, **End date** → **Confirm assignment**.
- **Controller** `bl/controller/PlanController.java`: `selectAssignPlan(memberId)` → `choosePlanType(planType, planSource)` → `addExercise(dayNumber, exerciseId, sets, reps, restSeconds)` (repeated) → `setFoodTargets(calories, protein, carbs, fat)` → `confirmAssignment(startDate, endDate)`.
- **Domain / registry calls:** `Trainer.findAssignedMember`, `Member.getActiveGoal`, `Member.buildProgressSummary` (last 7 days), `Member.getCurrentPlan`, `Trainer.createPlan` (creates `TrainingPlan`), `Trainer.getTemplate`, `TrainingPlan.copyFrom`, `ExerciseLibrary.findExercise`, `TrainingPlan.addPlanExercise` (creates `PlanExercise`), `TrainingPlan.setFoodTargets/validate/schedule`, `Member.assignPlan`, `INotificationService.notify`.
- **Saved:** `users.save()` in `confirmAssignment` (`training_plans`, `plan_exercises`); notification to the member. The plan becomes ACTIVE (and the old one ARCHIVED) the next time `Member.getCurrentPlan()` is called on or after the start date (BR-20).
- **Validation (BR-13):** WORKOUT/BOTH need ≥ 1 exercise; NUTRITION/BOTH need ≥ 1,200 kcal and no negative macros; start ≤ end.
- **Extensions implemented:**
  - **2a** — trigger: **or member ID** = 7 (Bilal, Sana's member) → ✔ "Access denied: this member is not assigned to you."
  - **8a** — trigger: NUTRITION, NEW, 900 kcal → **Check plan** → ✔ "The plan is not accepted. A workout plan needs at least one exercise; a nutrition plan needs at least 1,200 kcal a day and no negative targets."
- **Other messages:** "Choose a member, or type a member ID.", "Choose a member first.", "Choose the plan type first.", "Pick an exercise and use day 1 or later, at least 1 set and 1 rep, and 0 or more seconds of rest.", "Complete and check the plan first.", "The start date must be on or before the end date." Success ✔ "Plan assigned to Ahmed Khan. It becomes active on … and the member has been notified." The member receives ✔ "Ali Raza assigned you a new both plan from … to …."
- **Not implemented:** 10a (ask "replace now or after the current plan"); the new plan always replaces the old one on its start date. 11a is covered by the notification retry.

## UC-07 Send Feedback — **Status: Done**

- **Actor:** Trainer; supporting: Notification Service. **Screen:** `ui/trainer/SendFeedbackScreen.java` (sidebar **Send Feedback**).
- **On screen:** **Member** → **Select member** (last 7 days and goal) → **Topic** (WORKOUT, MEALS, OVERALL) + **Type** (PRAISE, CORRECTION, SUGGESTION) → **Write message** (three ready-made message buttons per type appear) → message box with counter "n / 1000" ("(too long)" above 1000) → **Send feedback** → "Sent yyyy-MM-dd HH:mm."
- **Controller** `bl/controller/FeedbackController.java`: `selectSendFeedback()` → `selectMember(memberId)` → `chooseFeedbackTopic(topic, feedbackType)` → `submitFeedback(message)`.
- **Domain calls:** `Trainer.getAssignedMembers/findAssignedMember`, `Member.buildProgressSummary` (last 7 days), `Member.getActiveGoal`, `Trainer.createFeedback` (creates `Feedback`), `Feedback.setMessage/validate`, `Member.addFeedback`, `INotificationService.notify`, `Feedback.markSent`.
- **Saved:** `users.save()` (`feedback`); the notification carries the message text so the member reads it in the inbox.
- **Extensions implemented:**
  - **2a** — trigger: log in as Omar → ✔ "You have no assigned members yet, so there is nobody to send feedback to." (shown on the screen; the use case ends).
  - **8a** — trigger: empty message → ✔ "Write a message of 1 to 1000 characters." (also > 1000 characters, flow test).
  - **9a** (should) — with **Demo → Notification service offline** the feedback is still saved; the notification is FAILED until the service is switched back on, the receiver logs in, or the app restarts (flow tests `feedbackIsSavedEvenWhenTheNotificationFails9a`, `failedMessagesAreSentAtTheNextStartUp`).
- **Not implemented:** 7a (cancel → save a draft). `Feedback.addReply` exists (diagram operation) but no screen lets a member reply.

## UC-08 Assign Trainer to Member — **Status: Done**

- **Actor:** Admin; supporting: Notification Service. **Screen:** `ui/admin/AssignTrainerScreen.java` (sidebar **Assign Trainer**).
- **On screen:** **Member (name, ID or phone)** + **Search** (profile: name, ID, phone, goal, current trainer) → **View trainers** (table: Trainer, Specialty, Members "2 / 25", Present today Yes/No) → select a row → **Select trainer** → result line → **Start date**, **End date (blank = permanent)**, **Reason (substitute)** → **Confirm assignment**.
- **Controller** `bl/controller/TrainerAssignmentController.java`: `searchMember(keyword)` → `viewTrainers(memberId)` → `selectTrainer(trainerId)` → `confirmAssignment(memberId, trainerId, startDate, endDate)`; addition `setSubstituteReason(reason)`.
- **Domain / registry calls:** `UserRegistry.findMember`, `Member.getActiveGoal/getCurrentTrainer`, `UserRegistry.getActiveTrainers/findTrainer`, `Trainer.getMemberCount/hasCapacity`, `AttendanceRegistry.isPresent`, `Member.assignTrainer` (closes the old assignment with `close(today)`, creates `TrainerAssignment`, calls `Trainer.addAssignment`), `TrainerAssignment.setReason` (addition), `notify` to member and trainer.
- **Saved:** `users.save()` (`trainer_assignments`); two notifications.
- **Extensions implemented:**
  - **1a** — trigger: search "nobody" → ✔ `No member matches "nobody". Search again by name, ID or phone.`
  - **6a** — trigger: select Sana (not checked in today) → ✔ "Warning: Sana Malik is not present today or has no room. Available instead: Ali Raza. Pick a substitute (or keep Sana Malik) and write the reason below; it is recorded." Confirming without a reason → ✔ "Write the reason for this choice (6a: the first choice was full or absent)."; with a reason → ✔ "Zara Noor is now assigned to Ali Raza. Both have been notified." The reason is stored in `trainer_assignments.reason`.
  - **4a** (should, partly) no trainer available → only the message "No trainer is available. The member stays without a trainer for now."
- **Other messages:** "Search for the member first.", "Choose one of the active trainers.", "Select the trainer first.", "Select a trainer in the table.", "Give a start date, and an end date after it if the assignment is temporary."
- **Not implemented:** 4a "Pending assignment" state (no such state is stored).

## UC-09 Manage Memberships — **Status: Done**

- **Actor:** Admin; supporting: Payment Gateway, Notification Service. **Screen:** `ui/admin/MembershipsScreen.java` (sidebar **Memberships**).
- **On screen:** **Search members** + **Search** (table: ID, Member, Phone, Membership status) → click a member → **Membership** (that member's memberships, e.g. "#5 Quarterly ACTIVE") → **Open membership** (plan, dates, status, frozen-until, payments table: Date, Amount, Method, Status, Transaction, Refund) → **Action** (only the actions allowed now, BR-5) + **Choose action** (rules text, plus "Refund due now: Rs …" for CANCEL or "Charge: Rs … (cash)" for RENEW) → **New plan (change plan)**, **Reason**, **Freeze from**, **Freeze until** → **Confirm**. Section **Membership Plans** (3a): table Plan/Months/Price, **Name**, **Months**, **Price**, **Add plan**, **Remove selected plan**.
- **Controller** `bl/controller/MembershipController.java`: `selectMemberships()` → `searchMember(keyword)` → `selectMembership(membershipId)` → `selectAction(actionType)` → `confirmAction(membershipId, actionType, reason, startDate, endDate)`; additions `selectNewPlan(planId)`, `addPlan(...)`, `removePlan(planId)`.
- **Domain / registry calls:** `UserRegistry.getAllMembers/searchMembers/findMembership`, `Membership.getPaymentHistory/getAvailableActions/getActionRules`, CANCEL: `Membership.calculateRefund`, `Membership.cancel`, then (refund > 0) `Membership.getLastPayment`, `Payment.createRefund` (creates `Refund`), `Payment.getTransactionId`, `IPaymentGateway.processRefund`, `Refund.markPaid/markPending`; other actions: `Membership.applyAction` (→ `renew`, `freeze`, `suspend`), CHANGE_PLAN `Membership.changePlan`; `Membership.getMember`, `notify`.
- **Saved:** `users.save()` (`memberships`, `payments`, `refunds`); 3a saves `membership_plans`; notification to the member.
- **Rules:** BR-5 actions per status; BR-6 freeze 1-3 months only from ACTIVE, end date moves forward; BR-7 renew from max(today, end date) with a cash payment of the plan price; BR-8 refund: full within 7 days of the start, later unused share × 0.90.
- **Extensions implemented:**
  - **10a** — trigger: CANCEL Zara (started today) → ✔ "Refund due now: Rs 11,000." → ✔ "Done. Status CANCELLED, ends 2027-02-25. / Refund Rs 11,000: PAID."; with **Demo → Payment gateway offline**, CANCEL Ayesha → ✔ "Refund Rs 3,000: PENDING."
  - **10b** — after a freeze FREEZE is no longer offered (✔ actions shown: [SUSPEND, CANCEL]); a 5-month freeze → ✔ "This change is not allowed: a freeze must be 1 to 3 months and only for an active membership that is not already frozen. Nothing was changed."
  - **3a** (should, partly) add and remove plans; removing a plan used by a membership → "This plan is used by memberships, so it cannot be removed."
- **Other messages:** "Membership N not found.", "Choose one of the actions shown for this membership.", "Select the membership and the action first.", "Give a reason for this action." (SUSPEND, CANCEL), "Choose the new plan first." (CHANGE_PLAN), "Give the plan a name, at least 1 month and a price of 0 or more."
- **Not implemented / limitations:** 3a "edit plan" (only add/remove). A PENDING refund is never retried. The reason for suspend/cancel is not stored (no field in the diagram). CHANGE_PLAN recalculates the end date but charges or credits nothing. The member's failed PENDING attempts from UC-01 8a are listed first in **Membership**, so the admin must pick the ACTIVE entry (seen in the UI run).

## UC-10 Manage Schedules — **Status: Done**

- **Actor:** Admin; supporting: Notification Service. **Screen:** `ui/admin/ScheduleScreen.java` (sidebar **Schedules**).
- **On screen:** week grid Mon…Sun ("Week of yyyy-MM-dd", **< Previous week**, **Next week >**); each cell "18:00-19:00 CLASS / Studio A, Sana Malik"; **Cancel selected entry**; **Add entry** enables the form: **Type** (CLASS, SESSION, SHIFT), **Trainer** ("(no trainer)" or name with status), **Area** (with max capacity), **Date**, **Start (HH:mm)**, **End (HH:mm)**, **Capacity**, **Repeat** (NONE, WEEKLY_4) → **Check entry** → "No clashes. 4 entries on …. Confirm to add." → **Confirm change** → "Added to the timetable."
- **Controller** `bl/controller/ScheduleController.java`: `selectSchedules()` → `selectAddEntry()` → `submitEntry(entryType, trainerId, areaId, date, startTime, endTime, capacity, repeat)` → `confirmChange()`; additions `cancelEntry(entryId)`, `viewWeek(date)`.
- **Domain / registry calls:** `Timetable.getWeek`, `UserRegistry.findTrainer`, `Timetable.findArea`, `Timetable.createEntry` (creates `ScheduleEntry`), `Timetable.findClashes` (→ `ScheduleEntry.clashesWith`, BR-16), `Timetable.addEntry`, `notify` to the trainer; cancel: `Timetable.findEntry`, `ScheduleEntry.cancel`.
- **Saved:** `timetable.save()` (`gym_areas`, `schedule_entries`).
- **Extensions implemented:**
  - **5a** WEEKLY_4 → 4 entries, each clash-checked (✔).
  - **6a** — trigger: the same slot again → ✔ "Clash with: class on 2026-11-26 18:00-19:00 in Studio A with Sana Malik; … Change the time, trainer or area and submit again."
  - **6b** (should) — trigger: Omar → ✔ "Omar Farooq is not available (on leave or inactive). Available trainers: Ali Raza, Sana Malik."
  - **3a** (should) **Cancel selected entry** marks it CANCELLED (struck through in the grid) and notifies the trainer.
- **Other messages:** "Choose an area, a date, and a start time before the end time.", "Capacity must be 1 to N for <area>.", "Submit an entry without clashes first.", "Choose a scheduled entry to cancel.", "Select an entry in the timetable first.", "Enter the start time as HH:mm, for example 18:30."
- **Not implemented:** editing an existing entry (only add and cancel); `Timetable.removeEntry` exists but no screen uses it.

## UC-11 Generate Reports — **Status: Done**

- **Actor:** Admin. **Screen:** `ui/admin/ReportsScreen.java` (sidebar **Reports**).
- **On screen:** **Report type** (MEMBERSHIP, INCOME, ATTENDANCE, TRAINER_WORKLOAD, MEMBER_ACTIVITY) + **Choose** → **From**, **To**, **Plan** (All plans / a plan), **Trainer** (All trainers / a trainer), **Member group** (ALL, ACTIVE, INACTIVE) → **Generate report** → totals line, table, one bar chart → **Export as** (CSV, TXT) + **Export** → "Saved to <full path>".
- **Controller** `bl/controller/ReportController.java`: `selectReports()` → `selectReportType(reportType)` → `generateReport(startDate, endDate, planId, trainerId, memberGroup)` → `exportReport(format)`.
- **Domain calls:** `Report.create` (static factory picks the subclass), `Report.setFilters/validateFilters/generate` → polymorphic `collectData` (`MembershipReport`, `IncomeReport`, `AttendanceReport`, `TrainerWorkloadReport`, `MemberActivityReport` in `bl/domain/report/`), `Admin.addReport`, `Report.export`.
- **Report contents:** Membership — count per plan and status, new in range; Income — approved payments per method, refunds paid, net; Attendance — visits per day and average visit length; Trainer workload — members/max, plans created, feedback sent, visits per trainer; Member activity — workouts, meals logged, visits per member.
- **Saved:** `users.save()` (`reports`: type, filters and time only — the rows are not stored); the export file in `exports/<type>_<id>.csv|txt`.
- **Extensions implemented:**
  - **6a** — trigger: To before From → ✔ "The end date is before the start date. Correct the dates."
  - **6b** (should) no data → "No data matches these filters."
  - **8a** (should, partly) export failure → "The file could not be saved: … Try again." (no retry button).
- **Example (UI run, after UC-01/UC-09 actions):** INCOME, last 30 days → ✔ "Income: 19,000 | Refunds: 11,000 | Net: 8,000"; CSV (7 lines): `Method,Payments,Amount (Rs)` / `CARD,1,"11,000"` / `CASH,2,"8,000"` / `Refunds paid,1,"-11,000"` / `Income,19000.0` / `Refunds,11000.0` / `Net,8000.0`.
- **Not implemented / limitations:** 6c (large reports). The totals rows in the export are raw numbers ("19000.0"), unlike the formatted rows. The Attendance report ignores the plan/trainer/member-group filters. The report history keeps only the filters, not the results.

## UC-12 Record Attendance — **Status: Done**

- **Actor:** Admin (front desk). **Screen:** `ui/admin/FrontDeskScreen.java` (sidebar **Front Desk**, the admin's start screen).
- **On screen:** **Person ID** + **Scan** (or Enter) → "Ahmed Khan [photo] / MEMBER, membership ACTIVE" → **Confirm identity** → **Check in** → "Checked in at …". A second scan of someone inside shows "Checked in since …" and **Check out** → "Checked out at …. Visit: N minutes." **Find by name or phone** + **Find** lists "ID n Name (ROLE, phone)"; clicking fills the ID.
- **Controller** `bl/controller/AttendanceController.java`: `scanId(personId)` → `confirmIdentity(personId)` → `confirmCheckIn(personId)`; later `scanId` → `confirmCheckOut(personId)`; addition `searchPeople(keyword)`.
- **Domain / registry calls:** `UserRegistry.findUser`, `AttendanceRegistry.findOpenRecord`, `User.getRole`, **`User.canCheckIn()` (polymorphic: Member → active membership, Trainer → status ACTIVE, Admin → always)**, `AttendanceRegistry.createCheckIn` (creates `AttendanceRecord`), `AttendanceRecord.checkOut/calculateDuration`.
- **Saved:** `attendance.save()` (`attendance_records`) after check-in and after check-out.
- **Extensions implemented:**
  - **2a** — trigger: ID 999 → ✔ "ID 999 not found. Search by name or phone instead."
  - **2b** — trigger: ID 6 (Ayesha) → ✔ "Check-in refused for Ayesha Siddiqui: membership FROZEN. Send the member to Memberships to renew."; ID 4 (Omar) → refused with "trainer ON_LEAVE" (flow test).
  - **2c** — trigger: scan 5 again after check-in → ✔ **Check out** offered with the check-in time.
- **Other messages:** "Scan the ID first.", "<name> is already checked in. Check out instead.", "<name> is not checked in."
- **Not implemented / limitations:** 2b "approve an exception and record the reason". There is no photo (the screen shows "[photo]"). 10a (check-out before check-in) is checked in `AttendanceRecord.checkOut` but cannot happen from the screen, which always uses the current time.

---

## Shared features

- **Login / logout** — `ui/LoginPanel.java`, `bl/controller/SessionController.java` (`login`, `logout`); wrong password or unknown email → "Wrong email or password. Check both and try again." Enter in either field logs in. **Remember me** is shown but does nothing (no logic, nothing stored).
- **Inbox** — **Account → Inbox** (`ui/common/InboxScreen.java`): columns Received / Message, newest first, unread in bold; selecting a row shows the full message below and marks it read (`SessionController.markRead`). The delivery status is not shown to users.
- **Demo menu** — **Demo → Payment gateway offline** and **Notification service offline**; while one is on, the header shows "Demo: … offline". Both start online at every launch.

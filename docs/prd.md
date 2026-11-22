# GymSync — Product Requirements (PRD)

**Team:** Huzaifa Raheem (i250574), Kashif Khan (i250812), Section F
**Sources:** Proposal, D3 (use cases), D4 (domain model + SSDs), D5 (class diagram, revised use cases, sequence diagrams)
**Rule of this document:** it restates what the deliverables already promise. Nothing new is invented here except small business-rule numbers that the deliverables left open (marked *[set here]*).

---

## 1. Product in one paragraph

GymSync is a **desktop app** (Java) for a gym. Members register, buy a membership, set fitness goals, log workouts and meals, and see their progress. Trainers build workout and nutrition plans for their assigned members and send them feedback. The Admin assigns trainers, manages memberships and refunds, runs the weekly timetable, generates reports and records attendance at the front desk. Payments and notifications go through two external systems (Payment Gateway, Notification Service), which we **simulate** behind interfaces.

## 2. Users and roles

| Role | Logs in? | What they can do |
|---|---|---|
| Member | yes | UC-01, UC-02, UC-03, UC-04, UC-05, see own inbox |
| Trainer | yes | UC-05 (assigned members only), UC-06, UC-07, see own inbox |
| Admin (front desk) | yes | UC-08, UC-09, UC-10, UC-11, UC-12 |
| Payment Gateway | external (simulated) | approves/declines payments and refunds |
| Notification Service | external (simulated) | delivers messages (shown in the in-app inbox) |

Every use case except UC-01 has the precondition "logged in", so the app has a **login screen** with role-based home screens.

## 3. What "done" means (grading criteria)

1. **All 12 use cases** run end-to-end in the app and can be demonstrated (main success scenario + the extensions drawn in the D5 sequence diagrams).
2. **Domain model (D4)**: every conceptual class, attribute, association and multiplicity exists in code.
3. **SSDs (D4)**: every system event is a public method of the matching controller, same name and parameters.
4. **Design (D5)**: the 55 classes of the class diagram exist with the same names, attributes, operations and relationships; each controller method follows its sequence diagram.
5. **GRASP** patterns are visible: Controller, Creator, Information Expert, Pure Fabrication, Indirection, Protected Variations, Polymorphism, Low Coupling, High Cohesion.
6. **OOP**: encapsulation (private data, controlled access), abstraction (abstract `User`, abstract `Report`, two interfaces), inheritance (`User`→3 subclasses, `Report`→5 subclasses), polymorphism (overridden methods called through the parent type with **no `if`/`instanceof` on type**).

## 4. Use cases — what must work

**Must** = main success scenario + extensions drawn in the D5 sequence diagrams. **Should** = extensions not drawn (do them if time allows). The system events are copied from the D4 SSDs / D5 controllers.

### UC-01 Register and Purchase Membership — Member
- Events: `selectRegister()`, `submitRegistration(name, email, phone, dateOfBirth, password)`, `selectPlan(planId)`, `confirmPayment(planId, paymentMethod)`, `viewDashboard()`
- Flow: fill form → account created (hashed password), member logged in → pick plan → see total and payment methods → pay → membership activated with start/end date → confirmation notification → dashboard shows receipt + status.
- Must: **4a** email/phone already used → error, offer login. **8a** payment declined / gateway down → payment FAILED, membership stays inactive, can retry.
- Should: 4b field/password validation messages; 9a notification failure → retried later, receipt still shown.
- Also: a logged-in member with no active membership can buy one from the dashboard (same `selectPlan` → `confirmPayment` steps; D3 says "an existing member who renews follows steps 5 to 10").

### UC-02 Set Fitness Goal — Member
- Events: `selectSetFitnessGoal()`, `selectGoalType(goalType)`, `submitGoal(targetValue, targetDate)`, `confirmGoal()`
- Flow: choose type → system fills current value → enter target + date → system validates and checks realism → confirm → old active goal of same type becomes REPLACED, new goal ACTIVE, visible to the assigned trainer.
- Must: **6a** invalid values / past date → error. **6b** unrealistic → warning + suggested safer target; if kept, goal is flagged for the trainer. **8a** no trainer yet → goal still saved.

### UC-03 Log Workout — Member
- Events: `selectLogWorkout()`, `chooseWorkoutType(workoutType)`, `enterExercise(exerciseId, sets, reps, weight)`, `submitWorkout(notes)`
- Flow: choose "From my plan" or "Custom" → workout started → add exercises (each shows running total volume + calories) → notes → submit → saved COMPLETE → weekly summary shown.
- Must: **3a** no plan assigned → only "Custom workout" offered.
- Should: 5a type a new exercise (added to library); 6a reject negative/non-numeric values; 8a save failure keeps draft.

### UC-04 Log Meals — Member
- Events: `selectLogMeal()`, `selectMealType(mealType)`, `searchFood(keyword)`, `selectFood(foodId)`, `addFood(foodId, portionSize)`, `confirmMeal()`
- Flow: choose meal type → search box + recent foods → search → select → see serving and nutrients → enter portion → meal totals (kcal, protein, carbs, fat) → repeat → confirm → day total vs daily calorie target.
- Must: **12a** day total above target → notice shown, meal still saved.
- Should: 6a food not found → add a new food with approximate values; 9a portion ≤ 0 → error.

### UC-05 View Member Progress — Member (also Trainer)
- Events: `selectMyProgress()`, `selectDateRange(startDate, endDate)`, `viewGoalProgress()`, `selectChart(chartId)`
- Flow: last 30 days preselected → totals + charts: workouts/week, training volume, avg daily calories, weight trend, visits → goal progress: % complete, remaining, expected finish date → click a chart → detailed records.
- Must: **6a** no active goal → totals only + link to Set Fitness Goal.
- Should: **1a** trainer view (trainer picks one of their assigned members; others denied) — *strongly recommended, trainers need it*; 4a no records → message with links.

### UC-06 Assign Workout and Nutrition Plan — Trainer
- Events: `selectAssignPlan(memberId)`, `choosePlanType(planType, planSource)`, `addExercise(dayNumber, exerciseId, sets, reps, restSeconds)`, `setFoodTargets(calories, protein, carbs, fat)`, `confirmAssignment(startDate, endDate)`
- Flow: pick member → system checks assignment, shows goal / recent progress / current plan → choose type (WORKOUT, NUTRITION, BOTH) and source (NEW, TEMPLATE, COPY_PREVIOUS) → add exercises per day → set food targets → plan validated → set dates and confirm → plan scheduled; becomes ACTIVE on start date and previous plan is ARCHIVED → member notified.
- Must: **2a** member not assigned to this trainer → access denied. **8a** incomplete plan / unsafe targets → rejected with the problem marked.
- Should: 10a ask "replace now or start after current plan"; 11a notification retry.

### UC-07 Send Feedback — Trainer
- Events: `selectSendFeedback()`, `selectMember(memberId)`, `chooseFeedbackTopic(topic, feedbackType)`, `submitFeedback(message)`
- Flow: list of assigned members → pick one → recent activity + goal progress → topic (WORKOUT, MEALS, OVERALL) and type (PRAISE, CORRECTION, SUGGESTION) → message box with ready-made messages → submit → validated, saved in member history, member notified → "Sent" + time.
- Must: **2a** no assigned members → message, use case ends. **8a** empty or > 1000 chars → error.

### UC-08 Assign Trainer to Member — Admin
- Events: `searchMember(keyword)`, `viewTrainers(memberId)`, `selectTrainer(trainerId)`, `confirmAssignment(memberId, trainerId, startDate, endDate)`
- Flow: search member (name, ID or phone) → profile, goal, current trainer → active trainers with specialty, member count, present today → select → capacity + presence check → confirm (end date optional = temporary) → old assignment closed, new saved → member and trainer notified.
- Must: **1a** member not found → error. **6a** trainer full or not present → warning, other trainers shown, Admin may pick a substitute (reason recorded).
- Should: 4a no trainer available → "Pending assignment".

### UC-09 Manage Memberships — Admin
- Events: `selectMemberships()`, `searchMember(keyword)`, `selectMembership(membershipId)`, `selectAction(actionType)`, `confirmAction(membershipId, actionType, reason, startDate, endDate)`
- Flow: list of members with status → search → pick membership → plan, dates, payment history, status, available actions → pick action (CHANGE_PLAN, RENEW, FREEZE, SUSPEND, CANCEL) → form with rules → enter reason/dates → applied → member notified.
- Must: **10a** CANCEL → refund calculated, membership cancelled; if refund > 0 a Refund is created and sent to the gateway → PAID, or PENDING if rejected/no response. **10b** freeze not allowed / already frozen → error, nothing changes.
- Should: 3a manage membership plans (add/remove plan); 11a notification retry.

### UC-10 Manage Schedules — Admin
- Events: `selectSchedules()`, `selectAddEntry()`, `submitEntry(entryType, trainerId, areaId, date, startTime, endTime, capacity, repeat)`, `confirmChange()`
- Flow: weekly timetable (classes, session slots, trainer shifts) → Add → form → submit → entry created and clash-checked → summary → confirm → added → trainer notified.
- Must: **5a** repeat → one entry per date in the range, each clash-checked. **6a** clash (same trainer or same area, overlapping time) → details shown, Admin edits and resubmits.
- Should: 3a cancel an entry (trainer notified); 6b trainer on leave → not allowed.

### UC-11 Generate Reports — Admin
- Events: `selectReports()`, `selectReportType(reportType)`, `generateReport(startDate, endDate, planId, trainerId, memberGroup)`, `exportReport(format)`
- Types: MEMBERSHIP, INCOME, ATTENDANCE, TRAINER_WORKLOAD, MEMBER_ACTIVITY (one subclass each, chosen by `Report.create()`).
- Flow: pick type → filters (dates, plan, trainer, member group) → report with totals, a chart and a table → export (CSV or TXT) → file saved and offered.
- Must: **6a** end date before start date → error.
- Should: 6b no data → empty report with a notice; 8a export failure → retry.

### UC-12 Record Attendance — Admin (front desk)
- Events: `scanId(personId)`, `confirmIdentity(personId)`, `confirmCheckIn(personId)`, `confirmCheckOut(personId)`
- Flow: type/scan ID → person found, no open check-in → name, type (Member/Trainer), status, may-check-in result → confirm identity → check in (time saved) → later scan again → open record found → check out → visit duration shown.
- Must: **2a** ID not found → error. **2b** member's membership expired/frozen/suspended → refused, status shown. **2c** open check-in exists → scan becomes a check-out.
- Should: 10a check-out earlier than check-in → rejected.

## 5. Business rules

| # | Rule | Source |
|---|---|---|
| BR-1 | Passwords stored only as salted SHA-256 hash. No card details stored. | D3 UC-01 |
| BR-2 | Password: at least 8 characters with a letter and a digit. Email and phone unique across all users. | D3 4b *[length set here]* |
| BR-3 | Membership plans (seed): Monthly 1 month Rs 4,000; Quarterly 3 months Rs 11,000; Yearly 12 months Rs 40,000. End date = start + duration months. | D3 5a *[prices set here]* |
| BR-4 | Membership status values: PENDING (not paid), ACTIVE, FROZEN, SUSPENDED, CANCELLED, EXPIRED (ACTIVE but end date passed). | D5 |
| BR-5 | Actions available: ACTIVE → change plan, renew, freeze, suspend, cancel. FROZEN → suspend, cancel. SUSPENDED/EXPIRED → renew, cancel. CANCELLED → none. | *[set here]* |
| BR-6 | Freeze: 1 to 3 months, only from ACTIVE. End date moves forward by the freeze length; status returns to ACTIVE after `frozenUntil`. | D3 UC-09 |
| BR-7 | Renew: end date extended by the plan length from max(today, end date); a cash payment of the plan price is recorded. | *[set here]* |
| BR-8 | Refund on cancel: within 7 days of start → 100% of the last approved payment; later → unused days ÷ total days × amount × 0.90 (10% fee); never negative; 0 if no approved payment. | D3 "refund period and deductions" *[numbers set here]* |
| BR-9 | Goal types: WEIGHT_LOSS, MUSCLE_GAIN, STRENGTH, ENDURANCE, WORKOUTS_PER_WEEK. Current value: weight goals → latest body weight; STRENGTH → heaviest weight lifted in last 30 days; ENDURANCE → completed workouts in last 30 days; WORKOUTS_PER_WEEK → completed workouts in last 7 days. | D3/D5 *[mapping set here]* |
| BR-10 | Goal valid: target date in the future, target > 0, and target in the right direction (below start for WEIGHT_LOSS, above start otherwise). Realistic: weight loss ≤ 1 kg/week, muscle gain ≤ 0.5 kg/week, workouts per week ≤ 7. Suggested safer target uses those limits. | *[set here]* |
| BR-11 | Workout: volume = sets × reps × weight; calories ≈ 0.1 × total volume + 4 × total sets. Values must be > 0 (weight ≥ 0 for body-weight). | *[formula set here]* |
| BR-12 | Food values are per serving; portion = number of servings (e.g. 1.5). Daily calorie target = active plan's `dailyCalorieTarget`, else 2,000 kcal. | D3 UC-04 |
| BR-13 | Plan valid: WORKOUT/BOTH need ≥ 1 exercise; NUTRITION/BOTH need calories ≥ 1,200 and protein/carbs/fat ≥ 0. Start date ≤ end date. | D5 8a *[limits set here]* |
| BR-14 | Feedback message 1–1000 characters. | D3 UC-07 |
| BR-15 | Trainer capacity `maxMembers` (default 25); member count = active assignments. Trainer status: ACTIVE, ON_LEAVE, INACTIVE. | D3 UC-08 |
| BR-16 | Schedule clash: same date, overlapping times, and same trainer **or** same area (cancelled entries ignored). Capacity ≤ area capacity. Repeat values: NONE, WEEKLY_4 (same slot for 4 weeks). | D5 UC-10 |
| BR-17 | Check-in allowed: Member → has an ACTIVE membership; Trainer → status ACTIVE; Admin → always. One open check-in per person. | D5 UC-12 |
| BR-18 | Money is shown in PKR ("Rs 4,000"). Dates `yyyy-MM-dd`. | D3 |
| BR-19 | Plan sources: NEW = empty plan; TEMPLATE = copy of this trainer's most recent plan of the same type (`Trainer.getTemplate`); COPY_PREVIOUS = copy of the member's current plan. | D5 UC-06 *[meaning set here]* |
| BR-20 | Plan status: DRAFT → SCHEDULED (on confirm) → ACTIVE → ARCHIVED. `Member.getCurrentPlan()` returns the ACTIVE plan; if a SCHEDULED plan's start date has arrived, it activates that plan and archives the old one first (checked when asked, no background jobs). | D5 UC-06 step 10 |

## 6. Non-functional requirements (adapted to a desktop app)

- Runs on Windows/macOS/Linux with Java 17+, no database server to install (one SQLite file).
- Search, save and screen changes feel instant (< 2 s) on demo data; progress charts for 90 days open in < 3 s.
- Data survives restarts. Deleting `data/gymsync.db` resets to demo data.
- Privacy by role: a trainer only sees assigned members; only the Admin uses admin screens.
- D3 items about HTTPS, mobile layouts, OTP codes, barcode scanners, wearables and PDF export do not apply to a desktop course project and are **out of scope** (the ID field accepts typed input, which is also what a USB barcode scanner sends).

## 7. Out of scope

Real payment provider, real email/SMS, OTP verification, kg/lb unit switching, photo upload (placeholder avatar), PDF export, multi-branch gyms, web/mobile versions.

## 8. Demo data (seeded on first run)

| Account | Login | Password |
|---|---|---|
| Admin | admin@gymsync.pk | admin123 |
| Trainer (strength, has members) | ali.trainer@gymsync.pk | trainer123 |
| Trainer (cardio) | sana.trainer@gymsync.pk | trainer123 |
| Trainer (ON_LEAVE, for UC-10 6b) | omar.trainer@gymsync.pk | trainer123 |
| Member with 6 weeks of history + active plan | ahmed@gymsync.pk | member123 |
| Member with FROZEN membership (UC-12 2b) | ayesha@gymsync.pk | member123 |
| Member with EXPIRED membership | bilal@gymsync.pk | member123 |

Plus: 3 membership plans, 3 gym areas (Main Floor, Cardio Zone, Studio A), ~20 exercises, ~30 foods including local ones (roti, paratha, daal, chicken karahi, biryani, chana, lassi, chai), this week's timetable, some attendance and payments so every report shows data.

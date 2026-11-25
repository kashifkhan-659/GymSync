# 07 - Testing

## Automated tests (`mvn clean test`)

Run on 2026-11-25 on a fresh copy of the repository (so `clean` could not be blocked by a running app), Apache Maven 3.9.16, OpenJDK 25.0.5, Windows 11. Summary lines copied from the Maven output:

```
[INFO] Tests run: 104, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time:  14.559 s
[INFO] Finished at: 2026-11-25T16:52:55+05:00
```

Per test class (time as reported by Surefire): PersistenceTest 3 tests 1.362 s; AttendanceFlowTest 4 / 0.396 s; FeedbackFlowTest 5 / 0.595 s; GoalFlowTest 4 / 0.416 s; MealFlowTest 3 / 0.401 s; MembershipFlowTest 4 / 0.438 s; PlanFlowTest 4 / 0.289 s; ProgressFlowTest 2 / 0.159 s; RegistrationFlowTest 5 / 0.475 s; ReportFlowTest 4 / 0.377 s; ScheduleFlowTest 4 / 0.302 s; SessionControllerTest 5 / 0.302 s; TrainerAssignmentFlowTest 3 / 0.249 s; WorkoutFlowTest 2 / 0.151 s; AttendanceRecordTest 2 / 0.004 s; FitnessGoalTest 7 / 0.008 s; MembershipTest 12 / 0.017 s; NutritionTest 3 / 0.007 s; ProgressSummaryTest 1 / 0.007 s; ReportTest 2 / 0.004 s; ScheduleEntryTest 3 / 0.005 s; TrainingPlanTest 5 / 0.008 s; UserTest 3 / 0.011 s; WorkoutLogTest 3 / 0.009 s; RegistryTest 6 / 0.406 s; AdapterTest 5 / 0.097 s.

Kinds of tests:
- **Domain unit tests** (`src/test/java/com/gymsync/bl/domain/`): the Information Expert methods and the business rules of `docs/prd.md` §5 that live in the domain (refunds BR-8, freeze BR-6, renew BR-7, status BR-4/BR-5, goal validation and realism BR-10, volume and calories BR-11, nutrition BR-12, plan validation BR-13, clash detection BR-16, check-in rights BR-17, plan activation BR-20, password hashing BR-1), plus polymorphic `getRole`/`canCheckIn`. Display formatting (BR-18) has no test.
- **Flow tests, one per use case** (`src/test/java/com/gymsync/bl/controller/*FlowTest`): call the controller events in SSD order for the main scenario and the drawn extensions, on a temporary SQLite file, and reload from the file to check what was saved.
- **Persistence / registry / adapter tests**: seeder content, save → reload round trip of every registry, registry operations, simulated gateway and notifications (offline/online, retry, read flag), old-database migration.

| Test class | File | Tests | What it covers (class comment) | Test methods |
|---|---|---|---|---|
| PersistenceTest | `src/test/java/com/gymsync/app/PersistenceTest.java` | 3 | Seeder (prd.md §8) and save -> reload round trip for all six registries on a temp DB file. | `seederCreatesTheSevenDemoAccountsAndData`, `everythingSurvivesSaveAndReload`, `trainersHaveTheirSeededMembers` |
| AttendanceFlowTest | `src/test/java/com/gymsync/bl/controller/AttendanceFlowTest.java` | 4 | UC-12 main scenario, 2a, 2b and 2c, in SSD order. | `checkInThenSecondScanChecksOut2c`, `trainerAndAdminMayCheckIn`, `unknownIdIsRejected2a`, `frozenMemberAndTrainerOnLeaveAreRefused2b` |
| FeedbackFlowTest | `src/test/java/com/gymsync/bl/controller/FeedbackFlowTest.java` | 5 | UC-07 main scenario, 2a and 8a, in SSD order; plus UC-05 1a (trainer view of progress). | `sendFeedbackToAnAssignedMember`, `feedbackIsSavedEvenWhenTheNotificationFails9a`, `failedMessagesAreSentAtTheNextStartUp`, `trainerWithoutMembersEndsTheUseCase2a`, `trainerSeesOnlyAssignedMembersProgress1a` |
| GoalFlowTest | `src/test/java/com/gymsync/bl/controller/GoalFlowTest.java` | 4 | UC-02 main scenario, 6a, 6b and 8a, in SSD order. | `newGoalReplacesTheOldOneOfTheSameType`, `wrongValuesAreRejected6a`, `unrealisticGoalSuggestsSaferTargetAndIsFlaggedIfKept6b`, `goalIsSavedEvenWithoutATrainer8a` |
| MealFlowTest | `src/test/java/com/gymsync/bl/controller/MealFlowTest.java` | 3 | UC-04 main scenario, 6a, 9a and 12a, in SSD order. | `logMealUnderThenOverTheDailyTarget12a`, `zeroPortionIsRejected9a`, `unknownFoodCanBeAdded6a` |
| MembershipFlowTest | `src/test/java/com/gymsync/bl/controller/MembershipFlowTest.java` | 4 | UC-09 main scenario (each action), 10a, 10b and 3a, in SSD order. | `freezeThenFreezeAgainIsRefused10b`, `cancelPaysTheRefundOrLeavesItPending10a`, `renewChangePlanAndSuspend`, `managePlans3a` |
| PlanFlowTest | `src/test/java/com/gymsync/bl/controller/PlanFlowTest.java` | 4 | UC-06 main scenario (all three sources), 2a and 8a, in SSD order. | `assignPlanFromTemplateReplacesTheCurrentPlan`, `copyPreviousAndNewSources`, `memberOfAnotherTrainerIsDenied2a`, `incompleteOrUnsafePlanIsRejected8a` |
| ProgressFlowTest | `src/test/java/com/gymsync/bl/controller/ProgressFlowTest.java` | 2 | UC-05 main scenario and 6a, in SSD order; plus recordWeight. | `totalsChartsAndGoalProgress`, `noActiveGoalShowsTotalsOnly6a` |
| RegistrationFlowTest | `src/test/java/com/gymsync/bl/controller/RegistrationFlowTest.java` | 5 | UC-01 main scenario, 4a, 4b and 8a, in SSD order. | `registerPayAndSeeDashboard`, `usedEmailOrPhoneIsRejected4a`, `weakPasswordOrBadEmailIsRejected4b`, `declinedPaymentLeavesMembershipInactive8a`, `loggedInMemberWithoutMembershipCanBuyOne` |
| ReportFlowTest | `src/test/java/com/gymsync/bl/controller/ReportFlowTest.java` | 4 | UC-11 main scenario for all five report types, 6a, filters and export, in SSD order. | `everyReportTypeHasRowsAChartAndExports`, `incomeTotalsAndTxtExport`, `filtersNarrowTheMembers`, `endBeforeStartIsRejected6a` |
| ScheduleFlowTest | `src/test/java/com/gymsync/bl/controller/ScheduleFlowTest.java` | 4 | UC-10 main scenario, 5a, 6a, 6b and 3a, in SSD order. | `weeklyClassForFourWeeks5a`, `clashIsShownAndNothingIsAdded6a`, `trainerOnLeaveOrTooManyPeopleIsRefused6b`, `cancelAnEntry3a` |
| SessionControllerTest | `src/test/java/com/gymsync/bl/controller/SessionControllerTest.java` | 5 | Login, logout, inbox (architecture §11.2). | `loginWithRightPasswordReturnsTheUser`, `wrongPasswordOrUnknownEmailIsRefused`, `inboxShowsOnlyTheLoggedInUsersMessages`, `openingAMessageMarksItReadAndOnlyForItsReceiver`, `existingDatabaseWithoutTheReadColumnStillOpens` |
| TrainerAssignmentFlowTest | `src/test/java/com/gymsync/bl/controller/TrainerAssignmentFlowTest.java` | 3 | UC-08 main scenario, 1a and 6a, in SSD order. | `absentTrainerNeedsAReasonAsSubstitute6a`, `presentTrainerWithRoomIsAssignedDirectly`, `unknownMemberIsRejected1a` |
| WorkoutFlowTest | `src/test/java/com/gymsync/bl/controller/WorkoutFlowTest.java` | 2 | UC-03 main scenario, 3a, 5a and 6a, in SSD order. | `logWorkoutFromPlan`, `noPlanMeansCustomWorkoutFromTheLibrary3aAnd5a` |
| AttendanceRecordTest | `src/test/java/com/gymsync/bl/domain/AttendanceRecordTest.java` | 2 | UC-12 visit length and 10a. | `durationIsMinutesBetweenCheckInAndOut`, `checkOutBeforeCheckInIsRejected` |
| FitnessGoalTest | `src/test/java/com/gymsync/bl/domain/FitnessGoalTest.java` | 7 | BR-10 and goal progress. | `validateChecksDateValueAndDirection`, `isRealisticUsesWeeklyLimits`, `activatingUnrealisticGoalFlagsItForTrainer`, `suggestedTargetUsesTheWeeklyLimits`, `percentCompleteIsClampedBetweenZeroAndHundred`, `remainingNeverNegative`, `estimateFinishDateProjectsRateSinceCreation` |
| MembershipTest | `src/test/java/com/gymsync/bl/domain/MembershipTest.java` | 12 | BR-3 to BR-8. | `endDateIsStartPlusDurationMonths`, `newMembershipIsPendingUntilActivated`, `activeMembershipPastEndDateIsExpired`, `freezeMovesEndDateAndCannotBeRepeated`, `freezeMustBeOneToThreeMonths`, `frozenMembershipIsActiveAgainAfterFrozenUntil`, `renewExtendsFromEndDateAndRecordsCashPayment`, `renewExpiredMembershipExtendsFromToday`, `refundWithinSevenDaysIsFullLastPayment`, `refundLaterIsUnusedShareMinusTenPercent`, `refundIsZeroWithoutApprovedPaymentOrAfterEnd`, `cancelledMembershipHasNoActions` |
| NutritionTest | `src/test/java/com/gymsync/bl/domain/NutritionTest.java` | 3 | BR-12: Food.getNutritionFor, NutritionInfo.add, MealLog.calculateTotals. | `nutritionScalesWithServings`, `addSumsEachValue`, `mealTotalsSumItems` |
| ProgressSummaryTest | `src/test/java/com/gymsync/bl/domain/ProgressSummaryTest.java` | 1 | ProgressSummary.calculate, getChartData, getDetailedRecords. | `totalsAndChartsOverTwoWeeks` |
| ReportTest | `src/test/java/com/gymsync/bl/domain/report/ReportTest.java` | 2 | Report.create picks the subclass by type; UC-11 6a. | `createPicksSubclassByType`, `endDateBeforeStartDateIsInvalid` |
| ScheduleEntryTest | `src/test/java/com/gymsync/bl/domain/ScheduleEntryTest.java` | 3 | BR-16. | `sameAreaOverlappingClashes`, `sameTrainerOverlappingClashesInAnotherArea`, `noClashWhenTouchingDifferentDayDifferentPeopleOrCancelled` |
| TrainingPlanTest | `src/test/java/com/gymsync/bl/domain/TrainingPlanTest.java` | 5 | BR-13 and BR-20. | `workoutPlanNeedsAnExercise`, `nutritionPlanNeedsSafeTargets`, `bothNeedsExerciseAndTargets`, `scheduleRejectsStartAfterEnd`, `scheduledPlanBecomesCurrentOnStartDateAndArchivesOld` |
| UserTest | `src/test/java/com/gymsync/bl/domain/UserTest.java` | 3 | BR-1, BR-15, BR-17 and polymorphism through the User type. | `passwordIsSaltedHashAndChecks`, `roleAndCheckInArePolymorphic`, `trainerCapacityCountsActiveAssignments` |
| WorkoutLogTest | `src/test/java/com/gymsync/bl/domain/WorkoutLogTest.java` | 3 | BR-11. | `entryVolumeIsSetsTimesRepsTimesWeight`, `totalsAndCalories`, `rejectsBadValuesAndEmptyWorkout` |
| RegistryTest | `src/test/java/com/gymsync/bl/registry/RegistryTest.java` | 6 | Registry operations from Appendix A, on the seeded demo data. | `userSearchByIdEmailPhoneOrName`, `emailOrPhoneUniqueness`, `membershipsAndPayments`, `catalogs`, `timetableWeekAndClashes`, `attendanceVisitsAndOpenCheckIn` |
| AdapterTest | `src/test/java/com/gymsync/bl/service/AdapterTest.java` | 5 | Simulated external systems (architecture §7). | `notifyStoresSentOrFailedAndRetriesAtStartUp`, `demoFlagsStartOnline`, `offlineNotifyFailsThenGoingOnlineSendsIt`, `openedMessageStaysRead`, `paymentApprovedOnlineDeclinedOffline` |

### What the automated tests do NOT cover

- **The Swing screens.** There are no automated UI tests in `mvn test`. The screens were exercised by scripted runs outside the repository (manual table below and the phase walk-throughs).
- **Error paths of the database layer** (rollback after an SQL error, disk full, locked file).
- **UI helpers** `ui/Form` (parsing), `ui/Format`, `ui/BarChartPanel`, `ui/Theme`.
- **Report contents in detail.** Income totals and member-activity filters are checked; for Membership, Attendance and Trainer-workload reports the tests only check that rows and a chart exist and that the CSV export has more than one line.
- **Running on Java 17.** Tests ran on JDK 25 with `--release 17`; the jar was not run on a real Java 17 installation.
- **Non-functional requirements** of `docs/prd.md` §6 (response times) were not measured.
- **"Remember me"**, which has no behaviour.

## Manual test table (scripted UI run)

How it was run: a script (kept outside the repository) started the real application window with the real theme on a **fresh demo database**, clicked the same buttons a user would click, and recorded every label and dialog. Date of the run: 2026-11-25. "Actual" quotes what the screen showed. The steps run in this order, so later steps depend on earlier ones (Zara is the member registered in UC-01).

| # | UC | Scenario and steps | Expected | Actual | Result |
|---|---|---|---|---|---|
| 1 | 01 (4a) | Login screen → **Register as new member**; Zara Noor, email `ahmed@gymsync.pk`, phone 03117777777, 2001-05-05, zara1234 → **Create account** | refused, email already used | "This email or phone number is already registered. Log in instead, or use password recovery." | Pass |
| 2 | 01 | Change email to `zara@gymsync.pk` → **Create account** → **Plan** = Quarterly | plan step with total | "Quarterly: 3 month(s). Total Rs 11,000." | Pass |
| 3 | 01 (8a) | **Demo → Payment gateway offline** → **Confirm payment** | payment fails, membership inactive | "Payment failed: Payment gateway did not respond. Your membership is not active yet. Try again." | Pass |
| 4 | 01 | Gateway back online → **Confirm payment** | approved, dashboard ACTIVE with receipt | "Payment approved. Receipt TX-140582 for Rs 11,000. / Your Quarterly membership is now active."; Dashboard: Status ACTIVE, Receipt "TX-140582, Rs 11,000 by CARD on 2026-11-25" | Pass |
| 5 | 05 | **My Progress** → weight 80 → **Record weight (kg)** | weight stored | no error; **Set Fitness Goal** then shows Current value 80 | Pass |
| 6 | 02 (6a) | **Set Fitness Goal** → WEIGHT_LOSS, target 90 → **Check goal** | error | "Check the target. The date must be in the future, and the target must be below your current value for weight loss (above it otherwise). If your current weight shows 0, record your weight in My Progress first." | Pass |
| 7 | 02 (6b) | target 70, date in 2 weeks → **Check goal** → **Confirm goal** | warning + safer target; saved and flagged | "… Warning: this target is not realistic. A safer target is 78. …"; "Goal saved as Active. Your trainer can see it, marked as ambitious." | Pass |
| 8 | 03 (3a) | **Log Workout** | only Custom workout (no plan) | **From my plan** disabled | Pass |
| 9 | 03 | **Start workout**; 3 × 10 × 40 kg; second exercise 3 × 10 × 60 kg; notes → **Submit workout** | running totals; saved with weekly summary | "Total volume 3,000 kg, about 324 kcal"; "Workout saved. / This week: 1 workout(s), training volume 3,000 kg." | Pass |
| 10 | 03 (6a) | **Start workout**, sets -1 → **Add exercise** | error | "Sets and reps must be above 0 and weight cannot be negative." | Pass |
| 11 | 04 (12a) | **Log Meals** → LUNCH → **Start meal**; search biryani, portion 4 → **Add food**; lassi 1 → **Add food** → **Confirm meal** | meal totals; saved with over-target notice | "This meal: 2,220 kcal, protein 108 g, carbs 270 g, fat 79 g"; "Meal saved. / Today: 2,220 kcal of your 2,000 kcal target. / Notice: you are over your daily calorie target." | Pass |
| 12 | 04 (9a) | new meal, roti, portion 0 → **Add food** | error | "Portion must be above 0. Enter the number of servings, for example 1.5." | Pass |
| 13 | 04 (6a) | search "halwa puri" | not found, offer new food | "No food found. Use 'New food...' to add it with approximate values." | Pass |
| 14 | 05 | **My Progress** (Zara) | totals, goal progress | "Workouts per week 0.2 \| Training volume 3,000 kg \| Average daily calories 2,220 \| Weight trend 0 kg"; "Goal WEIGHT_LOSS (80 to 70 by 2026-12-09): 0% complete, 10 to go, not enough progress yet to estimate a finish date." | Pass |
| 15 | 05 (6a) | log in as Bilal → **My Progress** | totals only | "No active goal: totals only." (+ **Set Fitness Goal** button) | Pass |
| 16 | 12 | Admin → **Front Desk** → ID 5 → **Scan** → **Confirm identity** → **Check in** | person shown; checked in | "Ahmed Khan [photo] / MEMBER, membership ACTIVE"; "Checked in at 2026-11-25 17:00." | Pass |
| 17 | 12 | ID 2 (Ali) → check in | checked in | "Checked in at 2026-11-25 17:00." | Pass |
| 18 | 12 (2c) | ID 5 again → **Check out** | scan becomes check-out | "… Checked in since 2026-11-25 17:00"; "Checked out at 2026-11-25 17:00. Visit: 0 minutes." | Pass |
| 19 | 12 (2b) | ID 6 (Ayesha) → **Scan** | refused, status shown | "Check-in refused for Ayesha Siddiqui: membership FROZEN. Send the member to Memberships to renew." | Pass |
| 20 | 12 (2a) | ID 999 → **Scan** | not found | "ID 999 not found. Search by name or phone instead." | Pass |
| 21 | 08 (6a) | **Assign Trainer** → "zara" → **Search** → **View trainers** → select Sana → **Select trainer** | warning, alternatives | table "Ali Raza \| 2 / 25 \| present Yes", "Sana Malik \| 1 / 25 \| present No"; "Warning: Sana Malik is not present today or has no room. Available instead: Ali Raza. …" | Pass |
| 22 | 08 | select Ali → **Select trainer** → **Confirm assignment** (no reason), then with reason | reason required; then assigned and notified | "Write the reason for this choice (6a: the first choice was full or absent)."; "Zara Noor is now assigned to Ali Raza. Both have been notified." | Pass |
| 23 | 08 (1a) | search "nobody" | error | `No member matches "nobody". Search again by name, ID or phone.` | Pass |
| 24 | 09 (10b) | **Memberships** → Ahmed → **Open membership** → FREEZE → **Choose action** → reason → **Confirm** | frozen; FREEZE no longer offered | "Done. Status FROZEN, ends 2027-02-13."; actions now [SUSPEND, CANCEL] | Pass |
| 25 | 09 | Bilal (EXPIRED) → RENEW → **Confirm**; then FREEZE until today + 5 months → **Confirm** | renewed with cash charge; 5-month freeze refused | "… Charge: Rs 4,000 (cash)."; "Done. Status ACTIVE, ends 2026-12-25."; "This change is not allowed: a freeze must be 1 to 3 months and only for an active membership that is not already frozen. Nothing was changed." | Pass |
| 26 | 09 (10a) | Zara → **Membership** list → ACTIVE entry → **Open membership** → CANCEL → reason → **Confirm** | full refund (within 7 days), PAID | list showed "[#4 Quarterly PENDING, #5 Quarterly ACTIVE]"; "Refund due now: Rs 11,000."; "Done. Status CANCELLED, ends 2027-02-25. / Refund Rs 11,000: PAID." | Pass (see note 1) |
| 27 | 09 (10a) | **Demo → Payment gateway offline**; Ayesha → CANCEL | refund PENDING | "Done. Status CANCELLED, ends 2027-01-14. / Refund Rs 3,000: PENDING." | Pass |
| 28 | 10 (5a) | **Schedules** → **Add entry** → CLASS, Sana, Studio A, WEEKLY_4 → **Check entry** → **Confirm change** | 4 entries without clashes | "No clashes. 4 entries on 2026-11-26, 2026-12-03, 2026-12-10, 2026-12-17. Confirm to add."; "Added to the timetable." | Pass |
| 29 | 10 (6a) | same entry again → **Check entry** | clash details | "Clash with: class on 2026-11-26 18:00-19:00 in Studio A with Sana Malik; … Change the time, trainer or area and submit again." | Pass |
| 30 | 10 (6b) | trainer Omar, 07:00-08:00 → **Check entry** | refused, available trainers | "Omar Farooq is not available (on leave or inactive). Available trainers: Ali Raza, Sana Malik." | Pass |
| 31 | 11 | **Reports** → INCOME → **Choose** → **Generate report** → **Export** (CSV) | totals, table, chart; file saved | "Income: 19,000 \| Refunds: 11,000 \| Net: 8,000"; "Saved to …\exports\income_1.csv" (7 lines, header `Method,Payments,Amount (Rs)`) | Pass |
| 32 | 11 (6a) | From = today, To = yesterday → **Generate report** | error | "The end date is before the start date. Correct the dates." | Pass |
| 33 | 06 (2a) | log in as Ali → **Assign Plan** → or member ID 7 → **Select member** | access denied | "Access denied: this member is not assigned to you." | Pass |
| 34 | 06 | member Ahmed → **Select member** → BOTH + TEMPLATE → **Create plan** → **Check plan** → **Confirm assignment** | summary; template copied; accepted; assigned | "Goal: WEIGHT_LOSS 88 to 80 … Current plan: BOTH until …"; 9 rows copied; "Plan accepted: 9 exercise(s), 2,200 kcal a day. …"; "Plan assigned to Ahmed Khan. It becomes active on 2026-11-25 and the member has been notified." | Pass |
| 35 | 06 (8a) | NUTRITION + NEW, calories 900 → **Check plan** | rejected | "The plan is not accepted. A workout plan needs at least one exercise; a nutrition plan needs at least 1,200 kcal a day and no negative targets." | Pass |
| 36 | 07 (8a) | **Send Feedback** → **Select member** → **Write message** → **Send feedback** with an empty box; then a ready-made message → **Send feedback** | error; then sent with time | "Write a message of 1 to 1000 characters."; "Sent 2026-11-25 17:01." | Pass |
| 37 | 05 (1a) | **Member Progress** → **Open progress** (Ahmed) | trainer view | "Progress - Ahmed Khan" (no Record weight box) | Pass |
| 38 | 07 (2a) | log in as Omar → **Send Feedback** | no members message | "You have no assigned members yet, so there is nobody to send feedback to." | Pass |
| 39 | Inbox | log in as Ahmed → **Account → Inbox** | feedback, plan and freeze messages, newest first | "Ali Raza sent you feedback (workout, praise): Great work this week, keep it up!", "Ali Raza assigned you a new both plan from 2026-11-25 to 2027-01-06.", "Your membership was updated (freeze): status FROZEN, ends 2027-02-13.", seeded feedback | Pass |

Additional checks done earlier in the project (same kind of scripted run): the 1000-character feedback is fully readable in the inbox, opening a message removes the bold and lowers the unread count, the eye button on the password field shows the password, and Enter in the password field logs in (UI polish pass, `docs/memory.md`). Not run as part of this table: UC-03 5a (**New exercise...**), UC-04 6a second half (saving a new food from the dialog), UC-09 CHANGE_PLAN and SUSPEND from the screen (covered by `MembershipFlowTest.renewChangePlanAndSuspend`), UC-10 3a cancel from the grid (covered by `ScheduleFlowTest.cancelAnEntry3a`), UC-11 TXT export from the screen (covered by `ReportFlowTest.incomeTotalsAndTxtExport`).

**Note 1 (found during this run).** Zara's first, failed payment (step 3) left a PENDING membership. The **Membership** list shows it first ("#4 Quarterly PENDING"), and opening it offers no actions; the admin has to choose the second entry (#5 ACTIVE). This follows the UC-01 design (each payment attempt creates a membership) but is confusing on screen; see `09-limitations-and-future-work.md`.

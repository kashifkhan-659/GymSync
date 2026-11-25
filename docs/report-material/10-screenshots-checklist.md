# 10 - Screenshots checklist

Save the pictures in `docs/report-material/screenshots/` with the file names below.

**Before you start:** close the app, delete `data/gymsync.db` (fresh demo data), then start it with `mvn exec:java` or `java -jar target/gymsync.jar`. Follow the list in order — later steps use data made by earlier ones (Zara is registered in step 3). Maximise the window so tables are not cut off. Use Windows' Snipping Tool (Win + Shift + S) for one window or a dialog.

| # | File name | Account | Steps to reach it | What must be visible |
|---|---|---|---|---|
| 1 | `01-login.png` | — | Start the app | Header "GymSync", Email / Password (eye icon), **Log in**, **Register as new member**, **Remember me** |
| 2 | `02-login-error.png` | — | Email `ahmed@gymsync.pk`, password `wrong` → **Log in** | Error "Wrong email or password. Check both and try again." |
| 3 | `03-register-form.png` | — | **Register as new member**; fill Name "Zara Noor", Email `zara@gymsync.pk`, Phone 03117777777, Date of birth 2001-05-05, Password `zara1234` (click the eye to show it) | The filled form |
| 4 | `04-register-4a-email-used.png` | — | Same form but Email `ahmed@gymsync.pk` → **Create account** | UC-01 4a error dialog |
| 5 | `05-register-plan-payment.png` | — | Email back to `zara@gymsync.pk` → **Create account**; choose Plan = Quarterly | "Quarterly: 3 month(s). Total Rs 11,000.", Payment method |
| 6 | `06-demo-menu.png` | — | Open the **Demo** menu and tick **Payment gateway offline** | The menu with both check boxes; header shows "Demo: payments offline" |
| 7 | `07-payment-8a-declined.png` | — | **Confirm payment** while the gateway is offline | UC-01 8a error dialog |
| 8 | `08-payment-approved.png` | Zara | Untick the Demo switch → **Confirm payment** | "Payment approved. Receipt TX-… for Rs 11,000." dialog |
| 9 | `09-member-dashboard.png` | Zara | After the dialog | Header "Zara Noor - Member", sidebar, Dashboard with Plan, Status ACTIVE, dates, Receipt |
| 10 | `10-member-record-weight.png` | Zara | **My Progress** → type 80 → **Record weight (kg)** | Progress screen with the weight box |
| 11 | `11-member-set-goal-6b.png` | Zara | **Set Fitness Goal** → WEIGHT_LOSS, Target 70, Target date = today + 14 days → **Check goal** | Warning with "A safer target is 78", **Use the safer target** button |
| 12 | `12-member-set-goal-saved.png` | Zara | **Confirm goal** | "Goal saved as Active. Your trainer can see it, marked as ambitious." |
| 13 | `13-member-set-goal-6a.png` | Zara | Target 90 → **Check goal** | UC-02 6a error dialog |
| 14 | `14-member-log-workout.png` | Zara | **Log Workout** → **Start workout**; add 2 exercises (e.g. 3 × 10 × 40 and 3 × 10 × 60) | "From my plan" disabled (3a), table with 2 rows, "Total volume 3,000 kg, about 324 kcal" |
| 15 | `15-member-workout-saved.png` | Zara | **Submit workout** | "Workout saved. / This week: …" dialog |
| 16 | `16-member-workout-6a.png` | Zara | **Log Workout** → **Start workout** → Sets -1 → **Add exercise** | Error "Sets and reps must be above 0 …" |
| 17 | `17-member-log-meal.png` | Zara | **Log Meals** → LUNCH → **Start meal** → search "biryani", portion 4 → **Add food**; search "lassi", portion 1 → **Add food** | Food details and "This meal: 2,220 kcal …" |
| 18 | `18-member-meal-12a-over-target.png` | Zara | **Confirm meal** | "Today: 2,220 kcal of your 2,000 kcal target. / Notice: you are over your daily calorie target." |
| 19 | `19-member-meal-6a-new-food.png` | Zara | **Log Meals** → **Start meal** → search "halwa puri" → close the info dialog → **New food...** | The "New food (approximate values)" form |
| 20 | `20-member-progress.png` | Ahmed (`ahmed@gymsync.pk` / `member123`) | **Account → Log out**, log in as Ahmed → **My Progress** | Totals, goal line "…% complete, … to go, expected finish …", 4 charts |
| 21 | `21-member-progress-chart-details.png` | Ahmed | Click the **Body weight** chart | The "Records" dialog |
| 22 | `22-member-progress-6a-no-goal.png` | Bilal (`bilal@gymsync.pk` / `member123`) | Log in as Bilal → **My Progress** | "No active goal: totals only." and **Set Fitness Goal** button |
| 23 | `23-admin-front-desk-checkin.png` | Admin (`admin@gymsync.pk` / `admin123`) | **Front Desk** → ID 5 → **Scan** → **Confirm identity** → **Check in** | "Ahmed Khan [photo] MEMBER, membership ACTIVE", "Checked in at …" |
| 24 | `24-admin-front-desk-2c-checkout.png` | Admin | ID 2 → Scan → check in Ali; then ID 5 again → **Scan** | "Checked in since …" and the **Check out** button |
| 25 | `25-admin-front-desk-2b-refused.png` | Admin | ID 6 → **Scan** | "Check-in refused for Ayesha Siddiqui: membership FROZEN …" |
| 26 | `26-admin-front-desk-find.png` | Admin | **Find by name or phone**: "ahmed" → **Find** | The list "ID 5 Ahmed Khan (MEMBER, …)", "ID 7 Bilal Ahmed …" |
| 27 | `27-admin-assign-trainer-6a.png` | Admin | **Assign Trainer** → "zara" → **Search** → **View trainers** → select Sana → **Select trainer** | Profile, trainer table with "Present today", the warning naming Ali Raza |
| 28 | `28-admin-assign-trainer-done.png` | Admin | Select Ali → **Select trainer** → Reason "Sana is not in today" → **Confirm assignment** | "Zara Noor is now assigned to Ali Raza. Both have been notified." |
| 29 | `29-admin-memberships.png` | Admin | **Memberships** → click Ahmed → **Open membership** | Members table, plan/dates/status, payments table, actions list |
| 30 | `30-admin-membership-freeze-rules.png` | Admin | Action FREEZE → **Choose action** | Freeze rules text |
| 31 | `31-admin-membership-10b.png` | Admin | Reason "Travel" → **Confirm**; then look at the Action list | "Done. Status FROZEN …" and only SUSPEND, CANCEL left |
| 32 | `32-admin-membership-cancel-refund.png` | Admin | Click Zara → choose the **ACTIVE** entry in **Membership** → **Open membership** → CANCEL → **Choose action** → reason → **Confirm** | "Refund due now: Rs 11,000." and "Refund Rs 11,000: PAID." |
| 33 | `33-admin-membership-10a-pending.png` | Admin | **Demo → Payment gateway offline**; Ayesha → CANCEL → reason → **Confirm**; then switch the gateway back on | "Refund Rs 3,000: PENDING." and the header warning |
| 34 | `34-admin-membership-plans.png` | Admin | Scroll down on **Memberships** | "Membership Plans" table with Add / Remove |
| 35 | `35-admin-schedule-week.png` | Admin | **Schedules** | Week grid Mon-Sun with shifts, classes and sessions |
| 36 | `36-admin-schedule-5a-weekly.png` | Admin | **Add entry** → CLASS, Sana Malik, Studio A, date tomorrow, Start 19:00, End 20:00 (free on every day of the seeded week), capacity 15, WEEKLY_4 → **Check entry** | "No clashes. 4 entries on …" |
| 37 | `37-admin-schedule-6a-clash.png` | Admin | **Confirm change**, then **Add entry** with the same values → **Check entry** | "Clash with: …" error |
| 38 | `38-admin-schedule-6b-on-leave.png` | Admin | Trainer = Omar Farooq (ON_LEAVE) → **Check entry** | "Omar Farooq is not available …" |
| 39 | `39-admin-report-income.png` | Admin | **Reports** → INCOME → **Choose** → **Generate report** | Totals line, table, bar chart |
| 40 | `40-admin-report-export-dialog.png` | Admin | Export as CSV → **Export** | "Saved to …\exports\income_….csv" |
| 41 | `41-report-export-csv-file.png` | — | Open that CSV file in Notepad or Excel | The exported rows |
| 42 | `42-admin-report-6a.png` | Admin | To = yesterday → **Generate report** | "The end date is before the start date. Correct the dates." |
| 43 | `43-admin-report-trainer-workload.png` | Admin | TRAINER_WORKLOAD → **Choose** → **Generate report** | Table per trainer and chart |
| 44 | `44-trainer-assign-plan-2a.png` | Ali (`ali.trainer@gymsync.pk` / `trainer123`) | **Assign Plan** → "or member ID" 7 → **Select member** | "Access denied: this member is not assigned to you." |
| 45 | `45-trainer-assign-plan-template.png` | Ali | Clear the ID; Member Ahmed → **Select member** → BOTH + TEMPLATE → **Create plan** | Member summary (goal, last 7 days, current plan) and the 9 copied exercises |
| 46 | `46-trainer-assign-plan-8a.png` | Ali | New **Assign Plan** → **Select member** → NUTRITION + NEW → **Create plan** → Calories 900 → **Check plan** | UC-06 8a error |
| 47 | `47-trainer-assign-plan-done.png` | Ali | Repeat 45 → **Check plan** → **Confirm assignment** | "Plan assigned to Ahmed Khan …" |
| 48 | `48-trainer-send-feedback.png` | Ali | **Send Feedback** → **Select member** → **Write message** → click a ready-made message | Activity, topic/type, ready-made buttons, message box, counter "n / 1000" |
| 49 | `49-trainer-feedback-8a.png` | Ali | Clear the box → **Send feedback** | "Write a message of 1 to 1000 characters." |
| 50 | `50-trainer-feedback-sent.png` | Ali | Ready-made message → **Send feedback** | "Sent yyyy-MM-dd HH:mm." |
| 51 | `51-trainer-member-progress-1a.png` | Ali | **Member Progress** → Ahmed → **Open progress** | Progress screen without the Record weight box |
| 52 | `52-trainer-feedback-2a-no-members.png` | Omar (`omar.trainer@gymsync.pk` / `trainer123`) | **Send Feedback** | "You have no assigned members yet …" |
| 53 | `53-inbox.png` | Ahmed | **Account → Inbox** | Received / Message columns, unread in bold, "(n unread)" |
| 54 | `54-inbox-open-message.png` | Ahmed | Click the feedback row | Full message in the lower box; the row is no longer bold |
| 55 | `55-demo-notifications-offline.png` | any | **Demo → Notification service offline** | Header warning "Demo: notifications offline" |

Optional, for the design chapter: the rendered diagrams are already in `docs/report-material/diagrams/` (class diagram and all 18 sequence diagrams from the D5 PDF).

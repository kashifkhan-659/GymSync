# 09 - Limitations and future work

Everything here was found in the code, the tests, the scripted UI runs or `docs/memory.md`. Paths are relative to `src/main/java/com/gymsync/`.

## Known bugs and rough edges (not fixed)

| # | Problem | Where | Effect |
|---|---|---|---|
| 1 | Each payment retry after UC-01 8a creates a new PENDING membership (as the sequence diagram draws it). | `bl/controller/RegistrationController.confirmPayment` | The member's failed attempts stay in the data; the **Memberships** screen lists the PENDING attempt first, and opening it offers no actions (seen in the UI run, `07-testing.md` note 1). |
| 2 | A database error is not shown to the user. `Database.transaction` throws `IllegalStateException`, but `Dialogs.attempt` only catches `GymSyncException`. | `db/Database.java:76`, `ui/Dialogs.java` | The action stops and the error goes to the console instead of a dialog. Not seen in testing. |
| 3 | The 2b refusal text for a trainer still says "Send the member to Memberships to renew." | `bl/controller/AttendanceController.scanId` | Wrong wording when a trainer (e.g. Omar, ON_LEAVE) is refused. |
| 4 | The UC-01 4a message offers "password recovery", which does not exist. | `RegistrationController.submitRegistration` | Misleading text. |
| 5 | Export totals are written as raw numbers ("Income,19000.0") while the rows are formatted ("11,000"). | `bl/domain/report/Report.export` | Inconsistent CSV/TXT. |
| 6 | A PENDING refund (gateway offline in UC-09 10a) is never retried. | `MembershipController.payRefund` | The refund stays PENDING forever; only notifications are retried. |
| 7 | A freeze with a start date in the future makes the membership FROZEN immediately. | `bl/domain/Membership.freeze` | The member cannot check in before the freeze really starts. |
| 8 | Gateway transaction ids come from a counter started from the clock and are not saved. | `bl/service/PaymentGatewayAdapter` | Ids can repeat across runs (nothing looks them up, so there is no functional effect). |
| 9 | `scanId` calls `u.getRole()` only because the sequence diagram draws it; the result is unused. | `AttendanceController.scanId` | None (kept for design fidelity). |
| 10 | Abandoned drafts (a workout, meal, goal or plan that was started but not confirmed) stay in memory until restart. | domain lists, `db/UserStore` skips them | Not saved; no visible effect. |

## Extensions not implemented ("should" items, not drawn in the D5 sequence diagrams)

| Use case | Extension | State |
|---|---|---|
| UC-01 | 4b field marking | Messages only (no field highlighting). 9a is covered by the notification retry. |
| UC-03 | 8a saving fails → keep draft | not built |
| UC-04 | 12b saving fails → keep draft | not built |
| UC-05 | 4a no records → links to log a workout/meal | not built (empty charts say "No data for this period") |
| UC-05 | 8a export as PDF | not built (out of scope in `docs/prd.md` §7) |
| UC-06 | 10a ask "replace now or after the current plan" | not built; the new plan replaces the old one on its start date |
| UC-07 | 7a cancel → save draft | not built |
| UC-08 | 4a "Pending assignment" | only a message, no stored state |
| UC-09 | 3a edit a plan | only add and remove |
| UC-10 | edit an existing entry | only add and cancel |
| UC-11 | 6c large reports, 8a retry button | not built (8a shows an error only) |
| UC-12 | 2b approve an exception with a reason | not built |

## Simplifications (on purpose)

- **Simulated external systems.** No real payment provider and no e-mail/SMS: `PaymentGatewayAdapter` and `NotificationAdapter` simulate them; notifications appear only in the in-app inbox. The Demo menu switches them "offline" to show the failure paths.
- **No OTP, no password recovery, no "remember me".** The **Remember me** check box on the login screen is display-only.
- **Passwords:** salted SHA-256 (BR-1), not a slow password hash such as bcrypt (no extra library allowed).
- **No photo upload;** the front desk shows "[photo]".
- **No PDF export;** reports export to CSV or TXT only.
- **Single-user desktop app:** one SQLite file, no server, no concurrent users; all data is loaded into memory at start-up and saved by rewriting whole tables (fine for demo-size data).
- **Values not stored because the class diagram has no field for them:** the reason of `Payment.markFailed`, the refund transaction id in `Refund.markPaid`, the reason of `suspend`/`cancel`.
- **Cardio:** `WorkoutEntry.duration` and `distance` exist (from the diagram) but the screen does not ask for them.
- **Report history** stores only the type and filters of each report, not its rows.
- **Attendance report** counts every visit and ignores the plan/trainer/member-group filters.
- **CHANGE_PLAN** recalculates the end date but does not charge or credit the price difference.
- **No scheduled jobs:** expiry, the end of a freeze and the start of a scheduled plan are worked out when the data is next read (`Membership.getStatus`, `Member.getCurrentPlan`).
- **Not tested on a real Java 17 runtime** (built for 17, tested on JDK 25).

## Sensible future improvements

1. Reuse the PENDING membership on a payment retry, or hide failed attempts in the Memberships list (fixes bug 1).
2. Catch every exception in `Dialogs.attempt` and show a friendly "could not save" dialog (fixes bug 2); fix the wording of bugs 3-5.
3. Retry PENDING refunds like notifications (fixes bug 6).
4. A real payment gateway and e-mail/SMS behind the same interfaces — only `AppContext` needs to change (Protected Variations).
5. Password recovery and a stronger password hash.
6. Build the missing "should" extensions above (drafts, plan edit, entry edit, pending assignment, exception approval).
7. Automated UI tests and a test run on Java 17.
8. Store report results; PDF export.
9. Incremental saves (UPDATE of changed rows) if the data grows beyond demo size.

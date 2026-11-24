package com.gymsync.bl.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A member's purchase of a plan. Creator of Payment; Information Expert for status (BR-4),
 * available actions (BR-5), freeze (BR-6), renew (BR-7) and refunds (BR-8). UC-01, UC-09, UC-12.
 */
public class Membership {

    public static final String PENDING = "PENDING";
    public static final String ACTIVE = "ACTIVE";
    public static final String FROZEN = "FROZEN";
    public static final String SUSPENDED = "SUSPENDED";
    public static final String CANCELLED = "CANCELLED";
    public static final String EXPIRED = "EXPIRED";

    public static final String CHANGE_PLAN = "CHANGE_PLAN";
    public static final String RENEW = "RENEW";
    public static final String FREEZE = "FREEZE";
    public static final String SUSPEND = "SUSPEND";
    public static final String CANCEL = "CANCEL";

    public static final String CASH = "CASH";
    public static final int FULL_REFUND_DAYS = 7;
    public static final double REFUND_FEE = 0.10;

    /** BR-5 */
    private static final Map<String, List<String>> ACTIONS = Map.of(
            ACTIVE, List.of(CHANGE_PLAN, RENEW, FREEZE, SUSPEND, CANCEL),
            FROZEN, List.of(SUSPEND, CANCEL),
            SUSPENDED, List.of(RENEW, CANCEL),
            EXPIRED, List.of(RENEW, CANCEL));

    private static final Map<String, String> RULES = Map.of(
            CHANGE_PLAN, "The new plan applies from the current start date. The end date is recalculated.",
            RENEW, "Extends the membership by one plan length from today or the current end date, "
                    + "whichever is later. A cash payment of the plan price is recorded.",
            FREEZE, "Freeze for 1 to 3 months, only while ACTIVE. The end date moves forward by the freeze length.",
            SUSPEND, "Suspends the membership until it is renewed. Give a reason.",
            CANCEL, "Within 7 days of the start date: full refund of the last payment. "
                    + "Later: refund of the unused days minus a 10% fee.");

    private final int membershipId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status = PENDING;
    private LocalDate frozenUntil; // addition (§11.5): BR-6
    private final Member member;
    private MembershipPlan plan;
    private final List<Payment> payments = new ArrayList<>();

    Membership(Member member, MembershipPlan plan) {
        this.membershipId = Ids.next("memberships");
        this.member = member;
        this.plan = plan;
    }

    // addition (§11.4): restore constructor, used only by stores
    public Membership(int membershipId, Member member, MembershipPlan plan, LocalDate startDate, LocalDate endDate,
                      String status, LocalDate frozenUntil) {
        this.membershipId = membershipId;
        this.member = member;
        this.plan = plan;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.frozenUntil = frozenUntil;
        member.attach(this);
    }

    // addition (§11.4): used by Payment's restore constructor
    void attach(Payment payment) {
        payments.add(payment);
    }

    public void activate(LocalDate startDate) {
        this.startDate = startDate;
        this.endDate = plan.calculateEndDate(startDate);
        this.status = ACTIVE;
    }

    public boolean isActive() {
        return ACTIVE.equals(getStatus());
    }

    /** BR-4/BR-6: a freeze ends after frozenUntil; an ACTIVE membership past its end date is EXPIRED. */
    public String getStatus() {
        LocalDate today = LocalDate.now();
        if (FROZEN.equals(status) && frozenUntil != null && !today.isBefore(frozenUntil)) {
            status = ACTIVE;
            frozenUntil = null;
        }
        if (ACTIVE.equals(status) && endDate.isBefore(today)) {
            status = EXPIRED;
        }
        return status;
    }

    public Member getMember() {
        return member;
    }

    public Payment addPayment(double amount, String method) {
        Payment payment = new Payment(this, amount, method);
        payments.add(payment);
        return payment;
    }

    public List<Payment> getPaymentHistory() {
        return List.copyOf(payments);
    }

    /** The last APPROVED payment (the receipt; the one a refund goes back to), or null. */
    public Payment getLastPayment() {
        Payment last = null;
        for (Payment p : payments) {
            if (Payment.APPROVED.equals(p.getStatus())) {
                last = p;
            }
        }
        return last;
    }

    public List<String> getAvailableActions() {
        return ACTIONS.getOrDefault(getStatus(), List.of());
    }

    public String getActionRules(String actionType) {
        return RULES.getOrDefault(actionType, "");
    }

    /**
     * Applies an action if BR-5 allows it now. Returns false (nothing changes) when not allowed,
     * e.g. freezing a FROZEN membership (UC-09 10b). CHANGE_PLAN only passes the check here:
     * the new plan is given by changePlan(plan).
     */
    public boolean applyAction(String actionType, String reason, LocalDate startDate, LocalDate endDate) {
        if (!getAvailableActions().contains(actionType)) {
            return false;
        }
        switch (actionType) {
            case RENEW -> renew();
            case FREEZE -> {
                if (!isValidFreeze(startDate, endDate)) {
                    return false;
                }
                freeze(startDate, endDate);
            }
            case SUSPEND -> suspend(reason);
            case CANCEL -> cancel(reason);
            default -> { } // CHANGE_PLAN
        }
        return true;
    }

    public void changePlan(MembershipPlan plan) {
        this.plan = plan;
        if (startDate != null) {
            endDate = plan.calculateEndDate(startDate);
        }
    }

    /** BR-7 */
    public void renew() {
        LocalDate today = LocalDate.now();
        endDate = plan.calculateEndDate(endDate.isBefore(today) ? today : endDate);
        status = ACTIVE;
        addPayment(plan.getPrice(), CASH).markApproved(CASH);
    }

    /** BR-6: call only after the action check (see applyAction). */
    public void freeze(LocalDate startDate, LocalDate endDate) {
        this.endDate = this.endDate.plusDays(ChronoUnit.DAYS.between(startDate, endDate));
        frozenUntil = endDate;
        status = FROZEN;
    }

    private static boolean isValidFreeze(LocalDate startDate, LocalDate endDate) {
        return startDate != null && endDate != null
                && !endDate.isBefore(startDate.plusMonths(1))
                && !endDate.isAfter(startDate.plusMonths(3));
    }

    public void suspend(String reason) {
        status = SUSPENDED;
    }

    /** BR-8: full refund within 7 days of start; later unused share minus 10% fee; never negative. */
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

    public void cancel(String reason) {
        status = CANCELLED;
    }

    // addition (§11.4): getters for display and persistence
    public int getMembershipId() {
        return membershipId;
    }

    public MembershipPlan getPlan() {
        return plan;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getFrozenUntil() {
        return frozenUntil;
    }
}

package com.gymsync.bl.controller;

import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.Refund;
import com.gymsync.bl.registry.PlanCatalog;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;
import com.gymsync.bl.service.IPaymentGateway;
import com.gymsync.bl.service.PaymentResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * GRASP Controller for UC-09 Manage Memberships (SD uc09a, uc09b, uc09c refund).
 */
public class MembershipController {

    private Membership membership;
    private List<String> actions = List.of();
    private String actionType;
    private MembershipPlan newPlan;
    private Refund refund;

    private final UserRegistry users;
    private final PlanCatalog planCatalog;
    private final IPaymentGateway paymentGateway;
    private final INotificationService notifier;

    // addition (§11.8b): PlanCatalog for CHANGE_PLAN and 3a (manage plans)
    public MembershipController(UserRegistry users, PlanCatalog planCatalog, IPaymentGateway paymentGateway,
                                INotificationService notifier) {
        this.users = users;
        this.planCatalog = planCatalog;
        this.paymentGateway = paymentGateway;
        this.notifier = notifier;
    }

    // SD UC-09 steps 1-2 (uc09a)
    public List<Member> selectMemberships() {
        return users.getAllMembers();
    }

    // SD UC-09 steps 3-4 (uc09a)
    public List<Member> searchMember(String keyword) {
        return users.searchMembers(keyword);
    }

    // SD UC-09 steps 5-6 (uc09a): history and actions via the membership and getAvailableActions()
    public Membership selectMembership(int membershipId) {
        Membership ms = users.findMembership(membershipId);
        if (ms == null) {
            throw new GymSyncException("Membership " + membershipId + " not found.");
        }
        ms.getPaymentHistory();
        actions = ms.getAvailableActions();
        membership = ms;
        actionType = null;
        newPlan = null;
        refund = null;
        return ms;
    }

    // SD UC-09 steps 7-8 (uc09a): the rules, plus the charge or credit that applies now
    public String selectAction(String actionType) {
        if (membership == null || !actions.contains(actionType)) {
            throw new GymSyncException("Choose one of the actions shown for this membership.");
        }
        this.actionType = actionType;
        String rules = membership.getActionRules(actionType);
        if (Membership.CANCEL.equals(actionType)) {
            rules += " Refund due now: Rs " + String.format(Locale.US, "%,.0f", membership.calculateRefund()) + ".";
        } else if (Membership.RENEW.equals(actionType)) {
            rules += " Charge: Rs " + String.format(Locale.US, "%,.0f", membership.getPlan().getPrice()) + " (cash).";
        }
        return rules;
    }

    // SD UC-09 steps 9-11 (uc09b, refund in uc09c)
    public void confirmAction(int membershipId, String actionType, String reason, LocalDate startDate, LocalDate endDate) {
        if (membership == null || membership.getMembershipId() != membershipId || !actionType.equals(this.actionType)) {
            throw new GymSyncException("Select the membership and the action first.");
        }
        if ((Membership.SUSPEND.equals(actionType) || Membership.CANCEL.equals(actionType))
                && (reason == null || reason.isBlank())) {
            throw new GymSyncException("Give a reason for this action.");
        }
        if (Membership.CANCEL.equals(actionType)) { // 10a
            double due = membership.calculateRefund();
            membership.cancel(reason);
            if (due > 0) {
                payRefund(due);
            }
        } else {
            if (Membership.CHANGE_PLAN.equals(actionType) && newPlan == null) {
                throw new GymSyncException("Choose the new plan first.");
            }
            boolean ok = membership.applyAction(actionType, reason, startDate, endDate);
            if (!ok) { // break 10b
                throw new GymSyncException("This change is not allowed: a freeze must be 1 to 3 months and only "
                        + "for an active membership that is not already frozen. Nothing was changed.");
            }
            if (Membership.CHANGE_PLAN.equals(actionType)) {
                membership.changePlan(newPlan); // applyAction only checks CHANGE_PLAN; the plan comes from here
            }
        }
        Member m = membership.getMember();
        notifier.notify(m, "Your membership was updated (" + actionType.toLowerCase().replace('_', ' ') + "): status "
                + membership.getStatus() + ", ends " + membership.getEndDate() + "."
                + (refund == null ? "" : " Refund Rs " + String.format(Locale.US, "%,.0f", refund.getAmount())
                + " is " + refund.getStatus().toLowerCase() + "."));
        actions = membership.getAvailableActions();
        users.save(); // architecture §9
    }

    // SD UC-09 Part 3 (uc09c): refund > 0
    private void payRefund(double amount) {
        Payment p = membership.getLastPayment();
        Refund r = p.createRefund(amount);
        String txId = p.getTransactionId();
        PaymentResult result = paymentGateway.processRefund(txId, amount);
        if (result.isApproved()) {
            r.markPaid(result.getTransactionId());
        } else {
            r.markPending(); // rejected or no response
        }
        refund = r;
    }

    // ---- addition (§11.8): CHANGE_PLAN plan choice, 3a plans, multi-value returns ----

    public List<String> getAvailableActions() {
        return actions;
    }

    public List<MembershipPlan> getPlans() {
        return planCatalog.getPlans();
    }

    public void selectNewPlan(int planId) {
        MembershipPlan plan = planCatalog.findPlan(planId);
        if (plan == null) {
            throw new GymSyncException("Choose a plan from the list.");
        }
        newPlan = plan;
    }

    /** The refund made by the last CANCEL, or null. */
    public Refund getRefund() {
        return refund;
    }

    public MembershipPlan addPlan(String planName, int durationMonths, double price) {
        if (planName == null || planName.isBlank() || durationMonths < 1 || price < 0) {
            throw new GymSyncException("Give the plan a name, at least 1 month and a price of 0 or more.");
        }
        MembershipPlan plan = planCatalog.addPlan(planName.trim(), durationMonths, price);
        planCatalog.save();
        return plan;
    }

    /** Refused while any membership uses the plan (it would break the next start-up). */
    public void removePlan(int planId) {
        boolean inUse = users.getAllMembers().stream()
                .flatMap(m -> m.getMemberships().stream())
                .anyMatch(ms -> ms.getPlan().getPlanId() == planId);
        if (inUse) {
            throw new GymSyncException("This plan is used by memberships, so it cannot be removed.");
        }
        planCatalog.removePlan(planId);
        planCatalog.save();
    }
}

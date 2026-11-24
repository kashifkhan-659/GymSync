package com.gymsync.bl.controller;

import com.gymsync.app.Session;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.registry.PlanCatalog;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;
import com.gymsync.bl.service.IPaymentGateway;
import com.gymsync.bl.service.PaymentResult;

import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-01 Register and Purchase Membership (SD uc01a, uc01b, uc01c).
 * Also used by a logged-in member without an active membership to buy one (steps 5-10).
 */
public class RegistrationController {

    public static final List<String> PAYMENT_METHODS = List.of("CARD", "BANK_TRANSFER", "MOBILE_WALLET");

    private Member member;
    private MembershipPlan selectedPlan;
    private double total;

    private final UserRegistry users;
    private final PlanCatalog planCatalog;
    private final IPaymentGateway paymentGateway;
    private final INotificationService notifier;
    private final Session session;

    /** member is null for a new user (registration), or the logged-in member buying a membership. */
    public RegistrationController(Member member, Session session, UserRegistry users, PlanCatalog planCatalog,
                                  IPaymentGateway paymentGateway, INotificationService notifier) {
        this.member = member;
        this.session = session;
        this.users = users;
        this.planCatalog = planCatalog;
        this.paymentGateway = paymentGateway;
        this.notifier = notifier;
    }

    // SD UC-01 steps 1-2: the screen shows the registration form
    public void selectRegister() {
        member = null;
    }

    // SD UC-01 steps 3-4
    public int submitRegistration(String name, String email, String phone, LocalDate dateOfBirth, String password) {
        checkFields(name, email, phone, dateOfBirth, password); // 4b (not drawn)
        boolean used = users.isEmailOrPhoneUsed(email.trim(), phone.trim());
        if (used) { // break 4a
            throw new GymSyncException("This email or phone number is already registered. "
                    + "Log in instead, or use password recovery.");
        }
        member = users.createMember(name.trim(), email.trim(), phone.trim(), dateOfBirth, password);
        session.start(member); // the member is logged in
        users.save(); // architecture §9
        return member.getUserId();
    }

    // SD UC-01 steps 5-6
    public MembershipPlan selectPlan(int planId) {
        MembershipPlan plan = planCatalog.findPlan(planId);
        if (plan == null) {
            throw new GymSyncException("That plan is no longer offered. Choose another plan.");
        }
        selectedPlan = plan;
        total = plan.getPrice();
        return plan;
    }

    // SD UC-01 steps 7-9 (uc01b)
    public Payment confirmPayment(int planId, String paymentMethod) {
        if (selectedPlan == null || selectedPlan.getPlanId() != planId) {
            throw new GymSyncException("Select a plan before paying.");
        }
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
        notifier.notify(member, "Your " + selectedPlan.getPlanName() + " membership is active from "
                + ms.getStartDate() + " to " + ms.getEndDate() + ". Receipt " + p.getTransactionId() + ".");
        users.save(); // architecture §9
        return p;
    }

    // SD UC-01 step 10 (uc01c): null when there is no active membership
    public Membership viewDashboard() {
        Membership ms = member.getActiveMembership();
        if (ms != null) {
            ms.getStatus();
        }
        return ms;
    }

    // ---- addition (§11.8): multi-value returns of the SSD (rule §5.3) ----

    /** Step 4: the plan list shown after registering. */
    public List<MembershipPlan> getPlanList() {
        return planCatalog.getPlans();
    }

    /** Step 6: the payment methods. */
    public List<String> getPaymentMethods() {
        return PAYMENT_METHODS;
    }

    public double getTotal() {
        return total;
    }

    /** BR-2 and UC-01 4b: required fields, an email, an 8+ character password with a letter and a digit. */
    private static void checkFields(String name, String email, String phone, LocalDate dateOfBirth, String password) {
        if (name == null || name.isBlank() || phone == null || phone.isBlank() || dateOfBirth == null) {
            throw new GymSyncException("Fill in your name, phone and date of birth.");
        }
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new GymSyncException("Enter a valid email address, for example name@example.com.");
        }
        if (password == null || password.length() < 8 || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            throw new GymSyncException("The password needs at least 8 characters, with a letter and a digit.");
        }
    }
}

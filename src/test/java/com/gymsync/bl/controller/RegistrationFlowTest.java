package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** UC-01 main scenario, 4a, 4b and 8a, in SSD order. */
class RegistrationFlowTest {

    @TempDir
    Path dir;

    private String db;
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc01.db").toString();
        ctx = new AppContext(db);
    }

    private int quarterlyId(RegistrationController c) {
        return c.getPlanList().stream().filter(p -> p.getPlanName().equals("Quarterly")).findFirst().orElseThrow().getPlanId();
    }

    @Test
    void registerPayAndSeeDashboard() {
        RegistrationController c = ctx.newRegistrationController();
        c.selectRegister();
        int memberId = c.submitRegistration("Zara Noor", "zara@gymsync.pk", "03117777777", LocalDate.of(2001, 5, 5), "zara1234");
        assertEquals(3, c.getPlanList().size());

        MembershipPlan plan = c.selectPlan(quarterlyId(c));
        assertEquals(11000, c.getTotal());
        Payment p = c.confirmPayment(plan.getPlanId(), "CARD");
        assertEquals(Payment.APPROVED, p.getStatus());
        assertTrue(p.getTransactionId().startsWith("TX-"));

        Membership ms = c.viewDashboard();
        assertEquals(Membership.ACTIVE, ms.getStatus());
        assertEquals(LocalDate.now().plusMonths(3), ms.getEndDate());
        assertEquals(1, ctx.newSessionController().getInbox().size()); // logged in, notified

        Member reloaded = new AppContext(db).getUsers().findMemberById(memberId);
        assertTrue(reloaded.checkPassword("zara1234"));
        assertEquals(Membership.ACTIVE, reloaded.getActiveMembership().getStatus());
    }

    @Test
    void usedEmailOrPhoneIsRejected4a() {
        RegistrationController c = ctx.newRegistrationController();
        c.selectRegister();
        assertThrows(GymSyncException.class, () ->
                c.submitRegistration("Copy", "ahmed@gymsync.pk", "03119999999", LocalDate.of(2000, 1, 1), "pass1234"));
        assertThrows(GymSyncException.class, () ->
                c.submitRegistration("Copy", "new@gymsync.pk", "03004444444", LocalDate.of(2000, 1, 1), "pass1234"));
    }

    @Test
    void weakPasswordOrBadEmailIsRejected4b() {
        RegistrationController c = ctx.newRegistrationController();
        assertThrows(GymSyncException.class, () ->
                c.submitRegistration("A", "a@b.pk", "0311", LocalDate.of(2000, 1, 1), "short1"));
        assertThrows(GymSyncException.class, () ->
                c.submitRegistration("A", "not-an-email", "0311", LocalDate.of(2000, 1, 1), "longenough1"));
        assertThrows(GymSyncException.class, () ->
                c.submitRegistration("A", "a@b.pk", "0311", LocalDate.of(2000, 1, 1), "onlyletters"));
    }

    @Test
    void declinedPaymentLeavesMembershipInactive8a() {
        RegistrationController c = ctx.newRegistrationController();
        c.submitRegistration("Zara Noor", "zara@gymsync.pk", "03117777777", LocalDate.of(2001, 5, 5), "zara1234");
        int planId = quarterlyId(c);
        c.selectPlan(planId);

        ctx.newSessionController().setPaymentGatewayOnline(false);
        assertThrows(GymSyncException.class, () -> c.confirmPayment(planId, "CARD"));
        assertNull(c.viewDashboard());

        ctx.newSessionController().setPaymentGatewayOnline(true); // try again at step 7
        assertEquals(Payment.APPROVED, c.confirmPayment(planId, "CARD").getStatus());
        assertNotNull(c.viewDashboard());
    }

    @Test
    void loggedInMemberWithoutMembershipCanBuyOne() {
        ctx.newSessionController().login("bilal@gymsync.pk", "member123"); // EXPIRED
        RegistrationController c = ctx.newRegistrationController();
        assertNull(c.viewDashboard());
        int planId = quarterlyId(c);
        c.selectPlan(planId);
        c.confirmPayment(planId, "CASH");
        assertEquals(Membership.ACTIVE, c.viewDashboard().getStatus());
    }
}

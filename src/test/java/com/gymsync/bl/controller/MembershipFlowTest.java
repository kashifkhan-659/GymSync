package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Refund;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UC-09 main scenario (each action), 10a, 10b and 3a, in SSD order. */
class MembershipFlowTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();
    private String db;
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc09.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("admin@gymsync.pk", "admin123");
    }

    private int membershipOf(String email) {
        return ctx.getUsers().findMember(email).getMemberships().get(0).getMembershipId();
    }

    @Test
    void freezeThenFreezeAgainIsRefused10b() {
        MembershipController c = ctx.newMembershipController();
        assertEquals(3, c.selectMemberships().size());
        assertEquals(2, c.searchMember("ahmed").size());
        int id = membershipOf("ahmed@gymsync.pk");
        Membership ms = c.selectMembership(id);
        assertEquals(List.of("CHANGE_PLAN", "RENEW", "FREEZE", "SUSPEND", "CANCEL"), c.getAvailableActions());
        assertFalse(c.selectAction(Membership.FREEZE).isBlank());

        LocalDate oldEnd = ms.getEndDate();
        assertThrows(GymSyncException.class, // 10b: 5 months is too long, nothing changes
                () -> c.confirmAction(id, Membership.FREEZE, "travel", today, today.plusMonths(5)));
        assertEquals(Membership.ACTIVE, ms.getStatus());
        assertEquals(oldEnd, ms.getEndDate());

        c.confirmAction(id, Membership.FREEZE, "travel", today, today.plusMonths(1));
        assertEquals(Membership.FROZEN, new AppContext(db).getUsers().findMembership(id).getStatus());
        c.selectMembership(id);
        assertThrows(GymSyncException.class, () -> c.selectAction(Membership.FREEZE)); // already frozen (10b)
    }

    @Test
    void cancelPaysTheRefundOrLeavesItPending10a() {
        MembershipController c = ctx.newMembershipController();
        int ahmed = membershipOf("ahmed@gymsync.pk");
        c.selectMembership(ahmed);
        assertTrue(c.selectAction(Membership.CANCEL).contains("Refund due now"));
        assertThrows(GymSyncException.class, () -> c.confirmAction(ahmed, Membership.CANCEL, "", null, null)); // reason
        c.confirmAction(ahmed, Membership.CANCEL, "moving abroad", null, null);
        assertEquals(Refund.PAID, c.getRefund().getStatus());
        assertTrue(c.getRefund().getAmount() > 0);
        assertTrue(c.getAvailableActions().isEmpty());

        ctx.newSessionController().setPaymentGatewayOnline(false);
        MembershipController c2 = ctx.newMembershipController();
        int ayesha = membershipOf("ayesha@gymsync.pk"); // FROZEN: cancel is still allowed
        c2.selectMembership(ayesha);
        c2.selectAction(Membership.CANCEL);
        c2.confirmAction(ayesha, Membership.CANCEL, "no longer coming", null, null);
        assertEquals(Refund.PENDING, c2.getRefund().getStatus());

        AppContext reloaded = new AppContext(db);
        assertEquals(Membership.CANCELLED, reloaded.getUsers().findMembership(ayesha).getStatus());
        assertEquals(Refund.PENDING, reloaded.getUsers().findMembership(ayesha).getLastPayment().getRefund().getStatus());
    }

    @Test
    void renewChangePlanAndSuspend() {
        MembershipController c = ctx.newMembershipController();
        int bilal = membershipOf("bilal@gymsync.pk"); // EXPIRED
        c.selectMembership(bilal);
        assertTrue(c.selectAction(Membership.RENEW).contains("Charge"));
        c.confirmAction(bilal, Membership.RENEW, "", null, null);
        Membership ms = ctx.getUsers().findMembership(bilal);
        assertEquals(Membership.ACTIVE, ms.getStatus());
        assertEquals(2, ms.getPaymentHistory().size());

        c.selectMembership(bilal);
        c.selectAction(Membership.CHANGE_PLAN);
        assertThrows(GymSyncException.class, () -> c.confirmAction(bilal, Membership.CHANGE_PLAN, "", null, null));
        MembershipPlan yearly = c.getPlans().stream().filter(p -> p.getPlanName().equals("Yearly")).findFirst().orElseThrow();
        c.selectNewPlan(yearly.getPlanId());
        c.confirmAction(bilal, Membership.CHANGE_PLAN, "wants a year", null, null);
        assertEquals("Yearly", ms.getPlan().getPlanName());
        assertEquals(ms.getStartDate().plusMonths(12), ms.getEndDate());

        c.selectMembership(bilal);
        c.selectAction(Membership.SUSPEND);
        c.confirmAction(bilal, Membership.SUSPEND, "unpaid locker fee", null, null);
        assertEquals(Membership.SUSPENDED, ms.getStatus());
    }

    @Test
    void managePlans3a() {
        MembershipController c = ctx.newMembershipController();
        MembershipPlan student = c.addPlan("Student", 1, 3000);
        assertEquals(4, new AppContext(db).getPlanCatalog().getPlans().size());
        c.removePlan(student.getPlanId());
        assertEquals(3, new AppContext(db).getPlanCatalog().getPlans().size());
        int monthlyId = ctx.getUsers().findMember("bilal@gymsync.pk").getMemberships().get(0).getPlan().getPlanId();
        assertThrows(GymSyncException.class, () -> c.removePlan(monthlyId)); // in use
    }
}

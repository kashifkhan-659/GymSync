package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** BR-3 to BR-8. */
class MembershipTest {

    private final LocalDate today = LocalDate.now();
    private final MembershipPlan monthly = new MembershipPlan("Monthly", 1, 4000);
    private final MembershipPlan quarterly = new MembershipPlan("Quarterly", 3, 11000);

    private static Member member() {
        return new Member("Test Member", "test@gymsync.pk", "03001234567", LocalDate.of(2000, 1, 1), "member123");
    }

    private Membership paid(MembershipPlan plan, LocalDate start) {
        Membership membership = member().addMembership(plan);
        membership.addPayment(plan.getPrice(), "CARD").markApproved("TX-1");
        membership.activate(start);
        return membership;
    }

    @Test
    void endDateIsStartPlusDurationMonths() {
        assertEquals(LocalDate.of(2026, 4, 30), quarterly.calculateEndDate(LocalDate.of(2026, 1, 30)));
        assertEquals(LocalDate.of(2026, 2, 28), monthly.calculateEndDate(LocalDate.of(2026, 1, 31)));
    }

    @Test
    void newMembershipIsPendingUntilActivated() {
        Membership membership = member().addMembership(monthly);
        assertEquals(Membership.PENDING, membership.getStatus());
        assertFalse(membership.getMember().canCheckIn());

        membership.activate(today);
        assertEquals(Membership.ACTIVE, membership.getStatus());
        assertEquals(today.plusMonths(1), membership.getEndDate());
        assertTrue(membership.getMember().canCheckIn());
    }

    @Test
    void activeMembershipPastEndDateIsExpired() {
        Membership membership = paid(monthly, today.minusMonths(2));
        assertEquals(Membership.EXPIRED, membership.getStatus());
        assertFalse(membership.isActive());
        assertEquals(List.of(Membership.RENEW, Membership.CANCEL), membership.getAvailableActions());
    }

    @Test
    void freezeMovesEndDateAndCannotBeRepeated() {
        Membership membership = paid(monthly, today);
        LocalDate oldEnd = membership.getEndDate();
        LocalDate until = today.plusMonths(1);

        assertTrue(membership.applyAction(Membership.FREEZE, "travel", today, until));
        assertEquals(Membership.FROZEN, membership.getStatus());
        assertEquals(oldEnd.plusDays(ChronoUnit.DAYS.between(today, until)), membership.getEndDate());
        assertFalse(membership.getMember().canCheckIn());

        LocalDate endAfterFirstFreeze = membership.getEndDate();
        assertFalse(membership.applyAction(Membership.FREEZE, "again", today, until)); // UC-09 10b
        assertEquals(endAfterFirstFreeze, membership.getEndDate());
    }

    @Test
    void freezeMustBeOneToThreeMonths() {
        Membership membership = paid(quarterly, today);
        assertFalse(membership.applyAction(Membership.FREEZE, "too long", today, today.plusMonths(4)));
        assertFalse(membership.applyAction(Membership.FREEZE, "too short", today, today.plusDays(10)));
        assertEquals(Membership.ACTIVE, membership.getStatus());
    }

    @Test
    void frozenMembershipIsActiveAgainAfterFrozenUntil() {
        Membership membership = paid(quarterly, today.minusMonths(2));
        membership.freeze(today.minusMonths(1), today.minusDays(1));
        assertEquals(Membership.ACTIVE, membership.getStatus());
        assertNull(membership.getFrozenUntil());
    }

    @Test
    void renewExtendsFromEndDateAndRecordsCashPayment() {
        Membership membership = paid(monthly, today);
        LocalDate oldEnd = membership.getEndDate();

        membership.renew();

        assertEquals(oldEnd.plusMonths(1), membership.getEndDate());
        assertEquals(2, membership.getPaymentHistory().size());
        Payment last = membership.getLastPayment();
        assertEquals(4000, last.getAmount());
        assertEquals(Membership.CASH, last.getMethod());
        assertEquals(Payment.APPROVED, last.getStatus());
    }

    @Test
    void renewExpiredMembershipExtendsFromToday() {
        Membership membership = paid(monthly, today.minusMonths(3));
        assertTrue(membership.applyAction(Membership.RENEW, "", null, null));
        assertEquals(today.plusMonths(1), membership.getEndDate());
        assertEquals(Membership.ACTIVE, membership.getStatus());
    }

    @Test
    void refundWithinSevenDaysIsFullLastPayment() {
        assertEquals(4000, paid(monthly, today.minusDays(3)).calculateRefund(), 0.001);
        assertEquals(4000, paid(monthly, today.minusDays(7)).calculateRefund(), 0.001);
    }

    @Test
    void refundLaterIsUnusedShareMinusTenPercent() {
        LocalDate start = today.minusDays(30);
        LocalDate end = start.plusMonths(3);
        double expected = (double) ChronoUnit.DAYS.between(today, end) / ChronoUnit.DAYS.between(start, end) * 11000 * 0.9;

        assertEquals(expected, paid(quarterly, start).calculateRefund(), 0.001);
    }

    @Test
    void refundIsZeroWithoutApprovedPaymentOrAfterEnd() {
        Membership unpaid = member().addMembership(monthly);
        unpaid.activate(today);
        assertEquals(0, unpaid.calculateRefund());

        assertEquals(0, paid(monthly, today.minusMonths(3)).calculateRefund());
    }

    @Test
    void cancelledMembershipHasNoActions() {
        Membership membership = paid(monthly, today);
        assertTrue(membership.applyAction(Membership.CANCEL, "moving", null, null));
        assertEquals(Membership.CANCELLED, membership.getStatus());
        assertTrue(membership.getAvailableActions().isEmpty());
    }
}

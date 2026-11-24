package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** BR-1, BR-15, BR-17 and polymorphism through the User type. */
class UserTest {

    private final LocalDate today = LocalDate.now();

    private static Member member(String email) {
        return new Member("Member", email, email, LocalDate.of(2000, 1, 1), "member123");
    }

    @Test
    void passwordIsSaltedHashAndChecks() {
        Member a = member("a@t.pk");
        Member b = member("b@t.pk");
        assertTrue(a.checkPassword("member123"));
        assertFalse(a.checkPassword("wrong"));
        assertFalse(a.checkPassword(null));
        assertFalse(a.passwordHash.contains("member123"));
        assertNotEquals(a.passwordHash, b.passwordHash); // different salts
    }

    @Test
    void roleAndCheckInArePolymorphic() {
        Member withMembership = member("m1@t.pk");
        withMembership.addMembership(new MembershipPlan("Monthly", 1, 4000)).activate(today);
        Member without = member("m2@t.pk");
        Trainer active = new Trainer("Ali", "ali@t.pk", "0301", "trainer123", "Strength", 25, Trainer.ACTIVE);
        Trainer onLeave = new Trainer("Omar", "omar@t.pk", "0303", "trainer123", "Yoga", 25, Trainer.ON_LEAVE);
        Admin admin = new Admin("Admin", "admin@t.pk", "0300", "admin123", "FULL");

        List<User> users = List.of(withMembership, without, active, onLeave, admin);

        assertEquals(List.of("MEMBER", "MEMBER", "TRAINER", "TRAINER", "ADMIN"),
                users.stream().map(User::getRole).toList());
        assertEquals(List.of(true, false, true, false, true),
                users.stream().map(User::canCheckIn).toList());
    }

    @Test
    void trainerCapacityCountsActiveAssignments() {
        Trainer sana = new Trainer("Sana", "sana@t.pk", "0302", "trainer123", "Cardio", 2, Trainer.ACTIVE);
        Member first = member("f@t.pk");
        Member second = member("s@t.pk");

        first.assignTrainer(sana, today, null);
        assertTrue(sana.hasCapacity());
        second.assignTrainer(sana, today, null);
        assertFalse(sana.hasCapacity());
        assertEquals(2, sana.getMemberCount());
        assertSame(second, sana.findAssignedMember(second.getUserId()));

        Trainer ali = new Trainer("Ali", "ali2@t.pk", "0304", "trainer123", "Strength", 25, Trainer.ACTIVE);
        second.assignTrainer(ali, today, null); // closes the old assignment
        assertTrue(sana.hasCapacity());
        assertSame(ali, second.getCurrentTrainer());
    }
}

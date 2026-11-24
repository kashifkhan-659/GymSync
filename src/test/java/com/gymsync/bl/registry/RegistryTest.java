package com.gymsync.bl.registry;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.AttendanceRecord;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/** Registry operations from Appendix A, on the seeded demo data. */
class RegistryTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();
    private AppContext ctx;
    private UserRegistry users;
    private Member ahmed;
    private Trainer ali;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir.resolve("r.db").toString());
        users = ctx.getUsers();
        ahmed = users.findMember("ahmed@gymsync.pk");
        ali = users.findTrainer(users.findByEmail("ali.trainer@gymsync.pk").getUserId());
    }

    @Test
    void userSearchByIdEmailPhoneOrName() {
        assertSame(ahmed, users.findMember(String.valueOf(ahmed.getUserId())));
        assertSame(ahmed, users.findMember("03004444444"));
        assertSame(ahmed, users.findMember("Ahmed Khan"));
        assertEquals("Ayesha Siddiqui", users.findMember("ayesha").getName());
        assertNull(users.findMember("nobody"));
        assertEquals(3, users.searchMembers("").size());
        assertEquals(2, users.searchMembers("ahmed").size()); // Ahmed Khan, Bilal Ahmed
        assertSame(ahmed, users.findMemberById(ahmed.getUserId()));
        assertSame(ali, users.findUser(ali.getUserId()));
    }

    @Test
    void emailOrPhoneUniqueness() {
        assertTrue(users.isEmailOrPhoneUsed("AHMED@gymsync.pk", "03990000000"));
        assertTrue(users.isEmailOrPhoneUsed("new@gymsync.pk", "03001111111")); // Ali's phone
        assertFalse(users.isEmailOrPhoneUsed("new@gymsync.pk", "03990000000"));

        Member created = users.createMember("New Member", "new@gymsync.pk", "03990000000", LocalDate.of(2001, 1, 1), "pass1234");
        assertTrue(users.isEmailOrPhoneUsed("new@gymsync.pk", "x"));
        assertSame(created, users.findByEmail("new@gymsync.pk"));
    }

    @Test
    void membershipsAndPayments() {
        Membership ms = ahmed.getMemberships().get(0);
        assertSame(ms, users.findMembership(ms.getMembershipId()));
        assertTrue(users.getPayments(today.minusWeeks(7), today).contains(ms.getLastPayment()));
        assertFalse(users.getPayments(today.plusDays(1), today.plusDays(30)).contains(ms.getLastPayment()));
    }

    @Test
    void catalogs() {
        PlanCatalog plans = ctx.getPlanCatalog();
        MembershipPlan student = plans.addPlan("Student", 1, 3000);
        assertSame(student, plans.findPlan(student.getPlanId()));
        plans.removePlan(student.getPlanId());
        assertNull(plans.findPlan(student.getPlanId()));

        assertEquals(1, ctx.getFoodCatalog().searchFood("ROTI").size());
        assertEquals("Kettlebell", ctx.getExerciseLibrary().addCustomExercise("Kettlebell", "STRENGTH").getName());
    }

    @Test
    void timetableWeekAndClashes() {
        Timetable timetable = ctx.getTimetable();
        assertTrue(timetable.getWeek(today.plusWeeks(1)).isEmpty());

        LocalDate monday = today.with(DayOfWeek.MONDAY);
        ScheduleEntry clash = timetable.createEntry(ScheduleEntry.CLASS, ali, timetable.findArea(
                timetable.getWeek(today).get(0).getArea().getAreaId()), monday, LocalTime.of(9, 0), LocalTime.of(10, 0), 10);
        assertEquals(1, timetable.findClashes(clash).size()); // Ali's Monday shift

        int before = timetable.getWeek(today).size();
        timetable.addEntry(clash);
        assertEquals(before + 1, timetable.getWeek(today).size());
        timetable.removeEntry(clash);
        assertEquals(before, timetable.getWeek(today).size());
    }

    @Test
    void attendanceVisitsAndOpenCheckIn() {
        AttendanceRegistry attendance = ctx.getAttendance();
        LocalDate lastWorkday = today.minusDays(1);
        while (lastWorkday.getDayOfWeek() == DayOfWeek.SUNDAY) {
            lastWorkday = lastWorkday.minusDays(1);
        }
        assertTrue(attendance.isPresent(ali, lastWorkday));
        assertEquals(ahmed.getWorkoutLogs().size(), attendance.countVisits(ahmed, today.minusWeeks(7), today));

        assertNull(attendance.findOpenRecord(ahmed));
        AttendanceRecord record = attendance.createCheckIn(ahmed, LocalDateTime.now());
        assertSame(record, attendance.findOpenRecord(ahmed));
        assertTrue(attendance.isPresent(ahmed, today));
        record.checkOut(LocalDateTime.now().plusMinutes(1));
        assertNull(attendance.findOpenRecord(ahmed));

        User admin = users.findByEmail("admin@gymsync.pk");
        assertEquals(0, attendance.countVisits(admin, today.minusYears(1), today));
    }
}

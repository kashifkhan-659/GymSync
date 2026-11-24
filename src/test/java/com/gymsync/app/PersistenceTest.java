package com.gymsync.app;

import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.Feedback;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.bl.domain.User;
import com.gymsync.bl.domain.WorkoutLog;
import com.gymsync.bl.domain.report.Report;
import com.gymsync.bl.registry.UserRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Seeder (prd.md §8) and save -> reload round trip for all six registries on a temp DB file. */
class PersistenceTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();

    @Test
    void seederCreatesTheSevenDemoAccountsAndData() {
        Path db = dir.resolve("seed.db");
        AppContext ctx = new AppContext(db.toString());
        UserRegistry users = ctx.getUsers();
        assertTrue(Files.exists(db));

        Map<String, String> logins = Map.of(
                "admin@gymsync.pk", "admin123", "ali.trainer@gymsync.pk", "trainer123",
                "sana.trainer@gymsync.pk", "trainer123", "omar.trainer@gymsync.pk", "trainer123",
                "ahmed@gymsync.pk", "member123", "ayesha@gymsync.pk", "member123", "bilal@gymsync.pk", "member123");
        logins.forEach((email, password) -> assertTrue(users.findByEmail(email).checkPassword(password), email));
        assertEquals(3, users.getAllMembers().size());
        assertEquals(List.of("Ali Raza", "Sana Malik"), users.getActiveTrainers().stream().map(User::getName).toList());

        Member ahmed = users.findMember("ahmed@gymsync.pk");
        assertTrue(ahmed.canCheckIn());
        assertEquals("Ali Raza", ahmed.getCurrentTrainer().getName());
        assertEquals(TrainingPlan.BOTH, ahmed.getCurrentPlan().getPlanType());
        assertEquals(FitnessGoal.WEIGHT_LOSS, ahmed.getActiveGoal().getGoalType());
        assertTrue(ahmed.getWorkoutLogs().size() >= 15);
        assertEquals(Membership.FROZEN, users.findMember("ayesha@gymsync.pk").getMemberships().get(0).getStatus());
        assertEquals(Membership.EXPIRED, users.findMember("bilal@gymsync.pk").getMemberships().get(0).getStatus());

        assertEquals(3, ctx.getPlanCatalog().getPlans().size());
        assertEquals(20, ctx.getExerciseLibrary().getExercises().size());
        assertEquals(30, ctx.getFoodCatalog().searchFood("").size());
        List<ScheduleEntry> week = ctx.getTimetable().getWeek(today);
        assertFalse(week.isEmpty());
        week.forEach(e -> assertTrue(ctx.getTimetable().findClashes(e).isEmpty()));
        assertFalse(ctx.getAttendance().isPresent(ahmed, today)); // nobody checked in yet today

        assertEquals(3, new AppContext(db.toString()).getUsers().getAllMembers().size()); // no second seeding
    }

    @Test
    void everythingSurvivesSaveAndReload() {
        String db = dir.resolve("round.db").toString();
        AppContext first = new AppContext(db);
        UserRegistry users = first.getUsers();
        Member ahmed = users.findMember("ahmed@gymsync.pk");
        Admin admin = users.findAdmin(users.findByEmail("admin@gymsync.pk").getUserId());

        // change something in every registry
        ahmed.getMemberships().get(0).getLastPayment().createRefund(500).markPaid("RF-1");
        Report report = Report.create(Report.INCOME);
        report.setFilters(today.minusDays(30), today, 0, 0, Report.ALL);
        report.generate(users, first.getAttendance());
        admin.addReport(report);
        WorkoutLog draft = ahmed.createWorkoutLog(today); // never completed: must not be saved
        first.getPlanCatalog().addPlan("Student", 1, 3000);
        first.getExerciseLibrary().addCustomExercise("Kettlebell Swing", "STRENGTH");
        first.getFoodCatalog().addFood(new Food("Sheer Khurma", "1 bowl", 330, 8, 45, 13));
        first.getTimetable().getWeek(today).get(0).cancel();
        first.getAttendance().createCheckIn(ahmed, LocalDateTime.now().withNano(0));

        first.getPlanCatalog().save();
        first.getExerciseLibrary().save();
        first.getFoodCatalog().save();
        users.save();
        first.getTimetable().save();
        first.getAttendance().save();

        AppContext second = new AppContext(db);
        assertEquals(describe(first), describe(second));

        Member reloaded = second.getUsers().findMember("ahmed@gymsync.pk");
        assertTrue(reloaded.getWorkoutLogs().stream().allMatch(WorkoutLog::isComplete));
        assertTrue(reloaded.checkPassword("member123"));
        assertNotNull(second.getAttendance().findOpenRecord(reloaded));
        assertEquals(ahmed.getWorkoutLogs().size() - 1, reloaded.getWorkoutLogs().size());
        assertNotNull(draft);
    }

    /** One line per object with every saved value, so two loads can be compared as text. */
    private String describe(AppContext ctx) {
        UserRegistry users = ctx.getUsers();
        StringBuilder s = new StringBuilder();
        ctx.getPlanCatalog().getPlans().forEach(p -> line(s, p.getPlanId(), p.getPlanName(), p.getDurationMonths(), p.getPrice()));
        ctx.getExerciseLibrary().getExercises().forEach(e -> line(s, e.getExerciseId(), e.getName(), e.getType()));
        ctx.getFoodCatalog().searchFood("").forEach(f -> line(s, f.getFoodId(), f.getDetails()));
        for (Member m : users.getAllMembers()) {
            line(s, m.getUserId(), m.getName(), m.getEmail(), m.getPhone(), m.getPasswordHash(), m.getDateOfBirth());
            for (Membership ms : m.getMemberships()) {
                line(s, ms.getMembershipId(), ms.getPlan().getPlanName(), ms.getStartDate(), ms.getEndDate(),
                        ms.getStatus(), ms.getFrozenUntil());
                for (Payment p : ms.getPaymentHistory()) {
                    line(s, p.getPaymentId(), p.getAmount(), p.getMethod(), p.getPaymentDate(), p.getStatus(),
                            p.getTransactionId(), p.getRefund() == null ? "-" : p.getRefund().getAmount() + p.getRefund().getStatus());
                }
            }
            m.getGoals().forEach(g -> line(s, g.getGoalId(), g.getGoalType(), g.getStartValue(), g.getTargetValue(),
                    g.getTargetDate(), g.getStatus(), g.getCreatedOn(), g.isFlaggedForTrainer()));
            m.getMeasurements().forEach(b -> line(s, b.getMeasurementId(), b.getDate(), b.getWeight()));
            m.getWorkoutLogs().stream().filter(WorkoutLog::isComplete).forEach(w -> line(s, w.getWorkoutId(), w.getDate(),
                    w.getNotes(), w.getTotalVolume(), w.getCaloriesBurned(), w.getStatus(), w.getEntries().stream()
                            .map(e -> e.getExercise().getName() + e.getSets() + "x" + e.getReps() + "@" + e.getWeight())
                            .collect(Collectors.joining(","))));
            m.getMealLogs().forEach(meal -> line(s, meal.getMealId(), meal.getDate(), meal.getMealType(), meal.getStatus(),
                    meal.getItems().stream().map(i -> i.getFood().getName() + i.getPortionSize()).collect(Collectors.joining(","))));
            m.getAssignments().forEach(a -> line(s, a.getAssignmentId(), a.getTrainer().getName(), a.getStartDate(),
                    a.getEndDate(), a.getReason(), a.isActive()));
            m.getPlans().forEach(p -> line(s, p.getPlanId(), p.getPlanType(), p.getStatus(), p.getStartDate(),
                    p.getEndDate(), p.getDailyCalorieTarget(), p.getProteinTarget(), p.getCarbsTarget(), p.getFatTarget(),
                    p.getPlanExercises().stream().map(pe -> pe.getDayNumber() + pe.getExercise().getName() + pe.getSets()
                            + "x" + pe.getReps() + "/" + pe.getRestSeconds()).collect(Collectors.joining(","))));
            m.getFeedback().forEach(f -> line(s, f.getFeedbackId(), f.getTopic(), f.getFeedbackType(), f.getMessage(),
                    f.getSentTime(), f.getReply()));
        }
        Stream.of("ali.trainer@gymsync.pk", "sana.trainer@gymsync.pk", "omar.trainer@gymsync.pk")
                .map(email -> users.findTrainer(users.findByEmail(email).getUserId()))
                .forEach(t -> line(s, t.getUserId(), t.getName(), t.getSpecialty(), t.getMaxMembers(), t.getStatus(),
                        t.getMemberCount(), t.getCreatedPlans().size(),
                        t.getGivenFeedback().stream().map(Feedback::getMessage).toList()));
        Admin admin = users.findAdmin(users.findByEmail("admin@gymsync.pk").getUserId());
        line(s, admin.getUserId(), admin.getName(), admin.getAccessLevel());
        admin.getReports().forEach(r -> line(s, r.getReportId(), r.getReportType(), r.getStartDate(), r.getEndDate(),
                r.getPlanId(), r.getTrainerId(), r.getMemberGroup(), r.getGeneratedOn()));
        ctx.getTimetable().getWeek(today).forEach(e -> line(s, e.getEntryId(), e.getEntryType(),
                e.getLeader() == null ? "-" : e.getLeader().getName(), e.getArea().getAreaName(), e.getDate(),
                e.getStartTime(), e.getEndTime(), e.getCapacity(), e.getStatus()));
        ctx.getAttendance().getRecords(today.minusYears(1), today).forEach(r -> line(s, r.getAttendanceId(),
                r.getPerson().getName(), r.getCheckInTime(), r.getCheckOutTime(), r.getVisitDuration()));
        return s.toString();
    }

    private static void line(StringBuilder s, Object... parts) {
        s.append(Stream.of(parts).map(String::valueOf).collect(Collectors.joining(" | "))).append('\n');
    }

    @Test
    void trainersHaveTheirSeededMembers() {
        UserRegistry users = new AppContext(dir.resolve("t.db").toString()).getUsers();
        Trainer ali = users.findTrainer(users.findByEmail("ali.trainer@gymsync.pk").getUserId());
        assertEquals(List.of("Ahmed Khan", "Ayesha Siddiqui"), ali.getAssignedMembers().stream().map(User::getName).toList());
        assertEquals(1, ali.getGivenFeedback().size());
    }
}

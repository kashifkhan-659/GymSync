package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** UC-02 main scenario, 6a, 6b and 8a, in SSD order. */
class GoalFlowTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();
    private String db;
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc02.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("ahmed@gymsync.pk", "member123");
    }

    @Test
    void newGoalReplacesTheOldOneOfTheSameType() {
        GoalController c = ctx.newGoalController();
        c.selectSetFitnessGoal();
        assertEquals(85, c.selectGoalType(FitnessGoal.WEIGHT_LOSS)); // latest weight
        FitnessGoal goal = c.submitGoal(82, today.plusWeeks(8));
        assertTrue(c.isRealistic());
        c.confirmGoal();

        Member ahmed = new AppContext(db).getUsers().findMember("ahmed@gymsync.pk");
        FitnessGoal active = ahmed.getActiveGoal(FitnessGoal.WEIGHT_LOSS);
        assertEquals(goal.getGoalId(), active.getGoalId());
        assertEquals(1, ahmed.getGoals().stream().filter(g -> FitnessGoal.REPLACED.equals(g.getStatus())).count());
        assertFalse(active.isFlaggedForTrainer());
    }

    @Test
    void wrongValuesAreRejected6a() {
        GoalController c = ctx.newGoalController();
        c.selectGoalType(FitnessGoal.WEIGHT_LOSS);
        assertThrows(GymSyncException.class, () -> c.submitGoal(80, today.minusDays(1)));
        assertThrows(GymSyncException.class, () -> c.submitGoal(90, today.plusWeeks(4)));
        assertThrows(GymSyncException.class, c::confirmGoal); // nothing valid submitted
    }

    @Test
    void unrealisticGoalSuggestsSaferTargetAndIsFlaggedIfKept6b() {
        GoalController c = ctx.newGoalController();
        c.selectGoalType(FitnessGoal.WEIGHT_LOSS);
        c.submitGoal(75, today.plusWeeks(2)); // 10 kg in 2 weeks
        assertFalse(c.isRealistic());
        assertEquals(83, c.getSuggestedTarget(), 0.01); // 85 - 1 kg x 2 weeks
        c.confirmGoal(); // the member keeps the own target
        assertTrue(ctx.getUsers().findMember("ahmed@gymsync.pk").getActiveGoal(FitnessGoal.WEIGHT_LOSS).isFlaggedForTrainer());
    }

    @Test
    void goalIsSavedEvenWithoutATrainer8a() {
        ctx.newSessionController().logout();
        RegistrationController r = ctx.newRegistrationController();
        int id = r.submitRegistration("No Trainer", "nt@gymsync.pk", "03118888888", LocalDate.of(2000, 1, 1), "pass1234");
        GoalController c = ctx.newGoalController();
        assertEquals(0, c.selectGoalType(FitnessGoal.WORKOUTS_PER_WEEK));
        c.submitGoal(3, today.plusWeeks(4));
        c.confirmGoal();
        Member reloaded = new AppContext(db).getUsers().findMemberById(id);
        assertNull(reloaded.getCurrentTrainer());
        assertNotNull(reloaded.getActiveGoal());
    }
}

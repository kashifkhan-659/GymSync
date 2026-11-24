package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.TrainingPlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** UC-06 main scenario (all three sources), 2a and 8a, in SSD order. */
class PlanFlowTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();
    private String db;
    private AppContext ctx;
    private int ahmedId;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc06.db").toString();
        ctx = new AppContext(db);
        ahmedId = ctx.getUsers().findMember("ahmed@gymsync.pk").getUserId();
        ctx.newSessionController().login("ali.trainer@gymsync.pk", "trainer123");
    }

    @Test
    void assignPlanFromTemplateReplacesTheCurrentPlan() {
        PlanController c = ctx.newPlanController();
        c.selectAssignPlan(ahmedId);
        assertNotNull(c.getGoal());
        assertNotNull(c.getRecentProgress());
        TrainingPlan old = c.getCurrentPlan();
        assertNotNull(old);

        TrainingPlan p = c.choosePlanType(TrainingPlan.BOTH, TrainingPlan.TEMPLATE);
        assertEquals(9, p.getPlanExercises().size()); // copied from Ali's last BOTH plan
        c.addExercise(4, c.getExercises().get(13).getExerciseId(), 1, 1, 0); // treadmill day
        assertTrue(c.setFoodTargets(2100, 150, 220, 65));
        c.confirmAssignment(today, today.plusWeeks(6));

        Member ahmed = new AppContext(db).getUsers().findMemberById(ahmedId);
        assertEquals(p.getPlanId(), ahmed.getCurrentPlan().getPlanId()); // starts today: active now
        assertEquals(10, ahmed.getCurrentPlan().getExercises().size());
        assertEquals(TrainingPlan.ARCHIVED, ahmed.getPlans().stream()
                .filter(x -> x.getPlanId() == old.getPlanId()).findFirst().orElseThrow().getStatus());
        ctx.newSessionController().logout();
        assertTrue(ctx.newSessionController().login("ahmed@gymsync.pk", "member123") != null);
        assertTrue(ctx.newSessionController().getInbox().get(0).getMessage().contains("new both plan"));
    }

    @Test
    void copyPreviousAndNewSources() {
        PlanController c = ctx.newPlanController();
        c.selectAssignPlan(ahmedId);
        assertEquals(9, c.choosePlanType(TrainingPlan.WORKOUT, TrainingPlan.COPY_PREVIOUS).getPlanExercises().size());
        c.selectAssignPlan(ahmedId);
        assertTrue(c.choosePlanType(TrainingPlan.WORKOUT, TrainingPlan.NEW).getPlanExercises().isEmpty());
        assertTrue(c.choosePlanType(TrainingPlan.WORKOUT, TrainingPlan.TEMPLATE).getPlanExercises().isEmpty()); // no WORKOUT template yet
    }

    @Test
    void memberOfAnotherTrainerIsDenied2a() {
        int bilalId = ctx.getUsers().findMember("bilal@gymsync.pk").getUserId(); // Sana's member
        assertThrows(GymSyncException.class, () -> ctx.newPlanController().selectAssignPlan(bilalId));
    }

    @Test
    void incompleteOrUnsafePlanIsRejected8a() {
        PlanController c = ctx.newPlanController();
        c.selectAssignPlan(ahmedId);
        c.choosePlanType(TrainingPlan.WORKOUT, TrainingPlan.NEW);
        assertThrows(GymSyncException.class, () -> c.setFoodTargets(0, 0, 0, 0)); // no exercise
        assertThrows(GymSyncException.class, () -> c.confirmAssignment(today, today.plusWeeks(4)));

        c.choosePlanType(TrainingPlan.NUTRITION, TrainingPlan.NEW);
        assertThrows(GymSyncException.class, () -> c.setFoodTargets(900, 80, 100, 30)); // under 1,200 kcal
        assertTrue(c.setFoodTargets(1800, 120, 200, 50));
        assertThrows(GymSyncException.class, () -> c.confirmAssignment(today, today.minusDays(1)));
    }
}

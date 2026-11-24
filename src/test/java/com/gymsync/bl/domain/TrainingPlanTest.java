package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** BR-13 and BR-20. */
class TrainingPlanTest {

    private final LocalDate today = LocalDate.now();
    private final Trainer ali = new Trainer("Ali", "ali@t.pk", "0301", "trainer123", "Strength", 25, Trainer.ACTIVE);
    private final Member ahmed = new Member("Ahmed", "ahmed@t.pk", "0302", LocalDate.of(1998, 5, 1), "member123");
    private final Exercise squat = new Exercise("Squat", "STRENGTH");

    @Test
    void workoutPlanNeedsAnExercise() {
        TrainingPlan plan = ali.createPlan(ahmed, TrainingPlan.WORKOUT);
        assertFalse(plan.validate());
        plan.addPlanExercise(1, squat, 4, 8, 90);
        assertTrue(plan.validate());
    }

    @Test
    void nutritionPlanNeedsSafeTargets() {
        TrainingPlan plan = ali.createPlan(ahmed, TrainingPlan.NUTRITION);
        plan.setFoodTargets(1000, 100, 100, 30);
        assertFalse(plan.validate());
        plan.setFoodTargets(1800, 120, -1, 50);
        assertFalse(plan.validate());
        plan.setFoodTargets(1800, 120, 200, 50);
        assertTrue(plan.validate());
    }

    @Test
    void bothNeedsExerciseAndTargets() {
        TrainingPlan plan = ali.createPlan(ahmed, TrainingPlan.BOTH);
        plan.setFoodTargets(2000, 150, 200, 60);
        assertFalse(plan.validate());
        plan.addPlanExercise(1, squat, 4, 8, 90);
        assertTrue(plan.validate());
    }

    @Test
    void scheduleRejectsStartAfterEnd() {
        TrainingPlan plan = ali.createPlan(ahmed, TrainingPlan.WORKOUT);
        assertThrows(IllegalArgumentException.class, () -> plan.schedule(today.plusDays(5), today));
    }

    @Test
    void scheduledPlanBecomesCurrentOnStartDateAndArchivesOld() {
        TrainingPlan old = ali.createPlan(ahmed, TrainingPlan.WORKOUT);
        old.addPlanExercise(1, squat, 3, 10, 60);
        old.schedule(today.minusDays(30), today.plusDays(30));
        ahmed.assignPlan(old);
        assertSame(old, ahmed.getCurrentPlan());

        TrainingPlan next = ali.createPlan(ahmed, TrainingPlan.WORKOUT);
        next.copyFrom(ali.getTemplate(TrainingPlan.WORKOUT));
        next.schedule(today, today.plusDays(60));
        ahmed.assignPlan(next);

        assertSame(next, ahmed.getCurrentPlan());
        assertEquals(TrainingPlan.ARCHIVED, old.getStatus());
        assertEquals(1, next.getExercises().size());
    }
}

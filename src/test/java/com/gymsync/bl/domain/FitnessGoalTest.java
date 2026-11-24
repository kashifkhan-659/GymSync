package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** BR-10 and goal progress. */
class FitnessGoalTest {

    private final LocalDate today = LocalDate.now();

    private FitnessGoal goal(String type, double start, double target, LocalDate targetDate) {
        return new FitnessGoal(type, start, target, targetDate, today);
    }

    @Test
    void validateChecksDateValueAndDirection() {
        assertTrue(goal(FitnessGoal.WEIGHT_LOSS, 80, 75, today.plusWeeks(8)).validate());
        assertFalse(goal(FitnessGoal.WEIGHT_LOSS, 80, 75, today).validate());          // date not in future
        assertFalse(goal(FitnessGoal.WEIGHT_LOSS, 80, 85, today.plusWeeks(8)).validate()); // wrong direction
        assertFalse(goal(FitnessGoal.WEIGHT_LOSS, 80, 0, today.plusWeeks(8)).validate());  // target 0
        assertTrue(goal(FitnessGoal.MUSCLE_GAIN, 70, 72, today.plusWeeks(8)).validate());
        assertFalse(goal(FitnessGoal.MUSCLE_GAIN, 70, 68, today.plusWeeks(8)).validate());
    }

    @Test
    void isRealisticUsesWeeklyLimits() {
        assertFalse(goal(FitnessGoal.WEIGHT_LOSS, 80, 70, today.plusWeeks(2)).isRealistic()); // 5 kg/week
        assertTrue(goal(FitnessGoal.WEIGHT_LOSS, 80, 76, today.plusWeeks(8)).isRealistic());  // 0.5 kg/week
        assertFalse(goal(FitnessGoal.MUSCLE_GAIN, 70, 72, today.plusWeeks(2)).isRealistic()); // 1 kg/week
        assertTrue(goal(FitnessGoal.MUSCLE_GAIN, 70, 72, today.plusWeeks(4)).isRealistic());  // 0.5 kg/week
        assertFalse(goal(FitnessGoal.WORKOUTS_PER_WEEK, 3, 8, today.plusWeeks(4)).isRealistic());
        assertTrue(goal(FitnessGoal.WORKOUTS_PER_WEEK, 3, 5, today.plusWeeks(4)).isRealistic());
    }

    @Test
    void activatingUnrealisticGoalFlagsItForTrainer() {
        FitnessGoal unrealistic = goal(FitnessGoal.WEIGHT_LOSS, 80, 70, today.plusWeeks(2));
        unrealistic.activate();
        assertEquals(FitnessGoal.ACTIVE, unrealistic.getStatus());
        assertTrue(unrealistic.isFlaggedForTrainer());

        FitnessGoal fine = goal(FitnessGoal.WEIGHT_LOSS, 80, 76, today.plusWeeks(8));
        fine.activate();
        assertFalse(fine.isFlaggedForTrainer());
    }

    @Test
    void suggestedTargetUsesTheWeeklyLimits() {
        assertEquals(78, goal(FitnessGoal.WEIGHT_LOSS, 80, 70, today.plusWeeks(2)).getSuggestedTarget(), 0.01);
        assertEquals(71, goal(FitnessGoal.MUSCLE_GAIN, 70, 75, today.plusWeeks(2)).getSuggestedTarget(), 0.01);
        assertEquals(7, goal(FitnessGoal.WORKOUTS_PER_WEEK, 3, 9, today.plusWeeks(4)).getSuggestedTarget(), 0.01);
        assertEquals(120, goal(FitnessGoal.STRENGTH, 100, 120, today.plusWeeks(4)).getSuggestedTarget(), 0.01);
    }

    @Test
    void percentCompleteIsClampedBetweenZeroAndHundred() {
        FitnessGoal loss = goal(FitnessGoal.WEIGHT_LOSS, 80, 70, today.plusWeeks(10));
        assertEquals(50, loss.getPercentComplete(75), 0.001);
        assertEquals(0, loss.getPercentComplete(82), 0.001);
        assertEquals(100, loss.getPercentComplete(68), 0.001);

        FitnessGoal gain = goal(FitnessGoal.STRENGTH, 60, 100, today.plusWeeks(10));
        assertEquals(25, gain.getPercentComplete(70), 0.001);
    }

    @Test
    void remainingNeverNegative() {
        FitnessGoal loss = goal(FitnessGoal.WEIGHT_LOSS, 80, 70, today.plusWeeks(10));
        assertEquals(5, loss.getRemaining(75), 0.001);
        assertEquals(0, loss.getRemaining(68), 0.001);

        FitnessGoal gain = goal(FitnessGoal.MUSCLE_GAIN, 70, 75, today.plusWeeks(10));
        assertEquals(3, gain.getRemaining(72), 0.001);
    }

    @Test
    void estimateFinishDateProjectsRateSinceCreation() {
        FitnessGoal loss = new FitnessGoal(FitnessGoal.WEIGHT_LOSS, 80, 70, today.plusWeeks(10), today.minusDays(10));
        // 2 kg in 10 days = 0.2 kg/day; 8 kg left = 40 days
        assertEquals(today.plusDays(40), loss.estimateFinishDate(78));
        assertEquals(today, loss.estimateFinishDate(70));
        assertNull(loss.estimateFinishDate(80)); // no progress yet
    }
}

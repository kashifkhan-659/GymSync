package com.gymsync.bl.controller;

import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.registry.UserRegistry;

import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-02 Set Fitness Goal (SD uc02).
 */
public class GoalController {

    public static final List<String> GOAL_TYPES = List.of(FitnessGoal.WEIGHT_LOSS, FitnessGoal.MUSCLE_GAIN,
            FitnessGoal.STRENGTH, FitnessGoal.ENDURANCE, FitnessGoal.WORKOUTS_PER_WEEK);

    private final Member member;
    private FitnessGoal goal;
    private String goalType;
    private double currentValue;
    private boolean realistic;

    private final UserRegistry users;

    // addition (§11.8b): UserRegistry is needed only for save() (architecture §9)
    public GoalController(Member member, UserRegistry users) {
        this.member = member;
        this.users = users;
    }

    // SD UC-02 steps 1-2: the screen shows the goal form
    public void selectSetFitnessGoal() {
        goal = null;
    }

    // SD UC-02 steps 3-4
    public double selectGoalType(String goalType) {
        this.goalType = goalType;
        currentValue = member.getCurrentValue(goalType);
        return currentValue;
    }

    // SD UC-02 steps 5-6
    public FitnessGoal submitGoal(double targetValue, LocalDate targetDate) {
        if (goalType == null) {
            throw new GymSyncException("Choose a goal type first.");
        }
        FitnessGoal g = member.createGoal(goalType, currentValue, targetValue, targetDate);
        boolean valid = g.validate();
        if (!valid) { // break 6a
            throw new GymSyncException("Check the target. The date must be in the future, and the target must be "
                    + "below your current value for weight loss (above it otherwise). "
                    + "If your current weight shows 0, record your weight in My Progress first.");
        }
        realistic = g.isRealistic(); // opt 6b: the screen shows the warning and getSuggestedTarget()
        goal = g;
        return g;
    }

    // SD UC-02 steps 7-8
    public void confirmGoal() {
        if (goal == null) {
            throw new GymSyncException("Submit a valid goal first.");
        }
        FitnessGoal old = member.getActiveGoal(goalType);
        if (old != null) {
            old.markReplaced();
        }
        goal.activate(); // an unrealistic goal kept by the member is flagged for the trainer (6b)
        users.save(); // 8a: saved even without a trainer; the trainer sees it through the member
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) ----

    public boolean isRealistic() {
        return realistic;
    }

    public double getSuggestedTarget() {
        return goal == null ? 0 : goal.getSuggestedTarget();
    }

    public double getCurrentValue() {
        return currentValue;
    }
}

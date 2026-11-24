package com.gymsync.bl.controller;

import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.bl.domain.WorkoutLog;
import com.gymsync.bl.registry.ExerciseLibrary;
import com.gymsync.bl.registry.UserRegistry;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-03 Log Workout (SD uc03).
 */
public class WorkoutController {

    public static final String FROM_PLAN = "FROM_PLAN";
    public static final String CUSTOM = "CUSTOM";

    private final Member member;
    private WorkoutLog workoutLog;
    private TrainingPlan plan;

    private final ExerciseLibrary library;
    private final UserRegistry users;

    // addition (§11.8b): UserRegistry is needed only for save() (architecture §9)
    public WorkoutController(Member member, ExerciseLibrary library, UserRegistry users) {
        this.member = member;
        this.library = library;
        this.users = users;
    }

    // SD UC-03 steps 1-2; 3a: no plan means only Custom workout is offered (see hasPlan())
    public void selectLogWorkout() {
        plan = member.getCurrentPlan();
    }

    // SD UC-03 steps 3-4
    public List<Exercise> chooseWorkoutType(String workoutType) {
        workoutLog = member.createWorkoutLog(LocalDate.now());
        if (FROM_PLAN.equals(workoutType) && plan != null) {
            return plan.getExercises();
        }
        return library.getExercises(); // CUSTOM, or 3a: no plan
    }

    // SD UC-03 steps 5-6
    public double enterExercise(int exerciseId, int sets, int reps, double weight) {
        if (workoutLog == null) {
            throw new GymSyncException("Choose a workout type first.");
        }
        Exercise ex = library.findExercise(exerciseId);
        try {
            workoutLog.addEntry(ex, sets, reps, weight);
        } catch (IllegalArgumentException e) { // 6a (not drawn)
            throw new GymSyncException(e.getMessage());
        }
        double total = workoutLog.calculateTotalVolume();
        workoutLog.estimateCalories();
        return total;
    }

    // SD UC-03 steps 7-8
    public ProgressSummary submitWorkout(String notes) {
        if (workoutLog == null) {
            throw new GymSyncException("Choose a workout type first.");
        }
        workoutLog.setNotes(notes);
        try {
            workoutLog.complete();
        } catch (IllegalStateException e) {
            throw new GymSyncException(e.getMessage());
        }
        LocalDate today = LocalDate.now();
        ProgressSummary summary = member.buildProgressSummary(today.with(DayOfWeek.MONDAY), today);
        users.save(); // architecture §9
        return summary;
    }

    // addition (§11.8): UC-03 5a, a new exercise typed by the member
    public Exercise addCustomExercise(String name, String type) {
        if (name == null || name.isBlank()) {
            throw new GymSyncException("Type the exercise name.");
        }
        Exercise exercise = library.addCustomExercise(name.trim(), type);
        library.save();
        return exercise;
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) ----

    public boolean hasPlan() {
        return plan != null;
    }

    public double getEstimatedCalories() {
        return workoutLog == null ? 0 : workoutLog.getCaloriesBurned();
    }
}

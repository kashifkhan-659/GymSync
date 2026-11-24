package com.gymsync.bl.domain;

/**
 * One exercise on one day of a training plan. UC-06.
 */
public class PlanExercise {

    private int dayNumber;
    private int sets;
    private int reps;
    private int restSeconds;
    private final Exercise exercise;
    private final TrainingPlan plan;

    /** Used by TrainingPlan.addPlanExercise and, as the restore constructor (§11.4), by stores. Attaches itself. */
    public PlanExercise(TrainingPlan plan, int dayNumber, Exercise exercise, int sets, int reps, int restSeconds) {
        this.plan = plan;
        this.dayNumber = dayNumber;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.restSeconds = restSeconds;
        plan.attach(this);
    }

    // addition (§11.4): getters for display and persistence
    public int getDayNumber() {
        return dayNumber;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public int getRestSeconds() {
        return restSeconds;
    }
}

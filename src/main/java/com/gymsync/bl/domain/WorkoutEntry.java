package com.gymsync.bl.domain;

/**
 * One exercise inside a workout. Information Expert for its volume (BR-11). UC-03.
 */
public class WorkoutEntry {

    private int sets;
    private int reps;
    private double weight;
    private int duration;
    private double distance;
    private final Exercise exercise;
    private final WorkoutLog log;

    WorkoutEntry(WorkoutLog log, Exercise exercise, int sets, int reps, double weight) {
        this.log = log;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
    }

    // addition (§11.4): restore constructor, used only by stores
    public WorkoutEntry(WorkoutLog log, Exercise exercise, int sets, int reps, double weight, int duration,
                        double distance) {
        this(log, exercise, sets, reps, weight);
        this.duration = duration;
        this.distance = distance;
        log.attach(this);
    }

    /** BR-11: volume = sets x reps x weight. */
    public double getVolume() {
        return sets * reps * weight;
    }

    // addition (§11.4): getters for display and persistence
    public Exercise getExercise() {
        return exercise;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public double getWeight() {
        return weight;
    }

    public int getDuration() {
        return duration;
    }

    public double getDistance() {
        return distance;
    }
}

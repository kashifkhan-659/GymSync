package com.gymsync.bl.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * One workout session. Creator of WorkoutEntry; Information Expert for total volume and
 * calories (BR-11). UC-03, UC-05.
 */
public class WorkoutLog {

    public static final String DRAFT = "DRAFT";
    public static final String COMPLETE = "COMPLETE";

    private final int workoutId;
    private LocalDate date;
    private String notes;
    private double totalVolume;
    private double caloriesBurned;
    private String status = DRAFT;
    private final List<WorkoutEntry> entries = new ArrayList<>();

    WorkoutLog(LocalDate date) {
        this.workoutId = Ids.next("workout_logs");
        this.date = date;
    }

    // addition (§11.4): restore constructor, used only by stores
    public WorkoutLog(int workoutId, Member member, LocalDate date, String notes, double totalVolume,
                      double caloriesBurned, String status) {
        this.workoutId = workoutId;
        this.date = date;
        this.notes = notes;
        this.totalVolume = totalVolume;
        this.caloriesBurned = caloriesBurned;
        this.status = status;
        member.attach(this);
    }

    // addition (§11.4): used by WorkoutEntry's restore constructor
    void attach(WorkoutEntry entry) {
        entries.add(entry);
    }

    /** BR-11: sets and reps above 0, weight not negative (0 = body weight). */
    public WorkoutEntry addEntry(Exercise exercise, int sets, int reps, double weight) {
        if (sets <= 0 || reps <= 0 || weight < 0) {
            throw new IllegalArgumentException("Sets and reps must be above 0 and weight cannot be negative.");
        }
        WorkoutEntry entry = new WorkoutEntry(this, exercise, sets, reps, weight);
        entries.add(entry);
        return entry;
    }

    public double calculateTotalVolume() {
        totalVolume = entries.stream().mapToDouble(WorkoutEntry::getVolume).sum();
        return totalVolume;
    }

    /** BR-11: calories = 0.1 x total volume + 4 x total sets. */
    public double estimateCalories() {
        int totalSets = entries.stream().mapToInt(WorkoutEntry::getSets).sum();
        caloriesBurned = 0.1 * calculateTotalVolume() + 4 * totalSets;
        return caloriesBurned;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void complete() {
        if (entries.isEmpty()) {
            throw new IllegalStateException("Add at least one exercise before submitting the workout.");
        }
        estimateCalories();
        status = COMPLETE;
    }

    // addition (§11.4): getters for display and persistence
    public int getWorkoutId() {
        return workoutId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public double getTotalVolume() {
        return totalVolume;
    }

    public double getCaloriesBurned() {
        return caloriesBurned;
    }

    public String getStatus() {
        return status;
    }

    public boolean isComplete() {
        return COMPLETE.equals(status);
    }

    public List<WorkoutEntry> getEntries() {
        return List.copyOf(entries);
    }
}

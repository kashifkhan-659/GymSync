package com.gymsync.bl.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A workout and/or nutrition plan a trainer builds for a member. Creator of PlanExercise;
 * Information Expert for plan validity (BR-13) and its status (BR-20). UC-03, UC-04, UC-06.
 */
public class TrainingPlan {

    public static final String WORKOUT = "WORKOUT";
    public static final String NUTRITION = "NUTRITION";
    public static final String BOTH = "BOTH";

    public static final String NEW = "NEW";
    public static final String TEMPLATE = "TEMPLATE";
    public static final String COPY_PREVIOUS = "COPY_PREVIOUS";

    public static final String DRAFT = "DRAFT";
    public static final String SCHEDULED = "SCHEDULED";
    public static final String ACTIVE = "ACTIVE";
    public static final String ARCHIVED = "ARCHIVED";

    public static final double MIN_DAILY_CALORIES = 1200;

    private final int planId;
    private String planType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status = DRAFT;
    private double dailyCalorieTarget;
    private double proteinTarget;
    private double carbsTarget;
    private double fatTarget;
    private final Member member;
    private final List<PlanExercise> planExercises = new ArrayList<>();

    TrainingPlan(Member member, String planType) {
        this.planId = Ids.next("training_plans");
        this.member = member;
        this.planType = planType;
    }

    // addition (§11.4): restore constructor, used only by stores. Links both the trainer and the member.
    public TrainingPlan(int planId, Member member, Trainer trainer, String planType, LocalDate startDate,
                        LocalDate endDate, String status, double dailyCalorieTarget, double proteinTarget,
                        double carbsTarget, double fatTarget) {
        this.planId = planId;
        this.member = member;
        this.planType = planType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        setFoodTargets(dailyCalorieTarget, proteinTarget, carbsTarget, fatTarget);
        trainer.attach(this);
        member.assignPlan(this);
    }

    // addition (§11.4): used by PlanExercise's constructor
    void attach(PlanExercise planExercise) {
        planExercises.add(planExercise);
    }

    /** BR-19: copies exercises and food targets from a template or the member's current plan. */
    public void copyFrom(TrainingPlan source) {
        if (source == null) {
            return;
        }
        for (PlanExercise pe : source.planExercises) {
            addPlanExercise(pe.getDayNumber(), pe.getExercise(), pe.getSets(), pe.getReps(), pe.getRestSeconds());
        }
        setFoodTargets(source.dailyCalorieTarget, source.proteinTarget, source.carbsTarget, source.fatTarget);
    }

    public PlanExercise addPlanExercise(int dayNumber, Exercise exercise, int sets, int reps, int restSeconds) {
        return new PlanExercise(this, dayNumber, exercise, sets, reps, restSeconds);
    }

    public void setFoodTargets(double calories, double protein, double carbs, double fat) {
        this.dailyCalorieTarget = calories;
        this.proteinTarget = protein;
        this.carbsTarget = carbs;
        this.fatTarget = fat;
    }

    /** BR-13 */
    public boolean validate() {
        boolean hasWorkout = WORKOUT.equals(planType) || BOTH.equals(planType);
        boolean hasNutrition = NUTRITION.equals(planType) || BOTH.equals(planType);
        if (hasWorkout && planExercises.isEmpty()) {
            return false;
        }
        if (hasNutrition && (dailyCalorieTarget < MIN_DAILY_CALORIES
                || proteinTarget < 0 || carbsTarget < 0 || fatTarget < 0)) {
            return false;
        }
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }

    public void schedule(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("The start date must be on or before the end date.");
        }
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = SCHEDULED;
    }

    public void activate() {
        status = ACTIVE;
    }

    public void archive() {
        status = ARCHIVED;
    }

    /** Distinct exercises of the plan, in plan order ("From my plan", UC-03). */
    public List<Exercise> getExercises() {
        return planExercises.stream().map(PlanExercise::getExercise).distinct().toList();
    }

    public double getDailyCalorieTarget() {
        return dailyCalorieTarget;
    }

    // addition (§11.4): getters for display and persistence
    public int getPlanId() {
        return planId;
    }

    public String getPlanType() {
        return planType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getStatus() {
        return status;
    }

    public double getProteinTarget() {
        return proteinTarget;
    }

    public double getCarbsTarget() {
        return carbsTarget;
    }

    public double getFatTarget() {
        return fatTarget;
    }

    public Member getMember() {
        return member;
    }

    public List<PlanExercise> getPlanExercises() {
        return List.copyOf(planExercises);
    }
}

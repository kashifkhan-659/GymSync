package com.gymsync.bl.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A member's fitness goal. Information Expert for validation (BR-10), realism (BR-10)
 * and progress. UC-02, UC-05, UC-06, UC-07.
 */
public class FitnessGoal {

    public static final String WEIGHT_LOSS = "WEIGHT_LOSS";
    public static final String MUSCLE_GAIN = "MUSCLE_GAIN";
    public static final String STRENGTH = "STRENGTH";
    public static final String ENDURANCE = "ENDURANCE";
    public static final String WORKOUTS_PER_WEEK = "WORKOUTS_PER_WEEK";

    public static final String DRAFT = "DRAFT";
    public static final String ACTIVE = "ACTIVE";
    public static final String REPLACED = "REPLACED";

    public static final double MAX_LOSS_PER_WEEK = 1.0;
    public static final double MAX_GAIN_PER_WEEK = 0.5;
    public static final double MAX_WORKOUTS_PER_WEEK = 7;

    private final int goalId;
    private String goalType;
    private double startValue;
    private double targetValue;
    private LocalDate targetDate;
    private String status = DRAFT;
    private LocalDate createdOn;          // addition (§11.5): needed by estimateFinishDate
    private boolean flaggedForTrainer;    // addition (§11.5): UC-02 6b

    FitnessGoal(String goalType, double startValue, double targetValue, LocalDate targetDate, LocalDate createdOn) {
        this.goalId = Ids.next("fitness_goals");
        this.goalType = goalType;
        this.startValue = startValue;
        this.targetValue = targetValue;
        this.targetDate = targetDate;
        this.createdOn = createdOn;
    }

    // addition (§11.4): restore constructor, used only by stores (and the seeder for a past createdOn)
    public FitnessGoal(int goalId, Member member, String goalType, double startValue, double targetValue,
                       LocalDate targetDate, String status, LocalDate createdOn, boolean flaggedForTrainer) {
        this.goalId = goalId;
        this.goalType = goalType;
        this.startValue = startValue;
        this.targetValue = targetValue;
        this.targetDate = targetDate;
        this.status = status;
        this.createdOn = createdOn;
        this.flaggedForTrainer = flaggedForTrainer;
        member.attach(this);
    }

    public String getGoalType() {
        return goalType;
    }

    /** BR-10: target date in the future, target above 0, target in the right direction. */
    public boolean validate() {
        if (targetDate == null || !targetDate.isAfter(LocalDate.now()) || targetValue <= 0) {
            return false;
        }
        return isLoss() ? targetValue < startValue : targetValue > startValue;
    }

    /** BR-10: at most 1 kg/week loss, 0.5 kg/week gain, 7 workouts per week. */
    public boolean isRealistic() {
        double weeks = ChronoUnit.DAYS.between(createdOn, targetDate) / 7.0;
        return switch (goalType) {
            case WEIGHT_LOSS -> weeks > 0 && (startValue - targetValue) / weeks <= MAX_LOSS_PER_WEEK;
            case MUSCLE_GAIN -> weeks > 0 && (targetValue - startValue) / weeks <= MAX_GAIN_PER_WEEK;
            case WORKOUTS_PER_WEEK -> targetValue <= MAX_WORKOUTS_PER_WEEK;
            default -> true;
        };
    }

    /**
     * addition (§11.5): UC-02 6b, the safest target the BR-10 limits allow by the target date
     * (weight loss 1 kg/week, muscle gain 0.5 kg/week, at most 7 workouts per week). Other types: unchanged.
     */
    public double getSuggestedTarget() {
        double weeks = ChronoUnit.DAYS.between(createdOn, targetDate) / 7.0;
        double suggested = switch (goalType) {
            case WEIGHT_LOSS -> startValue - MAX_LOSS_PER_WEEK * weeks;
            case MUSCLE_GAIN -> startValue + MAX_GAIN_PER_WEEK * weeks;
            case WORKOUTS_PER_WEEK -> Math.min(targetValue, MAX_WORKOUTS_PER_WEEK);
            default -> targetValue;
        };
        return Math.round(suggested * 10) / 10.0;
    }

    /** Becomes ACTIVE; an unrealistic goal the member kept is flagged for the trainer (UC-02 6b). */
    public void activate() {
        status = ACTIVE;
        flaggedForTrainer = !isRealistic();
    }

    public void markReplaced() {
        status = REPLACED;
    }

    /** 0 to 100. */
    public double getPercentComplete(double currentValue) {
        if (targetValue == startValue) {
            return 100;
        }
        double percent = (currentValue - startValue) / (targetValue - startValue) * 100;
        return Math.max(0, Math.min(100, percent));
    }

    public double getRemaining(double currentValue) {
        return Math.max(0, isLoss() ? currentValue - targetValue : targetValue - currentValue);
    }

    /** Projects the progress rate since createdOn forward. Null when there is no progress yet. */
    public LocalDate estimateFinishDate(double currentValue) {
        LocalDate today = LocalDate.now();
        double remaining = getRemaining(currentValue);
        if (remaining == 0) {
            return today;
        }
        double done = isLoss() ? startValue - currentValue : currentValue - startValue;
        long daysSoFar = ChronoUnit.DAYS.between(createdOn, today);
        if (done <= 0 || daysSoFar <= 0) {
            return null;
        }
        return today.plusDays((long) Math.ceil(remaining / (done / daysSoFar)));
    }

    private boolean isLoss() {
        return WEIGHT_LOSS.equals(goalType);
    }

    // addition (§11.4): getters for display and persistence
    public int getGoalId() {
        return goalId;
    }

    public double getStartValue() {
        return startValue;
    }

    public double getTargetValue() {
        return targetValue;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public boolean isFlaggedForTrainer() {
        return flaggedForTrainer;
    }
}

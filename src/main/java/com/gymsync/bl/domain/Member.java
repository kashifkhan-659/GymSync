package com.gymsync.bl.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A gym member. Creator of Membership, FitnessGoal, BodyMeasurement, WorkoutLog, MealLog,
 * TrainerAssignment and ProgressSummary; Information Expert for its own current values (BR-9),
 * daily totals (BR-12) and current plan (BR-20). UC-01 to UC-05, UC-08, UC-09, UC-12.
 */
public class Member extends User {

    public static final String ROLE = "MEMBER";
    public static final double DEFAULT_CALORIE_TARGET = 2000;

    private LocalDate dateOfBirth;
    private final List<Membership> memberships = new ArrayList<>();
    private final List<FitnessGoal> goals = new ArrayList<>();
    private final List<BodyMeasurement> measurements = new ArrayList<>();
    private final List<WorkoutLog> workoutLogs = new ArrayList<>();
    private final List<MealLog> mealLogs = new ArrayList<>();
    private final List<TrainerAssignment> assignments = new ArrayList<>();
    private final List<TrainingPlan> plans = new ArrayList<>();
    private final List<Feedback> feedback = new ArrayList<>();

    public Member(String name, String email, String phone, LocalDate dateOfBirth, String password) {
        super(name, email, phone, password);
        this.dateOfBirth = dateOfBirth;
    }

    // addition (§11.4): restore constructor, used only by stores
    public Member(int userId, String name, String email, String phone, String passwordHash, String photoPath,
                  LocalDate dateOfBirth) {
        super(userId, name, email, phone, passwordHash, photoPath);
        this.dateOfBirth = dateOfBirth;
    }

    // addition (§11.4): used by the restore constructors of the parts
    void attach(Membership membership) {
        memberships.add(membership);
    }

    void attach(FitnessGoal goal) {
        goals.add(goal);
    }

    void attach(BodyMeasurement measurement) {
        measurements.add(measurement);
    }

    void attach(WorkoutLog log) {
        workoutLogs.add(log);
    }

    void attach(MealLog log) {
        mealLogs.add(log);
    }

    void attach(TrainerAssignment assignment) {
        assignments.add(assignment);
    }

    @Override
    public String getRole() {
        return ROLE;
    }

    /** BR-17: a member may check in only with an ACTIVE membership. */
    @Override
    public boolean canCheckIn() {
        return getActiveMembership() != null;
    }

    public Membership addMembership(MembershipPlan plan) {
        Membership membership = new Membership(this, plan);
        memberships.add(membership);
        return membership;
    }

    public Membership getActiveMembership() {
        return memberships.stream().filter(Membership::isActive).findFirst().orElse(null);
    }

    /** BR-9: the value a new goal of this type starts from. */
    public double getCurrentValue(String goalType) {
        LocalDate today = LocalDate.now();
        return switch (goalType) {
            case FitnessGoal.STRENGTH -> completedWorkoutsAfter(today.minusDays(30)).stream()
                    .flatMap(w -> w.getEntries().stream())
                    .mapToDouble(WorkoutEntry::getWeight)
                    .max().orElse(0);
            case FitnessGoal.ENDURANCE -> completedWorkoutsAfter(today.minusDays(30)).size();
            case FitnessGoal.WORKOUTS_PER_WEEK -> completedWorkoutsAfter(today.minusDays(7)).size();
            default -> latestWeight(); // WEIGHT_LOSS, MUSCLE_GAIN
        };
    }

    /** Latest body weight; of two readings on the same day, the one recorded last. 0 when none. */
    private double latestWeight() {
        BodyMeasurement latest = null;
        for (BodyMeasurement m : measurements) {
            if (latest == null || !m.getDate().isBefore(latest.getDate())) {
                latest = m;
            }
        }
        return latest == null ? 0 : latest.getWeight();
    }

    public FitnessGoal createGoal(String goalType, double startValue, double targetValue, LocalDate targetDate) {
        FitnessGoal goal = new FitnessGoal(goalType, startValue, targetValue, targetDate, LocalDate.now());
        goals.add(goal);
        return goal;
    }

    /** The most recent ACTIVE goal of any type, or null. */
    public FitnessGoal getActiveGoal() {
        return lastActiveGoal(null);
    }

    public FitnessGoal getActiveGoal(String goalType) {
        return lastActiveGoal(goalType);
    }

    private FitnessGoal lastActiveGoal(String goalType) {
        for (int i = goals.size() - 1; i >= 0; i--) {
            FitnessGoal goal = goals.get(i);
            if (FitnessGoal.ACTIVE.equals(goal.getStatus())
                    && (goalType == null || goal.getGoalType().equals(goalType))) {
                return goal;
            }
        }
        return null;
    }

    public WorkoutLog createWorkoutLog(LocalDate date) {
        WorkoutLog log = new WorkoutLog(date);
        workoutLogs.add(log);
        return log;
    }

    public MealLog createMealLog(LocalDate date, String mealType) {
        MealLog log = new MealLog(date, mealType);
        mealLogs.add(log);
        return log;
    }

    /** Up to 10 distinct foods from the newest completed meals. */
    public List<Food> getRecentFoods() {
        return mealLogs.stream()
                .filter(MealLog::isComplete)
                .sorted(Comparator.comparing(MealLog::getDate).reversed())
                .flatMap(m -> m.getItems().stream())
                .map(MealItem::getFood)
                .distinct()
                .limit(10)
                .toList();
    }

    public NutritionInfo getDailyTotals(LocalDate date) {
        return mealLogs.stream()
                .filter(m -> m.isComplete() && m.getDate().equals(date))
                .map(MealLog::calculateTotals)
                .reduce(new NutritionInfo(0, 0, 0, 0), NutritionInfo::add);
    }

    /** BR-12: the active plan's target, else 2,000 kcal. */
    public double getCalorieTarget() {
        TrainingPlan plan = getCurrentPlan();
        return plan != null && plan.getDailyCalorieTarget() > 0 ? plan.getDailyCalorieTarget() : DEFAULT_CALORIE_TARGET;
    }

    public ProgressSummary buildProgressSummary(LocalDate startDate, LocalDate endDate) {
        ProgressSummary summary = new ProgressSummary(startDate, endDate,
                workoutLogs.stream().filter(w -> w.isComplete() && inRange(w.getDate(), startDate, endDate)).toList(),
                mealLogs.stream().filter(m -> m.isComplete() && inRange(m.getDate(), startDate, endDate)).toList(),
                measurements.stream().filter(b -> inRange(b.getDate(), startDate, endDate)).toList());
        summary.calculate();
        return summary;
    }

    /**
     * BR-20: returns the ACTIVE plan. If a SCHEDULED plan's start date has arrived, it is activated
     * first and older plans are archived (checked when asked, no background jobs).
     */
    public TrainingPlan getCurrentPlan() {
        LocalDate today = LocalDate.now();
        TrainingPlan due = null;
        for (TrainingPlan plan : plans) {
            if (isDue(plan, today) && (due == null || plan.getStartDate().isAfter(due.getStartDate()))) {
                due = plan;
            }
        }
        if (due != null) {
            for (TrainingPlan plan : plans) {
                if (plan != due && (TrainingPlan.ACTIVE.equals(plan.getStatus()) || isDue(plan, today))) {
                    plan.archive();
                }
            }
            due.activate();
        }
        return plans.stream().filter(p -> TrainingPlan.ACTIVE.equals(p.getStatus())).findFirst().orElse(null);
    }

    private static boolean isDue(TrainingPlan plan, LocalDate today) {
        return TrainingPlan.SCHEDULED.equals(plan.getStatus()) && !plan.getStartDate().isAfter(today);
    }

    public void assignPlan(TrainingPlan plan) {
        plans.add(plan);
    }

    public Trainer getCurrentTrainer() {
        return assignments.stream()
                .filter(TrainerAssignment::isActive)
                .map(TrainerAssignment::getTrainer)
                .reduce((first, second) -> second)
                .orElse(null);
    }

    /** Closes the current assignment today (SD uc08b) and links the new one on both sides. */
    public TrainerAssignment assignTrainer(Trainer trainer, LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        assignments.stream().filter(TrainerAssignment::isActive).forEach(a -> a.close(today));
        TrainerAssignment assignment = new TrainerAssignment(this, trainer, startDate, endDate);
        assignments.add(assignment);
        trainer.addAssignment(assignment);
        return assignment;
    }

    public void addFeedback(Feedback feedback) {
        this.feedback.add(feedback);
    }

    // addition (§11.6)
    public BodyMeasurement addMeasurement(LocalDate date, double weight) {
        BodyMeasurement measurement = new BodyMeasurement(date, weight);
        measurements.add(measurement);
        return measurement;
    }

    // addition (§11.6): read-only lists
    public List<TrainingPlan> getPlans() {
        return List.copyOf(plans);
    }

    public List<Feedback> getFeedback() {
        return List.copyOf(feedback);
    }

    public List<WorkoutLog> getWorkoutLogs() {
        return List.copyOf(workoutLogs);
    }

    public List<MealLog> getMealLogs() {
        return List.copyOf(mealLogs);
    }

    public List<BodyMeasurement> getMeasurements() {
        return List.copyOf(measurements);
    }

    public List<FitnessGoal> getGoals() {
        return List.copyOf(goals);
    }

    public List<Membership> getMemberships() {
        return List.copyOf(memberships);
    }

    // addition (§11.4): getters for display and persistence
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public List<TrainerAssignment> getAssignments() {
        return List.copyOf(assignments);
    }

    private List<WorkoutLog> completedWorkoutsAfter(LocalDate after) {
        return workoutLogs.stream().filter(w -> w.isComplete() && w.getDate().isAfter(after)).toList();
    }

    private static boolean inRange(LocalDate date, LocalDate start, LocalDate end) {
        return !date.isBefore(start) && !date.isAfter(end);
    }
}

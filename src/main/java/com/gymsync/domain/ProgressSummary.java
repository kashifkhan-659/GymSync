package com.gymsync.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Totals of a member's activity over a date range. Created by Member; Information Expert for the
 * progress figures. UC-03 (weekly summary), UC-05, UC-07.
 */
public class ProgressSummary {

    public static final String WORKOUTS = "WORKOUTS";
    public static final String VOLUME = "VOLUME";
    public static final String CALORIES = "CALORIES";
    public static final String WEIGHT = "WEIGHT";
    public static final String VISITS = "VISITS";

    private LocalDate startDate;
    private LocalDate endDate;
    private double workoutsPerWeek;
    private double trainingVolume;
    private double avgDailyCalories;
    private double weightTrend;
    private int visitCount;
    private final List<WorkoutLog> workoutLogs;
    private final List<MealLog> mealLogs;
    private final List<BodyMeasurement> measurements;

    ProgressSummary(LocalDate startDate, LocalDate endDate, List<WorkoutLog> workoutLogs,
                    List<MealLog> mealLogs, List<BodyMeasurement> measurements) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.workoutLogs = List.copyOf(workoutLogs);
        this.mealLogs = List.copyOf(mealLogs);
        this.measurements = measurements.stream().sorted(Comparator.comparing(BodyMeasurement::getDate)).toList();
    }

    public void calculate() {
        double weeks = Math.max(1, (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7.0);
        workoutsPerWeek = workoutLogs.size() / weeks;
        trainingVolume = workoutLogs.stream().mapToDouble(WorkoutLog::getTotalVolume).sum();
        avgDailyCalories = caloriesPerDay().values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        weightTrend = measurements.isEmpty() ? 0
                : measurements.get(measurements.size() - 1).getWeight() - measurements.get(0).getWeight();
    }

    public void setVisitCount(int count) {
        this.visitCount = count;
    }

    /** One line per record behind the chart the user clicked (UC-05 step 9). */
    public List<String> getDetailedRecords(String chartId) {
        return switch (chartId) {
            case WORKOUTS -> workoutLogs.stream()
                    .map(w -> w.getDate() + "  " + w.getEntries().size() + " exercises").toList();
            case VOLUME -> workoutLogs.stream()
                    .map(w -> w.getDate() + "  " + Math.round(w.getTotalVolume()) + " kg volume").toList();
            case CALORIES -> caloriesPerDay().entrySet().stream()
                    .map(e -> e.getKey() + "  " + Math.round(e.getValue()) + " kcal").toList();
            case WEIGHT -> measurements.stream()
                    .map(m -> m.getDate() + "  " + m.getWeight() + " kg").toList();
            case VISITS -> List.of(visitCount + " visits from " + startDate + " to " + endDate);
            default -> List.of();
        };
    }

    private Map<LocalDate, Double> caloriesPerDay() {
        return mealLogs.stream().collect(Collectors.groupingBy(MealLog::getDate, TreeMap::new,
                Collectors.summingDouble(m -> m.calculateTotals().getCalories())));
    }

    // addition (§11.4): getters for display
    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public double getWorkoutsPerWeek() {
        return workoutsPerWeek;
    }

    public double getTrainingVolume() {
        return trainingVolume;
    }

    public double getAvgDailyCalories() {
        return avgDailyCalories;
    }

    public double getWeightTrend() {
        return weightTrend;
    }

    public int getVisitCount() {
        return visitCount;
    }
}

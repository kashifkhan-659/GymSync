package com.gymsync.bl.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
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

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MM-dd");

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

    /**
     * addition (§11.7): bars for one chart, in date order. Workouts and volume per week (label = the
     * week's Monday), calories per day, weight per reading, visits as one bar.
     */
    public Map<String, Double> getChartData(String chartId) {
        Map<LocalDate, Double> byDate = switch (chartId) {
            case WORKOUTS -> workoutLogs.stream().collect(Collectors.groupingBy(w -> weekOf(w.getDate()),
                    TreeMap::new, Collectors.summingDouble(w -> 1)));
            case VOLUME -> workoutLogs.stream().collect(Collectors.groupingBy(w -> weekOf(w.getDate()),
                    TreeMap::new, Collectors.summingDouble(WorkoutLog::getTotalVolume)));
            case CALORIES -> caloriesPerDay();
            case WEIGHT -> measurements.stream().collect(Collectors.toMap(BodyMeasurement::getDate,
                    BodyMeasurement::getWeight, (a, b) -> b, TreeMap::new));
            default -> new TreeMap<>();
        };
        Map<String, Double> bars = new LinkedHashMap<>();
        byDate.forEach((date, value) -> bars.put(date.format(LABEL), value));
        if (VISITS.equals(chartId)) {
            bars.put("Visits", (double) visitCount);
        }
        return bars;
    }

    private static LocalDate weekOf(LocalDate date) {
        return date.with(DayOfWeek.MONDAY);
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

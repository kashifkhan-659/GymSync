package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** ProgressSummary.calculate, getChartData, getDetailedRecords. */
class ProgressSummaryTest {

    private final LocalDate monday = LocalDate.of(2026, 11, 2);
    private final Exercise squat = new Exercise("Squat", "STRENGTH");
    private final Food roti = new Food("Roti", "1 piece", 120, 3, 25, 1);

    @Test
    void totalsAndChartsOverTwoWeeks() {
        Member m = new Member("M", "m@t.pk", "0300", LocalDate.of(2000, 1, 1), "member123");
        for (LocalDate day : List.of(monday, monday.plusDays(2), monday.plusDays(7))) {
            WorkoutLog w = m.createWorkoutLog(day);
            w.addEntry(squat, 2, 10, 50); // 1000 each
            w.complete();
        }
        MealLog meal = m.createMealLog(monday, MealLog.LUNCH);
        meal.addItem(roti, 5); // 600 kcal
        meal.complete();
        m.addMeasurement(monday, 80);
        m.addMeasurement(monday.plusDays(7), 79);

        ProgressSummary s = m.buildProgressSummary(monday, monday.plusDays(13)); // exactly 2 weeks
        s.setVisitCount(4);
        assertEquals(1.5, s.getWorkoutsPerWeek(), 0.001);
        assertEquals(3000, s.getTrainingVolume(), 0.001);
        assertEquals(600, s.getAvgDailyCalories(), 0.001);
        assertEquals(-1, s.getWeightTrend(), 0.001);

        assertEquals(Map.of("11-02", 2.0, "11-09", 1.0), s.getChartData(ProgressSummary.WORKOUTS));
        assertEquals(Map.of("11-02", 2000.0, "11-09", 1000.0), s.getChartData(ProgressSummary.VOLUME));
        assertEquals(Map.of("Visits", 4.0), s.getChartData(ProgressSummary.VISITS));
        assertEquals(2, s.getDetailedRecords(ProgressSummary.WEIGHT).size());
        assertEquals(List.of("4 visits from 2026-11-02 to 2026-11-15"), s.getDetailedRecords(ProgressSummary.VISITS));
    }
}

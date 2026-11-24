package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** BR-11. */
class WorkoutLogTest {

    private final Exercise bench = new Exercise("Bench Press", "STRENGTH");
    private final Exercise pushUp = new Exercise("Push-up", "STRENGTH");

    @Test
    void entryVolumeIsSetsTimesRepsTimesWeight() {
        WorkoutLog log = new WorkoutLog(LocalDate.now());
        assertEquals(1500, log.addEntry(bench, 3, 10, 50).getVolume(), 0.001);
        assertEquals(0, log.addEntry(pushUp, 3, 15, 0).getVolume(), 0.001);
    }

    @Test
    void totalsAndCalories() {
        WorkoutLog log = new WorkoutLog(LocalDate.now());
        log.addEntry(bench, 3, 10, 50); // 1500
        log.addEntry(pushUp, 4, 8, 0);  // 0

        assertEquals(1500, log.calculateTotalVolume(), 0.001);
        assertEquals(0.1 * 1500 + 4 * 7, log.estimateCalories(), 0.001); // 178

        log.setNotes("felt strong");
        log.complete();
        assertTrue(log.isComplete());
        assertEquals(178, log.getCaloriesBurned(), 0.001);
    }

    @Test
    void rejectsBadValuesAndEmptyWorkout() {
        WorkoutLog log = new WorkoutLog(LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> log.addEntry(bench, 0, 10, 50));
        assertThrows(IllegalArgumentException.class, () -> log.addEntry(bench, 3, 10, -5));
        assertThrows(IllegalStateException.class, log::complete);
    }
}

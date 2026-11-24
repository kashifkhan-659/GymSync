package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.bl.domain.WorkoutLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UC-03 main scenario, 3a, 5a and 6a, in SSD order. */
class WorkoutFlowTest {

    @TempDir
    Path dir;

    @Test
    void logWorkoutFromPlan() {
        String db = dir.resolve("uc03.db").toString();
        AppContext ctx = new AppContext(db);
        ctx.newSessionController().login("ahmed@gymsync.pk", "member123");

        WorkoutController c = ctx.newWorkoutController();
        c.selectLogWorkout();
        assertTrue(c.hasPlan());
        List<Exercise> exercises = c.chooseWorkoutType(WorkoutController.FROM_PLAN);
        assertEquals(9, exercises.size());

        assertEquals(1500, c.enterExercise(exercises.get(0).getExerciseId(), 3, 10, 50), 0.001);
        assertEquals(3100, c.enterExercise(exercises.get(1).getExerciseId(), 4, 8, 50), 0.001);
        assertEquals(0.1 * 3100 + 4 * 7, c.getEstimatedCalories(), 0.001);
        assertThrows(GymSyncException.class, () -> c.enterExercise(exercises.get(0).getExerciseId(), -1, 10, 50)); // 6a

        ProgressSummary week = c.submitWorkout("Felt good");
        assertTrue(week.getTrainingVolume() >= 3100);

        Member ahmed = new AppContext(db).getUsers().findMember("ahmed@gymsync.pk");
        WorkoutLog saved = ahmed.getWorkoutLogs().stream().filter(w -> w.getDate().equals(LocalDate.now()))
                .findFirst().orElseThrow();
        assertEquals("Felt good", saved.getNotes());
        assertEquals(2, saved.getEntries().size());
    }

    @Test
    void noPlanMeansCustomWorkoutFromTheLibrary3aAnd5a() {
        AppContext ctx = new AppContext(dir.resolve("uc03b.db").toString());
        ctx.newSessionController().login("bilal@gymsync.pk", "member123");
        WorkoutController c = ctx.newWorkoutController();
        c.selectLogWorkout();
        assertFalse(c.hasPlan());
        assertEquals(20, c.chooseWorkoutType(WorkoutController.FROM_PLAN).size()); // falls back to the library

        Exercise swing = c.addCustomExercise("Kettlebell Swing", "STRENGTH");
        c.enterExercise(swing.getExerciseId(), 3, 15, 16);
        assertThrows(GymSyncException.class, () -> ctx.newWorkoutController().submitWorkout("no type chosen"));
        assertNotNull(c.submitWorkout(""));
    }
}

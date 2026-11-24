package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.ProgressSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** UC-05 main scenario and 6a, in SSD order; plus recordWeight. */
class ProgressFlowTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();

    @Test
    void totalsChartsAndGoalProgress() {
        String db = dir.resolve("uc05.db").toString();
        AppContext ctx = new AppContext(db);
        ctx.newSessionController().login("ahmed@gymsync.pk", "member123");

        ProgressController c = ctx.newProgressController();
        c.selectMyProgress();
        ProgressSummary s = c.selectDateRange(today.minusDays(ProgressController.DEFAULT_DAYS), today);
        assertTrue(s.getWorkoutsPerWeek() > 2);
        assertTrue(s.getTrainingVolume() > 0);
        assertTrue(s.getAvgDailyCalories() > 1000);
        assertTrue(s.getWeightTrend() < 0);
        assertEquals(ctx.getAttendance().countVisits(c.getMember(), today.minusDays(30), today), s.getVisitCount());
        assertFalse(s.getChartData(ProgressSummary.WORKOUTS).isEmpty());

        double percent = c.viewGoalProgress(); // 88 -> 80, now 85
        assertEquals(37.5, percent, 0.01);
        assertEquals(5, c.getRemaining(), 0.01);
        assertNotNull(c.getExpectedFinishDate());
        assertEquals(FitnessGoal.WEIGHT_LOSS, c.getGoal().getGoalType());

        assertFalse(c.selectChart(ProgressSummary.WEIGHT).isEmpty());
        assertThrows(GymSyncException.class, () -> c.selectDateRange(today, today.minusDays(1)));

        c.recordWeight(84);
        assertEquals(84, new AppContext(db).getUsers().findMember("ahmed@gymsync.pk").getCurrentValue(FitnessGoal.WEIGHT_LOSS));
    }

    @Test
    void noActiveGoalShowsTotalsOnly6a() {
        AppContext ctx = new AppContext(dir.resolve("uc05b.db").toString());
        ctx.newSessionController().login("bilal@gymsync.pk", "member123");
        ProgressController c = ctx.newProgressController();
        c.selectDateRange(today.minusDays(30), today);
        assertEquals(0, c.viewGoalProgress());
        assertNull(c.getGoal());
    }
}

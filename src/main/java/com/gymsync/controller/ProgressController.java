package com.gymsync.controller;

import com.gymsync.domain.FitnessGoal;
import com.gymsync.domain.Member;
import com.gymsync.domain.ProgressSummary;
import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.UserRegistry;

import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-05 View Member Progress (SD uc05). The trainer view (1a) comes in Phase 5.
 */
public class ProgressController {

    public static final int DEFAULT_DAYS = 30;

    private Member member;
    private ProgressSummary summary;
    private FitnessGoal goal;
    private double remaining;
    private LocalDate expectedFinishDate;

    private final AttendanceRegistry attendance;
    private final UserRegistry users;

    // addition (§5.4): UserRegistry is needed only for recordWeight's save()
    public ProgressController(Member member, AttendanceRegistry attendance, UserRegistry users) {
        this.member = member;
        this.attendance = attendance;
        this.users = users;
    }

    // SD UC-05 steps 1-2: the screen preselects the last DEFAULT_DAYS days
    public void selectMyProgress() {
        summary = null;
    }

    // SD UC-05 steps 3-4
    public ProgressSummary selectDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new GymSyncException("The end date must be on or after the start date.");
        }
        ProgressSummary s = member.buildProgressSummary(startDate, endDate);
        int visits = attendance.countVisits(member, startDate, endDate);
        s.setVisitCount(visits);
        s.calculate();
        summary = s;
        return s;
    }

    // SD UC-05 steps 5-6: percent complete; remaining and finish date via getters. 6a: no goal -> 0 and getGoal() null
    public double viewGoalProgress() {
        FitnessGoal g = member.getActiveGoal();
        goal = g;
        if (g == null) {
            remaining = 0;
            expectedFinishDate = null;
            return 0;
        }
        String type = g.getGoalType();
        double current = member.getCurrentValue(type);
        double percent = g.getPercentComplete(current);
        remaining = g.getRemaining(current);
        expectedFinishDate = g.estimateFinishDate(current);
        return percent;
    }

    // SD UC-05 steps 7-8
    public List<String> selectChart(String chartId) {
        if (summary == null) {
            throw new GymSyncException("Choose a date range first.");
        }
        return summary.getDetailedRecords(chartId);
    }

    // addition (§11.8): records today's body weight (weight goals need it)
    public void recordWeight(double weight) {
        if (weight <= 0) {
            throw new GymSyncException("Enter your weight in kg, for example 72.5.");
        }
        member.addMeasurement(LocalDate.now(), weight);
        users.save();
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) ----

    public FitnessGoal getGoal() {
        return goal;
    }

    public double getRemaining() {
        return remaining;
    }

    public LocalDate getExpectedFinishDate() {
        return expectedFinishDate;
    }

    public Member getMember() {
        return member;
    }
}

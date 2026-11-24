package com.gymsync.bl.controller;

import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-05 View Member Progress (SD uc05), for the member and, through
 * selectMemberProgress, for the trainer (1a).
 */
public class ProgressController {

    public static final int DEFAULT_DAYS = 30;

    private Member member;
    private ProgressSummary summary;
    private FitnessGoal goal;
    private double remaining;
    private LocalDate expectedFinishDate;
    private final Trainer trainer; // addition (§11.8): UC-05 1a; null in the member's own view

    private final AttendanceRegistry attendance;
    private final UserRegistry users;

    /** Member view: member set, trainer null. Trainer view (1a): member null until selectMemberProgress. */
    // addition (§11.8b): UserRegistry is needed only for recordWeight's save()
    public ProgressController(Member member, Trainer trainer, AttendanceRegistry attendance, UserRegistry users) {
        this.member = member;
        this.trainer = trainer;
        this.attendance = attendance;
        this.users = users;
    }

    // addition (§11.8): UC-05 1a, the trainer picks one of the assigned members; others are denied
    public void selectMemberProgress(int memberId) {
        Member m = trainer == null ? null : trainer.findAssignedMember(memberId);
        if (m == null) {
            throw new GymSyncException("Access denied: this member is not assigned to you.");
        }
        member = m;
        summary = null;
    }

    // addition (§11.8): the trainer's member list for 1a
    public List<Member> getAssignedMembers() {
        return trainer == null ? List.of() : trainer.getAssignedMembers();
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
        if (trainer != null) {
            throw new GymSyncException("Only the member can record their own weight.");
        }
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

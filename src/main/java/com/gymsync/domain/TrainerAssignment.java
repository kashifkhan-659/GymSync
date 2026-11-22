package com.gymsync.domain;

import java.time.LocalDate;

/**
 * Links a member to a trainer for a period. Both sides keep a reference (set by Member.assignTrainer).
 * The end date is exclusive; null means open-ended. UC-05, UC-06, UC-07, UC-08.
 */
public class TrainerAssignment {

    private final int assignmentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private final Member member;
    private final Trainer trainer;

    TrainerAssignment(Member member, Trainer trainer, LocalDate startDate, LocalDate endDate) {
        this.assignmentId = Ids.next("trainer_assignments");
        this.member = member;
        this.trainer = trainer;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void close(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !startDate.isAfter(today) && (endDate == null || today.isBefore(endDate));
    }

    // addition (§11.4): getters for display and persistence
    public int getAssignmentId() {
        return assignmentId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }

    public Member getMember() {
        return member;
    }

    public Trainer getTrainer() {
        return trainer;
    }
}

package com.gymsync.bl.domain;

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

    // addition (§11.4): restore constructor, used only by stores. Links both sides.
    public TrainerAssignment(int assignmentId, Member member, Trainer trainer, LocalDate startDate,
                             LocalDate endDate, String reason) {
        this.assignmentId = assignmentId;
        this.member = member;
        this.trainer = trainer;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        member.attach(this);
        trainer.addAssignment(this);
    }

    // addition (§11.5): UC-08 6a, why a substitute trainer was chosen
    public void setReason(String reason) {
        this.reason = reason;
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

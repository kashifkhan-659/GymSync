package com.gymsync.bl.controller;

import com.gymsync.bl.domain.Feedback;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * GRASP Controller for UC-07 Send Feedback (SD uc07).
 */
public class FeedbackController {

    public static final List<String> TOPICS = List.of(Feedback.WORKOUT, Feedback.MEALS, Feedback.OVERALL);
    public static final List<String> TYPES = List.of(Feedback.PRAISE, Feedback.CORRECTION, Feedback.SUGGESTION);

    /** Step 6: ready-made messages per feedback type. */
    private static final Map<String, List<String>> READY_MADE = Map.of(
            Feedback.PRAISE, List.of("Great work this week, keep it up!",
                    "You hit every session. Well done.", "Your numbers are going up nicely."),
            Feedback.CORRECTION, List.of("Slow down on the lowering part of each rep.",
                    "Your meals are missing protein; add eggs, chicken or daal.",
                    "Please do not skip the warm-up."),
            Feedback.SUGGESTION, List.of("Try adding one more cardio session this week.",
                    "Drink more water on training days.", "Add 2.5 kg to your main lifts next week."));

    private final Trainer trainer;
    private Member member;
    private Feedback feedback;
    private FitnessGoal goal;

    private final INotificationService notifier;
    private final UserRegistry users;

    // addition (§11.8b): UserRegistry is needed only for save() (architecture §9)
    public FeedbackController(Trainer trainer, INotificationService notifier, UserRegistry users) {
        this.trainer = trainer;
        this.notifier = notifier;
        this.users = users;
    }

    // SD UC-07 steps 1-2
    public List<Member> selectSendFeedback() {
        List<Member> members = trainer.getAssignedMembers();
        if (members.isEmpty()) { // break 2a
            throw new GymSyncException("You have no assigned members yet, so there is nobody to send feedback to.");
        }
        return members;
    }

    // SD UC-07 steps 3-4: returns the recent activity; the goal via getGoal()
    public ProgressSummary selectMember(int memberId) {
        Member m = trainer.findAssignedMember(memberId);
        if (m == null) {
            throw new GymSyncException("Access denied: this member is not assigned to you.");
        }
        member = m;
        feedback = null;
        LocalDate today = LocalDate.now();
        ProgressSummary activity = m.buildProgressSummary(today.minusDays(7), today);
        goal = m.getActiveGoal();
        return activity;
    }

    // SD UC-07 steps 5-6
    public void chooseFeedbackTopic(String topic, String feedbackType) {
        if (member == null) {
            throw new GymSyncException("Choose a member first.");
        }
        feedback = trainer.createFeedback(member, topic, feedbackType);
    }

    // SD UC-07 steps 7-9
    public LocalDateTime submitFeedback(String message) {
        if (feedback == null) {
            throw new GymSyncException("Choose the topic and type first.");
        }
        feedback.setMessage(message);
        boolean valid = feedback.validate();
        if (!valid) { // break 8a
            throw new GymSyncException("Write a message of 1 to " + Feedback.MAX_LENGTH + " characters.");
        }
        member.addFeedback(feedback);
        notifier.notify(member, trainer.getName() + " sent you feedback (" + feedback.getTopic().toLowerCase()
                + ", " + feedback.getFeedbackType().toLowerCase() + "): " + message);
        feedback.markSent();
        users.save(); // architecture §9
        return feedback.getSentTime();
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) ----

    public FitnessGoal getGoal() {
        return goal;
    }

    public List<String> getReadyMadeMessages() {
        return feedback == null ? List.of() : READY_MADE.getOrDefault(feedback.getFeedbackType(), List.of());
    }
}

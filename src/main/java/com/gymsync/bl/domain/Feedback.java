package com.gymsync.bl.domain;

import java.time.LocalDateTime;

/**
 * A trainer's message to a member. Created by Trainer; Information Expert for its own
 * validity (BR-14). UC-07.
 */
public class Feedback {

    public static final String WORKOUT = "WORKOUT";
    public static final String MEALS = "MEALS";
    public static final String OVERALL = "OVERALL";

    public static final String PRAISE = "PRAISE";
    public static final String CORRECTION = "CORRECTION";
    public static final String SUGGESTION = "SUGGESTION";

    public static final int MAX_LENGTH = 1000;

    private final int feedbackId;
    private String topic;
    private String feedbackType;
    private String message;
    private LocalDateTime sentTime;
    private String reply;
    private final Member member;

    Feedback(Member member, String topic, String feedbackType) {
        this.feedbackId = Ids.next("feedback");
        this.member = member;
        this.topic = topic;
        this.feedbackType = feedbackType;
    }

    // addition (§11.4): restore constructor, used only by stores. Links both the trainer and the member.
    public Feedback(int feedbackId, Member member, Trainer trainer, String topic, String feedbackType,
                    String message, LocalDateTime sentTime, String reply) {
        this.feedbackId = feedbackId;
        this.member = member;
        this.topic = topic;
        this.feedbackType = feedbackType;
        this.message = message;
        this.sentTime = sentTime;
        this.reply = reply;
        trainer.attach(this);
        member.addFeedback(this);
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /** BR-14: 1 to 1000 characters, not blank. */
    public boolean validate() {
        return message != null && !message.isBlank() && message.length() <= MAX_LENGTH;
    }

    public void markSent() {
        sentTime = LocalDateTime.now();
    }

    public void addReply(String text) {
        reply = text;
    }

    // addition (§11.4): getters for display and persistence
    public int getFeedbackId() {
        return feedbackId;
    }

    public String getTopic() {
        return topic;
    }

    public String getFeedbackType() {
        return feedbackType;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }

    public String getReply() {
        return reply;
    }

    public Member getMember() {
        return member;
    }
}

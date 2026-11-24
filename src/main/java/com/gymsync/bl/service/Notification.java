package com.gymsync.bl.service;

import com.gymsync.bl.domain.Ids;
import com.gymsync.bl.domain.User;

import java.time.LocalDateTime;

/**
 * One message to a user, shown in the in-app inbox. Created by NotificationAdapter.
 */
public class Notification {

    public static final String PENDING = "PENDING";
    public static final String SENT = "SENT";
    public static final String FAILED = "FAILED";

    private final int notificationId;
    private String message;
    private String channel;
    private LocalDateTime sentTime;
    private String status = PENDING;
    private boolean read; // addition (§11.9): unread messages are shown in bold in the inbox
    private final User recipient;

    Notification(User recipient, String message, String channel) {
        this.notificationId = Ids.next("notifications");
        this.recipient = recipient;
        this.message = message;
        this.channel = channel;
        this.sentTime = LocalDateTime.now();
    }

    // addition (§11.4): restore constructor, used only by NotificationStore
    public Notification(int notificationId, User recipient, String message, String channel, LocalDateTime sentTime,
                        String status, boolean read) {
        this.notificationId = notificationId;
        this.recipient = recipient;
        this.message = message;
        this.channel = channel;
        this.sentTime = sentTime;
        this.status = status;
        this.read = read;
    }

    // addition (§11.9): the receiver opened the message in the inbox
    public void markRead() {
        read = true;
    }

    // addition (§11.9)
    public boolean isRead() {
        return read;
    }

    public void markSent() {
        sentTime = LocalDateTime.now();
        status = SENT;
    }

    public void markFailed() {
        status = FAILED;
    }

    // addition (§11.4): getters for display and persistence
    public int getNotificationId() {
        return notificationId;
    }

    public String getMessage() {
        return message;
    }

    public String getChannel() {
        return channel;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }

    public String getStatus() {
        return status;
    }

    public User getRecipient() {
        return recipient;
    }
}

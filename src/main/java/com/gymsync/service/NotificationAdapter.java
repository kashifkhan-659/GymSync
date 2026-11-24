package com.gymsync.service;

import com.gymsync.domain.User;
import com.gymsync.persistence.NotificationStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Simulated Notification Service (Adapter). Every message is kept and shown in the in-app inbox.
 * Offline (Demo menu): the message is kept as FAILED and retried at the next start-up (the
 * "tries again later" extensions).
 */
public class NotificationAdapter implements INotificationService {

    public static final String IN_APP = "IN_APP";

    private String channel = IN_APP;
    private final List<Notification> notifications = new ArrayList<>();
    private boolean online = true;
    private final NotificationStore store;
    private final IntFunction<User> findUser;

    // addition (§11.9): store + user lookup (UserRegistry loads first)
    public NotificationAdapter(NotificationStore store, IntFunction<User> findUser) {
        this.store = store;
        this.findUser = findUser;
    }

    @Override
    public boolean notify(User user, String message) {
        Notification notification = new Notification(user, message, channel);
        notifications.add(notification);
        if (online) {
            send(user.getEmail(), message);
            notification.markSent();
        } else {
            notification.markFailed();
        }
        save();
        return online;
    }

    // ---- addition (§11.9) ----

    // addition (§11.9): Demo toggle; back online, the messages that failed meanwhile are sent now
    public void setOnline(boolean online) {
        this.online = online;
        if (online) {
            retryFailed();
        }
    }

    // addition (§11.9): the Demo menu shows the real state; always true at start-up (not saved)
    public boolean isOnline() {
        return online;
    }

    // addition (§11.9): the inbox marks a message read when it is opened
    public void markRead(Notification notification) {
        if (!notification.isRead()) {
            notification.markRead();
            save();
        }
    }

    public void load() {
        notifications.clear();
        notifications.addAll(store.loadAll(findUser));
    }

    public void save() {
        store.saveAll(notifications);
    }

    /** Newest first; messages with the same clock time keep creation order (newer id first). */
    public List<Notification> getNotificationsFor(User user) {
        return notifications.stream()
                .filter(n -> n.getRecipient().getUserId() == user.getUserId())
                .sorted(Comparator.comparing(Notification::getSentTime)
                        .thenComparing(Notification::getNotificationId).reversed())
                .toList();
    }

    /** Sends every FAILED message again while online. Runs at start-up. */
    public void retryFailed() {
        if (!online) {
            return;
        }
        List<Notification> failed = notifications.stream().filter(n -> Notification.FAILED.equals(n.getStatus())).toList();
        for (Notification n : failed) {
            send(n.getRecipient().getEmail(), n.getMessage());
            n.markSent();
        }
        if (!failed.isEmpty()) {
            save();
        }
    }

    private void send(String contact, String message) {
        System.out.printf("[Notify %s] %s: %s%n", channel, contact, message);
    }
}

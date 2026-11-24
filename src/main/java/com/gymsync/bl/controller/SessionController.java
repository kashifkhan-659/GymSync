package com.gymsync.bl.controller;

import com.gymsync.app.Session;
import com.gymsync.bl.domain.User;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.Notification;
import com.gymsync.bl.service.NotificationAdapter;
import com.gymsync.bl.service.PaymentGatewayAdapter;

import java.util.List;

/**
 * addition (§11.2): login, logout, inbox and the Demo menu toggles. Not a use-case controller, so it
 * is the one controller allowed to hold the two adapter classes (architecture §2).
 */
public class SessionController {

    private final UserRegistry users;
    private final Session session;
    private final PaymentGatewayAdapter paymentGateway;
    private final NotificationAdapter notifier;

    public SessionController(UserRegistry users, Session session, PaymentGatewayAdapter paymentGateway,
                             NotificationAdapter notifier) {
        this.users = users;
        this.session = session;
        this.paymentGateway = paymentGateway;
        this.notifier = notifier;
    }

    public User login(String email, String password) {
        User user = users.findByEmail(email);
        if (user == null || !user.checkPassword(password)) {
            throw new GymSyncException("Wrong email or password. Check both and try again.");
        }
        session.start(user);
        notifier.retryFailed(); // messages that failed earlier are delivered before the inbox is opened
        return user;
    }

    public void logout() {
        session.end();
    }

    /** The logged-in user, or null (e.g. after UC-01 registration logs the new member in). */
    public User getCurrentUser() {
        return session.getUser();
    }

    public List<Notification> getInbox() {
        User user = session.getUser();
        return user == null ? List.of() : notifier.getNotificationsFor(user);
    }

    // addition (§11.2): Demo menu toggle
    public void setPaymentGatewayOnline(boolean online) {
        paymentGateway.setOnline(online);
    }

    // addition (§11.2): Demo menu toggle; switching back online sends the FAILED messages
    public void setNotificationsOnline(boolean online) {
        notifier.setOnline(online);
    }

    // addition (§11.2): the Demo menu and header show the real state (online at every start)
    public boolean isPaymentGatewayOnline() {
        return paymentGateway.isOnline();
    }

    // addition (§11.2)
    public boolean isNotificationsOnline() {
        return notifier.isOnline();
    }

    // addition (§11.2): the inbox marks a message read when the receiver opens it
    public void markRead(Notification notification) {
        User user = session.getUser();
        if (user != null && notification.getRecipient().getUserId() == user.getUserId()) {
            notifier.markRead(notification);
        }
    }
}

package com.gymsync.controller;

import com.gymsync.app.Session;
import com.gymsync.domain.User;
import com.gymsync.registry.UserRegistry;
import com.gymsync.service.Notification;
import com.gymsync.service.NotificationAdapter;
import com.gymsync.service.PaymentGatewayAdapter;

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

    // addition (§11.2): Demo menu toggle
    public void setNotificationsOnline(boolean online) {
        notifier.setOnline(online);
    }
}

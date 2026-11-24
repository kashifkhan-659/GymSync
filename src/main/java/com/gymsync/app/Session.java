package com.gymsync.app;

import com.gymsync.bl.domain.User;

/**
 * addition (§11.1): the logged-in user (the "logged in" precondition of UC-02 to UC-12).
 */
public class Session {

    private User user;

    public User getUser() {
        return user;
    }

    public void start(User user) {
        this.user = user;
    }

    public void end() {
        this.user = null;
    }
}

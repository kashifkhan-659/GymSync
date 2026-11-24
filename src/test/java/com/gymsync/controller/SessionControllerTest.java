package com.gymsync.controller;

import com.gymsync.app.AppContext;
import com.gymsync.domain.User;
import com.gymsync.service.Notification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Login, logout, inbox (architecture §11.2). */
class SessionControllerTest {

    @TempDir
    Path dir;

    @Test
    void loginWithRightPasswordReturnsTheUser() {
        SessionController session = new AppContext(dir.resolve("s.db").toString()).newSessionController();
        User ahmed = session.login("ahmed@gymsync.pk", "member123");
        assertEquals("MEMBER", ahmed.getRole());
        assertEquals("ADMIN", session.login(" ADMIN@gymsync.pk ", "admin123").getRole());
    }

    @Test
    void wrongPasswordOrUnknownEmailIsRefused() {
        SessionController session = new AppContext(dir.resolve("s.db").toString()).newSessionController();
        assertThrows(GymSyncException.class, () -> session.login("ahmed@gymsync.pk", "wrong"));
        assertThrows(GymSyncException.class, () -> session.login("nobody@gymsync.pk", "member123"));
        assertTrue(session.getInbox().isEmpty()); // nobody logged in
    }

    @Test
    void inboxShowsOnlyTheLoggedInUsersMessages() {
        SessionController session = new AppContext(dir.resolve("s.db").toString()).newSessionController();
        session.login("ahmed@gymsync.pk", "member123");
        List<Notification> inbox = session.getInbox();
        assertEquals(1, inbox.size());
        assertEquals(Notification.SENT, inbox.get(0).getStatus());

        session.logout();
        assertTrue(session.getInbox().isEmpty());
        session.login("bilal@gymsync.pk", "member123");
        assertTrue(session.getInbox().isEmpty());
    }
}

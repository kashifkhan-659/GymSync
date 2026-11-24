package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.User;
import com.gymsync.bl.service.Notification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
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

    @Test
    void openingAMessageMarksItReadAndOnlyForItsReceiver() {
        String db = dir.resolve("read.db").toString();
        SessionController session = new AppContext(db).newSessionController();
        session.login("ahmed@gymsync.pk", "member123");
        Notification message = session.getInbox().get(0);
        assertFalse(message.isRead());

        session.logout();
        session.login("bilal@gymsync.pk", "member123");
        session.markRead(message); // not Bilal's message: ignored
        assertFalse(message.isRead());

        session.logout();
        session.login("ahmed@gymsync.pk", "member123");
        session.markRead(message);
        SessionController reloaded = new AppContext(db).newSessionController();
        reloaded.login("ahmed@gymsync.pk", "member123");
        assertTrue(reloaded.getInbox().get(0).isRead());
    }

    @Test
    void existingDatabaseWithoutTheReadColumnStillOpens() throws Exception {
        String db = dir.resolve("old.db").toString();
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + db); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE notifications (id INTEGER PRIMARY KEY, user_id INTEGER, message TEXT, "
                    + "channel TEXT, sent_time TEXT, status TEXT)"); // the schema before the read flag
        }
        AppContext ctx = new AppContext(db); // adds is_read, then seeds the demo data
        SessionController session = ctx.newSessionController();
        session.login("ahmed@gymsync.pk", "member123");
        assertFalse(session.getInbox().get(0).isRead());
    }
}

package com.gymsync.db;

import com.gymsync.bl.domain.Ids;
import com.gymsync.bl.domain.User;
import com.gymsync.bl.service.Notification;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * addition (§11.1): reads and snapshot-saves table notifications for NotificationAdapter.
 */
public class NotificationStore {

    private final Database db;

    public NotificationStore(Database db) {
        this.db = db;
    }

    public List<Notification> loadAll(IntFunction<User> findUser) {
        List<Notification> notifications = new ArrayList<>();
        db.transaction(c -> Database.forEach(c, "SELECT * FROM notifications ORDER BY id", rs -> {
            notifications.add(new Notification(rs.getInt("id"), findUser.apply(rs.getInt("user_id")),
                    rs.getString("message"), rs.getString("channel"), Database.dateTime(rs, "sent_time"),
                    rs.getString("status"), rs.getInt("is_read") == 1));
            Ids.seed("notifications", rs.getInt("id"));
        }));
        return notifications;
    }

    public void saveAll(List<Notification> notifications) {
        db.transaction(c -> {
            Database.clear(c, "notifications");
            for (Notification n : notifications) {
                Database.insert(c, "notifications", n.getNotificationId(), n.getRecipient().getUserId(),
                        n.getMessage(), n.getChannel(), Database.text(n.getSentTime()), n.getStatus(),
                        n.isRead() ? 1 : 0);
            }
        });
    }
}

package com.gymsync.service;

import com.gymsync.domain.Admin;
import com.gymsync.domain.User;
import com.gymsync.persistence.Database;
import com.gymsync.persistence.NotificationStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Simulated external systems (architecture §7). */
class AdapterTest {

    @TempDir
    Path dir;

    private final User admin = new Admin("Admin", "a@t.pk", "0300", "admin123", "FULL");

    private NotificationAdapter adapter(NotificationStore store) {
        NotificationAdapter adapter = new NotificationAdapter(store, id -> admin);
        adapter.load();
        return adapter;
    }

    @Test
    void notifyStoresSentOrFailedAndRetriesAtStartUp() {
        NotificationStore store = new NotificationStore(new Database(dir.resolve("n.db").toString()));
        NotificationAdapter notifier = adapter(store);

        assertTrue(notifier.notify(admin, "hello"));
        notifier.setOnline(false);
        assertFalse(notifier.notify(admin, "while offline"));

        List<Notification> inbox = notifier.getNotificationsFor(admin);
        assertEquals(List.of("while offline", "hello"), inbox.stream().map(Notification::getMessage).toList());
        assertEquals(List.of(Notification.FAILED, Notification.SENT), inbox.stream().map(Notification::getStatus).toList());

        NotificationAdapter restarted = adapter(store); // saved on every notify
        assertEquals(2, restarted.getNotificationsFor(admin).size());
        restarted.retryFailed();
        assertTrue(restarted.getNotificationsFor(admin).stream().allMatch(n -> Notification.SENT.equals(n.getStatus())));
        assertTrue(adapter(store).getNotificationsFor(admin).stream().allMatch(n -> Notification.SENT.equals(n.getStatus())));
    }

    @Test
    void demoFlagsStartOnline() {
        assertTrue(new PaymentGatewayAdapter().isOnline());
        assertTrue(adapter(new NotificationStore(new Database(dir.resolve("f.db").toString()))).isOnline());
    }

    @Test
    void offlineNotifyFailsThenGoingOnlineSendsIt() {
        NotificationStore store = new NotificationStore(new Database(dir.resolve("o.db").toString()));
        NotificationAdapter notifier = adapter(store);
        notifier.setOnline(false);
        assertFalse(notifier.notify(admin, "while offline"));
        Notification n = notifier.getNotificationsFor(admin).get(0);
        assertEquals(Notification.FAILED, n.getStatus());

        notifier.setOnline(true); // switching back online retries at once
        assertEquals(Notification.SENT, n.getStatus());
        assertEquals(Notification.SENT, adapter(store).getNotificationsFor(admin).get(0).getStatus()); // saved
    }

    @Test
    void openedMessageStaysRead() {
        NotificationStore store = new NotificationStore(new Database(dir.resolve("r.db").toString()));
        NotificationAdapter notifier = adapter(store);
        notifier.notify(admin, "hello");
        Notification n = notifier.getNotificationsFor(admin).get(0);
        assertFalse(n.isRead());
        notifier.markRead(n);
        assertTrue(adapter(store).getNotificationsFor(admin).get(0).isRead());
    }

    @Test
    void paymentApprovedOnlineDeclinedOffline() {
        PaymentGatewayAdapter gateway = new PaymentGatewayAdapter();
        PaymentResult paid = gateway.processPayment(4000, "CARD");
        assertTrue(paid.isApproved());
        assertTrue(paid.getTransactionId().startsWith("TX-"));
        assertTrue(gateway.processRefund(paid.getTransactionId(), 4000).getTransactionId().startsWith("RF-"));

        gateway.setOnline(false);
        PaymentResult declined = gateway.processPayment(4000, "CARD");
        assertFalse(declined.isApproved());
        assertNull(declined.getTransactionId());
        assertEquals(PaymentGatewayAdapter.NO_RESPONSE, declined.getReason());
        assertFalse(gateway.processRefund("TX-1", 100).isApproved());
    }
}

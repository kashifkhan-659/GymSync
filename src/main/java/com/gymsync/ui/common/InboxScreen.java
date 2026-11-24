package com.gymsync.ui.common;

import com.gymsync.service.Notification;
import com.gymsync.ui.Format;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

/**
 * The logged-in user's notifications, newest first (Account > Inbox). Read only.
 */
public class InboxScreen extends JPanel {

    public InboxScreen(List<Notification> inbox) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(640, 320));
        if (inbox.isEmpty()) {
            add(new JLabel("No messages yet."), BorderLayout.NORTH);
            return;
        }
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Sent", "Message", "Status"}, 0);
        for (Notification n : inbox) {
            model.addRow(new Object[]{Format.dateTime(n.getSentTime()), n.getMessage(), n.getStatus()});
        }
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.getColumnModel().getColumn(0).setMaxWidth(130);
        table.getColumnModel().getColumn(2).setMaxWidth(80);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}

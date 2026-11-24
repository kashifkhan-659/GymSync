package com.gymsync.ui.common;

import com.gymsync.bl.service.Notification;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import java.util.function.Consumer;

/**
 * The logged-in user's messages, newest first. Unread ones are bold; selecting one shows the whole
 * message below and marks it read. The delivery status is technical and is not shown to the receiver.
 */
public class InboxScreen extends JPanel {

    private final List<Notification> inbox;
    private final JLabel title = Form.title("Inbox");

    /** onRead: called when the receiver opens an unread message. */
    public InboxScreen(List<Notification> inbox, Consumer<Notification> onRead) {
        super(new BorderLayout());
        this.inbox = inbox;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(title, BorderLayout.NORTH);
        updateTitle();
        if (inbox.isEmpty()) {
            add(new JLabel("No messages yet."), BorderLayout.CENTER);
            return;
        }
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Received", "Message"}, 0);
        for (Notification n : inbox) {
            model.addRow(new Object[]{Format.dateTime(n.getSentTime()), n.getMessage()});
        }
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(140);
        table.getColumnModel().getColumn(0).setMaxWidth(170);
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                c.setFont(c.getFont().deriveFont(inbox.get(row).isRead() ? Font.PLAIN : Font.BOLD));
                return c;
            }
        });

        JTextArea full = new JTextArea("Select a message to read it.");
        full.setEditable(false);
        full.setLineWrap(true);
        full.setWrapStyleWord(true);
        full.setMargin(new java.awt.Insets(8, 8, 8, 8));
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0) {
                return;
            }
            Notification n = inbox.get(row);
            full.setText(n.getMessage() + "\n\nReceived " + Format.dateTime(n.getSentTime()));
            full.setCaretPosition(0);
            if (!n.isRead()) {
                onRead.accept(n);
                table.repaint();
                updateTitle();
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), new JScrollPane(full));
        split.setResizeWeight(0.5);
        split.setDividerLocation(220);
        add(split, BorderLayout.CENTER);
    }

    private void updateTitle() {
        long unread = inbox.stream().filter(n -> !n.isRead()).count();
        title.setText("Inbox" + (unread == 0 ? "" : " (" + unread + " unread)"));
    }
}

package com.gymsync.ui.admin;

import com.gymsync.app.AppContext;
import com.gymsync.domain.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Admin home: Front Desk (UC-12), Assign Trainer (UC-08), Memberships (UC-09), Schedules (UC-10),
 * Reports (UC-11). Each button opens its screen with a new controller (architecture §5.6).
 */
public class AdminHome extends JPanel {

    private final JPanel content = new JPanel(new BorderLayout());

    public AdminHome(AppContext context, User admin) {
        super(new BorderLayout());
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 6));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        sidebar.add(button("Front Desk", () -> show(new FrontDeskScreen(context.newAttendanceController()))));
        sidebar.add(button("Assign Trainer", () -> show(new AssignTrainerScreen(context.newTrainerAssignmentController()))));
        sidebar.add(button("Memberships", () -> show(new MembershipsScreen(context.newMembershipController()))));
        sidebar.add(button("Schedules", () -> show(new ScheduleScreen(context.newScheduleController()))));
        sidebar.add(button("Reports", () -> show(new ReportsScreen(context.newReportController()))));
        JPanel west = new JPanel(new BorderLayout());
        west.add(sidebar, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + admin.getName());
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 20f));
        welcome.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        add(welcome, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        show(new FrontDeskScreen(context.newAttendanceController()));
    }

    private void show(JComponent screen) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(screen, BorderLayout.NORTH);
        content.removeAll();
        content.add(new JScrollPane(holder), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    /** Shared by the admin screens: a read-only, single-selection table. */
    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    static JScrollPane scroll(JComponent c, int width, int height) {
        JScrollPane pane = new JScrollPane(c);
        pane.setPreferredSize(new Dimension(width, height));
        return pane;
    }
}

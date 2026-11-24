package com.gymsync.ui.admin;

import com.gymsync.app.AppContext;
import com.gymsync.ui.HomeScreen;

import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;

/**
 * Admin home: Front Desk (UC-12), Assign Trainer (UC-08), Memberships (UC-09), Schedules (UC-10),
 * Reports (UC-11). Each button opens its screen with a new controller (architecture §5.6).
 */
public class AdminHome extends HomeScreen {

    public AdminHome(AppContext context) {
        JToggleButton[] t = new JToggleButton[5];
        t[0] = addTask("Front Desk", () -> show(t[0], new FrontDeskScreen(context.newAttendanceController())));
        t[1] = addTask("Assign Trainer", () -> show(t[1], new AssignTrainerScreen(context.newTrainerAssignmentController())));
        t[2] = addTask("Memberships", () -> show(t[2], new MembershipsScreen(context.newMembershipController())));
        t[3] = addTask("Schedules", () -> show(t[3], new ScheduleScreen(context.newScheduleController())));
        t[4] = addTask("Reports", () -> show(t[4], new ReportsScreen(context.newReportController())));
        show(t[0], new FrontDeskScreen(context.newAttendanceController()));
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

package com.gymsync.ui.admin;

import com.gymsync.bl.controller.AttendanceController;
import com.gymsync.bl.domain.AttendanceRecord;
import com.gymsync.bl.domain.User;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-12 screen: type or scan an ID; confirm identity, then check in. A second scan of someone already
 * inside offers check-out (2c). "Find" searches by name or phone (2a).
 */
public class FrontDeskScreen extends JPanel {

    private final AttendanceController controller;
    private final JTextField id = new JTextField(8);
    private final JLabel person = new JLabel(" ");
    private final JLabel result = new JLabel(" ");
    private final JButton confirmIdentity = new JButton("Confirm identity");
    private final JButton checkIn = new JButton("Check in");
    private final JButton checkOut = new JButton("Check out");
    private int scannedId;

    public FrontDeskScreen(AttendanceController controller) {
        super(new BorderLayout());
        this.controller = controller;
        JButton scan = Theme.primary(new JButton("Scan"));
        scan.addActionListener(e -> scan());
        id.addActionListener(e -> scan());
        hideActions();

        confirmIdentity.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.confirmIdentity(scannedId); // steps 3-4
            confirmIdentity.setVisible(false);
            checkIn.setVisible(true);
        }));
        checkIn.addActionListener(e -> Dialogs.attempt(this, () -> {
            AttendanceRecord r = controller.confirmCheckIn(scannedId); // steps 5-6
            hideActions();
            result.setText("Checked in at " + Format.dateTime(r.getCheckInTime()) + ".");
        }));
        checkOut.addActionListener(e -> Dialogs.attempt(this, () -> {
            AttendanceRecord r = controller.confirmCheckOut(scannedId); // steps 9-10
            hideActions();
            result.setText("Checked out at " + Format.dateTime(r.getCheckOutTime()) + ". Visit: "
                    + r.getVisitDuration() + " minutes.");
        }));

        // 2a: find the ID by name or phone
        JTextField keyword = new JTextField(14);
        JButton find = new JButton("Find");
        DefaultListModel<String> found = new DefaultListModel<>();
        JList<String> foundList = new JList<>(found);
        List<User> people = new ArrayList<>();
        find.addActionListener(e -> {
            people.clear();
            people.addAll(controller.searchPeople(keyword.getText()));
            found.clear();
            people.forEach(u -> found.addElement("ID " + u.getUserId() + "  " + u.getName() + "  (" + u.getRole() + ", " + u.getPhone() + ")"));
        });
        foundList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && foundList.getSelectedIndex() >= 0) {
                id.setText(String.valueOf(people.get(foundList.getSelectedIndex()).getUserId()));
            }
        });

        JPanel scanRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        scanRow.add(id);
        scanRow.add(scan);
        JPanel findRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        findRow.add(keyword);
        findRow.add(find);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        actions.add(confirmIdentity);
        actions.add(checkIn);
        actions.add(checkOut);
        add(Form.title("Front Desk - Record Attendance"), BorderLayout.NORTH);
        add(new Form().add("Person ID", scanRow).row(person).row(actions).row(result)
                .add("Find by name or phone", findRow).row(AdminHome.scroll(foundList, 420, 110)), BorderLayout.CENTER);
    }

    private void scan() {
        hideActions();
        person.setText(" ");
        result.setText(" ");
        Dialogs.attempt(this, () -> {
            scannedId = Form.whole(id, "the ID");
            User u = controller.scanId(scannedId); // steps 1-2 (7-8)
            AttendanceRecord open = controller.getRecord();
            person.setText("<html><b>" + u.getName() + "</b> [photo]<br>" + u.getRole() + ", " + controller.getStatusText()
                    + (open == null ? "" : "<br>Checked in since " + Format.dateTime(open.getCheckInTime())) + "</html>");
            confirmIdentity.setVisible(open == null);
            checkOut.setVisible(open != null); // 2c
        });
    }

    private void hideActions() {
        confirmIdentity.setVisible(false);
        checkIn.setVisible(false);
        checkOut.setVisible(false);
    }
}

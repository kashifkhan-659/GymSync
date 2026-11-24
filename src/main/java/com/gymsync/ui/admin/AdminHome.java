package com.gymsync.ui.admin;

import com.gymsync.domain.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Admin home: sidebar of use cases + content area. Buttons are enabled as each use case is built (Phase 6).
 */
public class AdminHome extends JPanel {

    public AdminHome(User admin) {
        super(new BorderLayout());
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 6));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        for (String useCase : new String[]{"Front Desk", "Assign Trainer", "Memberships", "Schedules", "Reports"}) {
            JButton button = new JButton(useCase);
            button.setEnabled(false);
            sidebar.add(button);
        }
        JPanel west = new JPanel(new BorderLayout());
        west.add(sidebar, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + admin.getName());
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 20f));
        welcome.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(welcome, BorderLayout.NORTH);
    }
}

package com.gymsync.ui.trainer;

import com.gymsync.domain.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Trainer home: sidebar of use cases + content area. Buttons are enabled as each use case is built (Phase 5).
 */
public class TrainerHome extends JPanel {

    public TrainerHome(User trainer) {
        super(new BorderLayout());
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 6));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        for (String useCase : new String[]{"Assign Plan", "Send Feedback", "Member Progress"}) {
            JButton button = new JButton(useCase);
            button.setEnabled(false);
            sidebar.add(button);
        }
        JPanel west = new JPanel(new BorderLayout());
        west.add(sidebar, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + trainer.getName());
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 20f));
        welcome.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(welcome, BorderLayout.NORTH);
    }
}

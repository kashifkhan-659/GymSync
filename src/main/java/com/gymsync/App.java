package com.gymsync;

import com.formdev.flatlaf.FlatLightLaf;
import com.gymsync.app.AppContext;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point. Sets the FlatLaf look-and-feel and opens the main window.
 * The window is still empty; MainFrame comes in Phase 3.
 */
public class App {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        new AppContext(AppContext.DEFAULT_DB);
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("GymSync");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1100, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

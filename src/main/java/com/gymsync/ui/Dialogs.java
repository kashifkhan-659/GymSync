package com.gymsync.ui;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Message boxes. Every controller call in a screen catches GymSyncException and shows Dialogs.error.
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "GymSync", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "GymSync", JOptionPane.INFORMATION_MESSAGE);
    }
}

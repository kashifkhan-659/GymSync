package com.gymsync.ui;

import com.gymsync.bl.controller.GymSyncException;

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

    /** Runs one controller call; a GymSyncException (a "break" frame) is shown as an error. */
    public static void attempt(Component parent, Runnable action) {
        try {
            action.run();
        } catch (GymSyncException e) {
            error(parent, e.getMessage());
        }
    }
}

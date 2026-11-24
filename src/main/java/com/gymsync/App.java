package com.gymsync;

import com.formdev.flatlaf.FlatLightLaf;
import com.gymsync.app.AppContext;
import com.gymsync.ui.MainFrame;

import javax.swing.SwingUtilities;

/**
 * Entry point: FlatLaf look-and-feel, AppContext (loads data/gymsync.db), then the main window.
 */
public class App {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        AppContext context = new AppContext(AppContext.DEFAULT_DB);
        SwingUtilities.invokeLater(() -> new MainFrame(context).setVisible(true));
    }
}

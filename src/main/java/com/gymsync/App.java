package com.gymsync;

import com.gymsync.app.AppContext;
import com.gymsync.ui.MainFrame;
import com.gymsync.ui.Theme;

import javax.swing.SwingUtilities;

/**
 * Entry point: the FlatLaf theme, AppContext (loads data/gymsync.db), then the main window.
 */
public class App {

    public static void main(String[] args) {
        Theme.install();
        AppContext context = new AppContext(AppContext.DEFAULT_DB);
        SwingUtilities.invokeLater(() -> new MainFrame(context).setVisible(true));
    }
}

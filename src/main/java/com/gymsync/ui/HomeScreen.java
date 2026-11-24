package com.gymsync.ui;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/**
 * Layout shared by the three role homes: a sidebar of use-case buttons (the open screen is shown in the
 * accent colour) and a content area that shows one screen in a card.
 */
public class HomeScreen extends JPanel {

    private final ButtonGroup group = new ButtonGroup();
    private final JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JPanel content = new JPanel(new BorderLayout());

    protected HomeScreen() {
        super(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        JPanel west = new JPanel(new BorderLayout());
        west.add(sidebar, BorderLayout.NORTH);
        west.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")));
        add(west, BorderLayout.WEST);
        content.setBackground(Theme.CONTENT_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(content, BorderLayout.CENTER);
    }

    /** Adds a sidebar button; clicking it runs open (which normally calls show). */
    protected JToggleButton addTask(String text, Runnable open) {
        JToggleButton button = new JToggleButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.putClientProperty(FlatClientProperties.STYLE, "selectedBackground: " + Theme.ACCENT_HEX
                + "; selectedForeground: #ffffff; margin: 6,12,6,12");
        button.addActionListener(e -> open.run());
        group.add(button);
        sidebar.add(button);
        return button;
    }

    /** Shows a screen in a card and marks its sidebar button (null = none). */
    protected void show(JToggleButton task, JComponent screen) {
        if (task == null) {
            group.clearSelection();
        } else {
            task.setSelected(true);
        }
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(screen, BorderLayout.NORTH); // keep forms at their natural height
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        content.removeAll();
        content.add(Theme.card(scroll), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}

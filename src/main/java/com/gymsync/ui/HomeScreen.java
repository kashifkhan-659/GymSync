package com.gymsync.ui;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Layout shared by the three role homes: a near-black sidebar of use-case buttons (the open screen has a
 * red bar on its left) and a dark content area that shows one screen in a card.
 */
public class HomeScreen extends JPanel {

    private static final Border SELECTED = BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.RED), BorderFactory.createEmptyBorder(11, 16, 11, 16));
    private static final Border NORMAL = BorderFactory.createEmptyBorder(11, 20, 11, 16);

    private final ButtonGroup group = new ButtonGroup();
    private final JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 4));
    private final JPanel content = new JPanel(new BorderLayout());

    protected HomeScreen() {
        super(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        sidebar.setOpaque(false);
        JLabel section = new JLabel("MENU");
        section.setForeground(Theme.TEXT_SECONDARY);
        section.setFont(section.getFont().deriveFont(Font.BOLD, 11f));
        section.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 0));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(section, BorderLayout.NORTH);
        top.add(sidebar, BorderLayout.CENTER);
        JPanel west = new JPanel(new BorderLayout());
        west.setBackground(Theme.BACKGROUND);
        west.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 0, 18, 10)));
        west.add(top, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(content, BorderLayout.CENTER);
    }

    /** Adds a sidebar button; clicking it runs open (which normally calls show). */
    protected JToggleButton addTask(String text, Runnable open) {
        JToggleButton button = new JToggleButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setForeground(Theme.TEXT_SECONDARY);
        button.setBorder(NORMAL);
        button.addItemListener(e -> {
            button.setBorder(button.isSelected() ? SELECTED : NORMAL);
            button.setForeground(button.isSelected() ? Theme.TEXT : Theme.TEXT_SECONDARY);
        });
        button.addActionListener(e -> open.run());
        group.add(button);
        sidebar.add(button);
        return button;
    }

    /** Shows a screen in a card at its natural height (scrolls when taller) and marks its sidebar button (null = none). */
    protected void show(JToggleButton task, JComponent screen) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(screen, BorderLayout.NORTH); // keep forms at their natural height
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        place(task, scroll);
    }

    /** Shows a screen that fills the whole content area (the dashboard tiles). */
    protected void showFull(JToggleButton task, JComponent screen) {
        place(task, screen);
    }

    private void place(JToggleButton task, JComponent body) {
        if (task == null) {
            group.clearSelection();
        } else {
            task.setSelected(true);
        }
        content.removeAll();
        content.add(Theme.card(body), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}

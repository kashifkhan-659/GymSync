package com.gymsync.ui;

import com.gymsync.bl.controller.GymSyncException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * A one-column form (label above field) for the use-case screens, plus "is it a number / a date" parsing.
 * Screens hold no rules (architecture §10): parsing is the only checking done here.
 */
public class Form extends JPanel {

    private static final int FIELD_WIDTH = 280;

    private final GridBagConstraints c = new GridBagConstraints();

    public Form() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        c.gridx = 0;
        add(Box.createHorizontalStrut(FIELD_WIDTH), c); // field column: at least this wide, as wide as the widest field
        c.gridx = 1;
        c.weightx = 1;
        add(Box.createHorizontalGlue(), c);             // the rest of the width stays empty
        c.gridy = 1;
    }

    /** A label above its field; all fields share one column width. */
    public Form add(String label, JComponent field) {
        JLabel text = new JLabel(label);
        text.setForeground(Theme.TEXT_SECONDARY);
        text.setFont(text.getFont().deriveFont(Font.BOLD));
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.insets = new Insets(8, 4, 4, 4);
        c.fill = GridBagConstraints.NONE;
        add(text, c);
        c.gridy++;
        c.insets = new Insets(0, 4, 6, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        add(field, c);
        c.gridy++;
        return this;
    }

    /** A component across the full width (buttons, messages, tables). */
    public Form row(JComponent component) {
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 0;
        c.insets = new Insets(6, 4, 6, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        add(component, c);
        c.gridy++;
        return this;
    }

    /** A bold white heading with a short red underline. */
    public static JLabel title(String text) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.RED);
                g.fillRect(getInsets().left, getHeight() - getInsets().bottom + 4, 36, 3);
            }
        };
        label.setForeground(Theme.TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        label.setBorder(BorderFactory.createEmptyBorder(8, 20, 14, 20));
        return label;
    }

    /** Accepts thousands separators as shown by Format.number ("2,200"). */
    public static double number(JTextField field, String name) {
        try {
            return Double.parseDouble(field.getText().trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new GymSyncException("Enter a number for " + name + ".");
        }
    }

    public static int whole(JTextField field, String name) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new GymSyncException("Enter a whole number for " + name + ".");
        }
    }

    public static LocalTime time(JTextField field, String name) {
        try {
            return LocalTime.parse(field.getText().trim());
        } catch (DateTimeParseException e) {
            throw new GymSyncException("Enter " + name + " as HH:mm, for example 18:30.");
        }
    }

    /** A date, or null when the field is left blank (optional dates). */
    public static LocalDate optionalDate(JTextField field, String name) {
        return field.getText().isBlank() ? null : date(field, name);
    }

    public static LocalDate date(JTextField field, String name) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException e) {
            throw new GymSyncException("Enter " + name + " as yyyy-MM-dd, for example 2026-12-31.");
        }
    }
}

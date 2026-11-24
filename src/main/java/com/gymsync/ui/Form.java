package com.gymsync.ui;

import com.gymsync.bl.controller.GymSyncException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * A two-column form (label | field) for the use-case screens, plus "is it a number / a date" parsing.
 * Screens hold no rules (architecture §10): parsing is the only checking done here.
 */
public class Form extends JPanel {

    private final GridBagConstraints c = new GridBagConstraints();

    public Form() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
    }

    public Form add(String label, JComponent field) {
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel text = new JLabel(label);
        text.setMinimumSize(text.getPreferredSize()); // never squeeze the label when space is short
        add(text, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(field, c);
        c.gridy++;
        return this;
    }

    /** A component across both columns (buttons, messages, tables). */
    public Form row(JComponent component) {
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 0; // weight only on the field column, so a narrow window never squeezes the labels
        c.fill = GridBagConstraints.HORIZONTAL;
        add(component, c);
        c.gridy++;
        return this;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 21f));
        label.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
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

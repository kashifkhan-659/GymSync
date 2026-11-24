package com.gymsync.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.Map;

/**
 * The look of the app: FlatLaf light with one accent colour (#2a78d6, the chart colour), a menu bar
 * on its own row, rounded controls, zebra tables, card panels. install() runs once, before any window.
 */
public final class Theme {

    public static final String ACCENT_HEX = "#2a78d6";
    public static final Color ACCENT = new Color(0x2A78D6);
    public static final Color HEADER = new Color(0x1B4F8F);       // dark accent for the header band
    public static final Color CONTENT_BACKGROUND = new Color(0xE8EBF0);
    private static final Color ZEBRA = new Color(0xF3F6FA);

    private Theme() {
    }

    public static void install() {
        UIManager.put("TitlePane.menuBarEmbedded", false); // menu bar as its own row, not in the title bar
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", ACCENT_HEX));
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.alternateRowColor", ZEBRA);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("TableHeader.height", 30);
        UIManager.put("TableHeader.font", UIManager.getFont("TableHeader.font").deriveFont(Font.BOLD));
        UIManager.put("TitledBorder.titleColor", UIManager.getColor("Label.foreground"));
    }

    /** A card: thin rounded border and padding around the content. */
    public static JPanel card(JComponent content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** The main action of a screen, filled with the accent colour. */
    public static <T extends AbstractButton> T primary(T button) {
        button.putClientProperty(FlatClientProperties.STYLE, "background: " + ACCENT_HEX
                + "; foreground: #ffffff; hoverBackground: #2369bd; pressedBackground: #1d5aa3; borderColor: " + ACCENT_HEX);
        return button;
    }
}

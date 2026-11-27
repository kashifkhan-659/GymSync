package com.gymsync.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.ui.FlatUIUtils;
import com.gymsync.bl.domain.Membership;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
import java.util.Map;

/**
 * The "iron gym" look: FlatLaf dark with charcoal surfaces, one red accent and white text. Every colour
 * the screens use is a constant here. install() runs once, before any window.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(0x0E0E10);   // window, sidebar, content backdrop
    public static final Color SURFACE = new Color(0x1A1A1D);      // panels, the screen card
    public static final Color CARD = new Color(0x222226);         // stat cards, login card
    public static final Color BORDER = new Color(0x34343A);
    public static final Color RED = new Color(0xD81F26);
    public static final Color RED_HOVER = new Color(0xF03A40);
    public static final Color RED_PRESSED = new Color(0xA8141A);
    public static final Color RED_TINT = new Color(0x5C1A1E);     // selected table rows
    public static final Color TEXT = Color.WHITE;
    public static final Color TEXT_SECONDARY = new Color(0xB5B5BC);
    public static final Color GREEN = new Color(0x3DBE6C);
    public static final Color AMBER = new Color(0xF2B134);

    private static final String RED_HEX = hex(RED);

    /** Status pill colour; filled = good/attention, outlined red = ended. Unknown statuses get a grey outline. */
    private static final Map<String, Color> STATUS_COLOURS = Map.of(
            Membership.ACTIVE, GREEN, Membership.FROZEN, AMBER, Membership.PENDING, AMBER);

    private Theme() {
    }

    public static void install() {
        UIManager.put("TitlePane.menuBarEmbedded", false); // menu bar as its own row, not in the title bar
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@background", hex(SURFACE), "@foreground", hex(TEXT), "@accentColor", RED_HEX));
        FlatDarkLaf.setup();
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Component.focusColor", RED);
        UIManager.put("Component.focusedBorderColor", RED);
        UIManager.put("Label.disabledForeground", TEXT_SECONDARY);

        // secondary buttons: outlined on the card; the default button (also in dialogs) is solid red
        UIManager.put("Button.background", CARD);
        UIManager.put("Button.borderColor", new Color(0x5A5A62));
        UIManager.put("Button.hoverBackground", new Color(0x2E2E33));
        UIManager.put("Button.hoverBorderColor", TEXT_SECONDARY);
        UIManager.put("Button.font", UIManager.getFont("defaultFont").deriveFont(Font.BOLD));
        UIManager.put("Button.default.background", RED);
        UIManager.put("Button.default.foreground", TEXT);
        UIManager.put("Button.default.hoverBackground", RED_HOVER);
        UIManager.put("Button.default.pressedBackground", RED_PRESSED);
        UIManager.put("Button.default.borderColor", RED);
        UIManager.put("Button.default.focusedBorderColor", TEXT);
        UIManager.put("ToggleButton.toolbar.hoverBackground", CARD);
        UIManager.put("ToggleButton.toolbar.selectedBackground", SURFACE);
        UIManager.put("ToggleButton.toolbar.pressedBackground", CARD);

        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.alternateRowColor", new Color(0x202024));
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.selectionBackground", RED_TINT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.selectionInactiveBackground", RED_TINT);
        UIManager.put("Table.selectionInactiveForeground", TEXT);
        UIManager.put("TableHeader.height", 32);
        UIManager.put("TableHeader.background", BACKGROUND);
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", RED);
        UIManager.put("TableHeader.font", UIManager.getFont("TableHeader.font").deriveFont(Font.BOLD));
        UIManager.put("List.selectionBackground", RED_TINT);
        UIManager.put("List.selectionForeground", TEXT);

        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", SURFACE);
        UIManager.put("ScrollBar.thumb", new Color(0x45454C));
        UIManager.put("ScrollBar.hoverThumbColor", new Color(0x5A5A62));
        UIManager.put("ScrollBar.showButtons", false);

        UIManager.put("MenuBar.background", BACKGROUND);
        UIManager.put("MenuBar.borderColor", BORDER);
        UIManager.put("TitledBorder.titleColor", TEXT);
        UIManager.put("TitledBorder.border", new LineBorder(BORDER, 1, true));
        UIManager.put("SplitPaneDivider.draggingColor", RED);
    }

    /** A card: the screen surface with a thin border and padding around the content. */
    public static JPanel card(JComponent content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** The main action of a screen: solid red, white bold text. */
    public static <T extends AbstractButton> T primary(T button) {
        button.putClientProperty(FlatClientProperties.STYLE, "background: " + RED_HEX + "; foreground: #ffffff"
                + "; hoverBackground: " + hex(RED_HOVER) + "; pressedBackground: " + hex(RED_PRESSED)
                + "; borderColor: " + RED_HEX + "; focusedBorderColor: #ffffff");
        return button;
    }

    /** A destructive action (cancel an entry): outlined red. */
    public static <T extends AbstractButton> T danger(T button) {
        button.putClientProperty(FlatClientProperties.STYLE, "foreground: " + hex(RED_HOVER)
                + "; borderColor: " + RED_HEX + "; hoverBorderColor: " + hex(RED_HOVER) + "; hoverBackground: #2a1416");
        return button;
    }

    /** The GymSync wordmark: a red slash, "GYM" in white, "SYNC" in red; heavy italic. */
    public static JLabel wordmark(float size) {
        JLabel label = new JLabel("<html><span style='color:" + RED_HEX + "'>//</span>&nbsp;GYM<span style='color:"
                + RED_HEX + "'>SYNC</span></html>");
        label.setForeground(TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD | Font.ITALIC, size));
        return label;
    }

    /** Small rounded label; filled (dark text) or outlined (white text, coloured border). */
    public static JLabel pill(String text, Color colour, boolean outlined) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                FlatUIUtils.setRenderingHints(g);
                g.setColor(colour);
                int arc = getHeight();
                if (outlined) {
                    g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                    g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc - 2, arc - 2);
                } else {
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                }
                super.paintComponent(g);
            }
        };
        pill.setFont(pill.getFont().deriveFont(Font.BOLD, 11f));
        pill.setForeground(outlined || colour.equals(RED) ? TEXT : BACKGROUND);
        pill.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        return pill;
    }

    /** A membership status as a pill: ACTIVE green, FROZEN/PENDING amber, anything ended red outline. */
    public static JLabel statusPill(String status) {
        Color filled = STATUS_COLOURS.get(status);
        return filled == null ? pill(status, RED, true) : pill(status, filled, false);
    }

    /** A dashboard tile: small caption, a big value, an optional detail line. */
    public static JPanel statCard(String caption, JComponent value, String detail) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(3, 0, 0, 0, RED),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)));
        JLabel top = new JLabel(caption.toUpperCase());
        top.setForeground(TEXT_SECONDARY);
        top.setFont(top.getFont().deriveFont(Font.BOLD, 11f));
        card.add(top);
        card.add(Box.createVerticalStrut(8));
        card.add(Box.createVerticalGlue()); // glue above and below: the value sits in the middle of a tall tile
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(value);
        if (detail != null) {
            JLabel bottom = new JLabel(detail);
            bottom.setForeground(TEXT_SECONDARY);
            card.add(Box.createVerticalStrut(6));
            card.add(bottom);
        }
        card.add(Box.createVerticalGlue());
        return card;
    }

    /** A big bold number or word for a stat card. */
    public static JLabel big(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 28f));
        return label;
    }

    private static String hex(Color c) {
        return String.format("#%06x", c.getRGB() & 0xFFFFFF);
    }
}

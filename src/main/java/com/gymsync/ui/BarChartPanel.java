package com.gymsync.ui;

import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A single-series bar chart for progress and reports. Thin bars with rounded tops on a baseline,
 * muted axis text, and a hover tooltip with each bar's exact value. Bar colour #2a78d6 is validated
 * against the light FlatLaf surface.
 */
public class BarChartPanel extends JPanel {

    private static final Color BAR = new Color(0x2A78D6);
    private static final int PAD = 28;
    private static final int GAP = 2;
    private static final int RADIUS = 4;
    private static final int MAX_BAR_WIDTH = 40;

    private final String unit;
    private Map<String, Double> data = new LinkedHashMap<>();

    public BarChartPanel(String unit) {
        this.unit = unit;
        setPreferredSize(new Dimension(420, 220));
        setToolTipText(""); // turns on per-bar tooltips (getToolTipText below)
    }

    /** Labels in display order; negative values are drawn as 0. */
    public void setData(Map<String, Double> data) {
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Color muted = UIManager.getColor("Label.disabledForeground");
        FontMetrics fm = g.getFontMetrics();
        g.setColor(muted);
        if (data.isEmpty()) {
            g.drawString("No data for this period", PAD, getHeight() / 2);
            return;
        }
        int baseY = getHeight() - PAD;
        double max = max();
        g.drawString("max " + Format.number(max) + " " + unit, PAD, fm.getAscent() + 2);
        g.drawLine(PAD, baseY, getWidth() - PAD, baseY);

        int slot = slotWidth();
        int barWidth = Math.max(2, Math.min(slot - GAP, MAX_BAR_WIDTH));
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int x = PAD + i * slot;
            int barX = x + (slot - barWidth) / 2;
            int h = (int) Math.round((baseY - PAD) * Math.max(0, e.getValue()) / max);
            if (h > 0) {
                g.setColor(BAR);
                g.fillRoundRect(barX, baseY - h, barWidth, h, RADIUS * 2, RADIUS * 2);
                g.fillRect(barX, baseY - Math.min(h, RADIUS), barWidth, Math.min(h, RADIUS)); // square base
            }
            g.setColor(muted);
            String label = fit(e.getKey(), slot - GAP, fm);
            g.drawString(label, x + (slot - fm.stringWidth(label)) / 2, baseY + fm.getAscent() + 4);
            i++;
        }
    }

    /** The hovered bar's label and exact value; the hit area is the bar's whole column. */
    @Override
    public String getToolTipText(MouseEvent event) {
        int i = (event.getX() - PAD) / slotWidth();
        if (event.getX() < PAD || i >= data.size()) {
            return null;
        }
        Map.Entry<String, Double> e = new ArrayList<>(data.entrySet()).get(i);
        return e.getKey() + ": " + Format.number(e.getValue()) + " " + unit;
    }

    private int slotWidth() {
        return Math.max(1, (getWidth() - 2 * PAD) / Math.max(1, data.size()));
    }

    private double max() {
        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        return max > 0 ? max : 1;
    }

    private static String fit(String text, int width, FontMetrics fm) {
        if (fm.stringWidth(text) <= width) {
            return text;
        }
        String s = text;
        while (!s.isEmpty() && fm.stringWidth(s + "…") > width) {
            s = s.substring(0, s.length() - 1);
        }
        return s.isEmpty() ? "" : s + "…";
    }
}

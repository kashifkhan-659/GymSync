package com.gymsync.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A single-series chart for progress and reports. Bars (magnitude, from zero) with rounded tops on a
 * baseline; or, for a value that changes over time far from zero (body weight), a 2px line with 8px
 * markers on a fitted range. Theme red on the dark surface, light gridlines, light axis text, labels
 * thinned to fit, and a hover tooltip with each exact value.
 */
public class BarChartPanel extends JPanel {

    private static final Color SERIES = Theme.RED;
    private static final int GRIDLINES = 3;
    private static final int PAD = 12;
    private static final int GAP = 2;
    private static final int RADIUS = 4;
    private static final int MARKER = 8;
    private static final int MAX_BAR_WIDTH = 40;

    private final String unit;
    private final boolean line;
    private Map<String, Double> data = new LinkedHashMap<>();

    public BarChartPanel(String unit) {
        this(unit, false);
    }

    /** line = true for a trend far from zero (e.g. body weight). */
    public BarChartPanel(String unit, boolean line) {
        this.unit = unit;
        this.line = line;
        setPreferredSize(new Dimension(420, 220));
        setToolTipText(""); // turns on per-point tooltips (getToolTipText below)
    }

    /** Labels in display order; bars draw negative values as 0. */
    public void setData(Map<String, Double> data) {
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Insets in = getInsets();
        Color muted = Theme.TEXT_SECONDARY;
        FontMetrics fm = g.getFontMetrics();
        int left = in.left + PAD;
        int right = getWidth() - in.right - PAD;
        int top = in.top + fm.getHeight() + 4;
        int baseY = getHeight() - in.bottom - fm.getHeight() - 6;
        g.setColor(muted);
        if (data.isEmpty()) {
            g.drawString("No data for this period", left, (top + baseY) / 2);
            return;
        }
        List<Double> values = new ArrayList<>(data.values());
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double lo = line ? min - Math.max(0.5, (max - min) * 0.15) : 0;
        double hi = line ? max + Math.max(0.5, (max - min) * 0.15) : Math.max(max, 1e-9);
        g.drawString(line ? Format.number(min) + " to " + Format.number(max) + " " + unit
                : "max " + Format.number(max) + " " + unit, left, in.top + fm.getAscent() + 2);
        g.setColor(Theme.BORDER);
        for (int k = 1; k <= GRIDLINES; k++) { // light gridlines, top one at the max
            int y = baseY - (baseY - top) * k / GRIDLINES;
            g.drawLine(left, y, right, y);
        }
        g.setColor(muted);
        g.drawLine(left, baseY, right, baseY);

        int n = values.size();
        int slot = Math.max(1, (right - left) / n);
        int labelEvery = Math.max(1, (int) Math.ceil((fm.stringWidth("00-00") + 8.0) / slot));
        int prevX = -1;
        int prevY = -1;
        List<String> labels = new ArrayList<>(data.keySet());
        for (int i = 0; i < n; i++) {
            int centerX = left + i * slot + slot / 2;
            int y = baseY - (int) Math.round((baseY - top) * (Math.max(lo, values.get(i)) - lo) / (hi - lo));
            g.setColor(SERIES);
            if (line) {
                if (prevX >= 0) { // 2px line without a Graphics2D cast
                    g.drawLine(prevX, prevY, centerX, y);
                    g.drawLine(prevX, prevY + 1, centerX, y + 1);
                }
                g.fillOval(centerX - MARKER / 2, y - MARKER / 2, MARKER, MARKER);
                prevX = centerX;
                prevY = y;
            } else if (baseY - y > 0) {
                int width = Math.max(2, Math.min(slot - GAP, MAX_BAR_WIDTH));
                int h = baseY - y;
                g.fillRoundRect(centerX - width / 2, y, width, h, RADIUS * 2, RADIUS * 2);
                g.fillRect(centerX - width / 2, baseY - Math.min(h, RADIUS), width, Math.min(h, RADIUS)); // square base
            }
            if (i % labelEvery == 0) {
                g.setColor(muted);
                String label = labels.get(i);
                g.drawString(label, centerX - fm.stringWidth(label) / 2, baseY + fm.getAscent() + 4);
            }
        }
    }

    /** The hovered point's label and exact value; the hit area is its whole column. */
    @Override
    public String getToolTipText(MouseEvent event) {
        Insets in = getInsets();
        int left = in.left + PAD;
        int slot = Math.max(1, (getWidth() - in.right - PAD - left) / Math.max(1, data.size()));
        int i = (event.getX() - left) / slot;
        if (event.getX() < left || i >= data.size()) {
            return null;
        }
        Map.Entry<String, Double> e = new ArrayList<>(data.entrySet()).get(i);
        return e.getKey() + ": " + Format.number(e.getValue()) + " " + unit;
    }
}

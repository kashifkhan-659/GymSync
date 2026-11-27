package com.gymsync.ui.common;

import com.gymsync.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

/**
 * A photo scaled to cover the panel, under a dark overlay and a bottom-to-top gradient so white text
 * stays readable. Missing or broken image: a plain dark gradient instead (never fails). The finished
 * background is cached and rebuilt only when the panel's size changes.
 */
public class BackgroundPanel extends JPanel {

    private static final Color OVERLAY = new Color(0, 0, 0, 180); // about 70% black
    private static final Color FADE = new Color(14, 14, 16, 235);
    private static final Color CLEAR = new Color(14, 14, 16, 0);

    private final BufferedImage photo; // null: gradient only
    private BufferedImage cache;

    /** resource: a classpath path such as "/images/gym-bg-1.jpg". */
    public BackgroundPanel(String resource, LayoutManager layout) {
        super(layout);
        photo = load(resource);
    }

    private static BufferedImage load(String resource) {
        URL url = BackgroundPanel.class.getResource(resource);
        if (url == null) {
            return null;
        }
        try {
            return ImageIO.read(url); // null when the file is not an image
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (cache == null || cache.getWidth() != w || cache.getHeight() != h) {
            cache = render(w, h);
        }
        g.drawImage(cache, 0, 0, null);
    }

    // ponytail: cached at logical size, so on a scaled (HiDPI) screen the darkened photo is slightly soft
    private BufferedImage render(int w, int h) {
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        if (photo == null) {
            g.setPaint(new GradientPaint(0, 0, Theme.SURFACE, 0, h, Theme.BACKGROUND));
            g.fillRect(0, 0, w, h);
        } else {
            double scale = Math.max((double) w / photo.getWidth(), (double) h / photo.getHeight());
            int sw = (int) Math.ceil(photo.getWidth() * scale);
            int sh = (int) Math.ceil(photo.getHeight() * scale);
            g.drawImage(photo, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
            g.setColor(OVERLAY);
            g.fillRect(0, 0, w, h);
        }
        g.setPaint(new GradientPaint(0, h, FADE, 0, h * 0.35f, CLEAR));
        g.fillRect(0, 0, w, h);
        g.dispose();
        return image;
    }
}

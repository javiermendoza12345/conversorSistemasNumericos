package com.example.conversor.ui.icons;

import com.example.conversor.ui.support.Palette;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/** Moon in light mode (switch to dark), sun in dark mode (switch to light). */
public class ThemeIcon implements Icon {
    /** Creates the icon, which picks the moon or the sun each time it is painted. */
    public ThemeIcon() {}

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.ON_PRIMARY);
        if (Palette.isDark()) {
            g2.fill(new Ellipse2D.Float(x + 5, y + 5, 8, 8));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                double a = Math.PI / 4 * i;
                double cx = x + 9, cy = y + 9;
                g2.draw(new Line2D.Double(cx + Math.cos(a) * 6.5, cy + Math.sin(a) * 6.5,
                        cx + Math.cos(a) * 8.5, cy + Math.sin(a) * 8.5));
            }
        } else {
            Area moon = new Area(new Ellipse2D.Float(x + 2, y + 2, 14, 14));
            moon.subtract(new Area(new Ellipse2D.Float(x + 7, y - 1, 13, 13)));
            g2.fill(moon);
        }
        g2.dispose();
    }

    @Override public int getIconWidth() { return 18; }
    @Override public int getIconHeight() { return 18; }
}

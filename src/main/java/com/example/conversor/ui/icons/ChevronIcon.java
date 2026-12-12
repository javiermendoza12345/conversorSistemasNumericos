package com.example.conversor.ui.icons;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.function.Supplier;

/** Small downward chevron used by combo boxes and the language button. */
public class ChevronIcon implements Icon {
    private final Supplier<Color> color;

    /**
     * Creates the icon.
     *
     * @param color reads its color, so it follows the theme
     */
    public ChevronIcon(Supplier<Color> color) { this.color = color; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color.get());
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D p = new Path2D.Float();
        p.moveTo(x + 1, y + 1); p.lineTo(x + 6, y + 6); p.lineTo(x + 11, y + 1);
        g2.draw(p);
        g2.dispose();
    }

    @Override public int getIconWidth() { return 12; }
    @Override public int getIconHeight() { return 8; }
}

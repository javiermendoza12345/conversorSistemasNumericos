package com.example.conversor.ui.icons;

import javax.swing.Icon;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.util.function.Supplier;

/** Small filled circle used in the trace legend. */
public class DotIcon implements Icon {
    private final Supplier<Color> color;

    /**
     * Creates the icon.
     *
     * @param color reads its color, so it follows the theme
     */
    public DotIcon(Supplier<Color> color) { this.color = color; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color.get());
        g2.fill(new Ellipse2D.Float(x, y, 9, 9));
        g2.dispose();
    }

    @Override public int getIconWidth() { return 9; }
    @Override public int getIconHeight() { return 9; }
}

package com.example.conversor.ui.icons;

import com.example.conversor.ui.support.Palette;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/** Two opposite arrows, drawn so it does not depend on font glyph coverage. */
public class SwapIcon implements Icon {
    /** Creates the icon, painted in the theme's text color. */
    public SwapIcon() {}

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.PRIMARY);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D p = new Path2D.Float();
        // Top arrow pointing right
        p.moveTo(x + 2, y + 6); p.lineTo(x + 16, y + 6);
        p.moveTo(x + 12, y + 2); p.lineTo(x + 16, y + 6); p.lineTo(x + 12, y + 10);
        // Bottom arrow pointing left
        p.moveTo(x + 16, y + 14); p.lineTo(x + 2, y + 14);
        p.moveTo(x + 6, y + 10); p.lineTo(x + 2, y + 14); p.lineTo(x + 6, y + 18);
        g2.draw(p);
        g2.dispose();
    }

    @Override public int getIconWidth() { return 18; }
    @Override public int getIconHeight() { return 20; }
}

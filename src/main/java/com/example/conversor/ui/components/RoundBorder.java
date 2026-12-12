package com.example.conversor.ui.components;

import javax.swing.border.AbstractBorder;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import static com.example.conversor.ui.support.Palette.BORDER;
import static com.example.conversor.ui.support.Palette.PRIMARY;

/** Rounded text-field border that highlights on focus. */
public class RoundBorder extends AbstractBorder {
    /** Creates the border. */
    public RoundBorder() {}

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean focused = c.hasFocus();
        g2.setColor(focused ? PRIMARY : BORDER);
        g2.setStroke(new BasicStroke(focused ? 2f : 1f));
        g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, width - 2.5f, height - 2.5f, 10, 10));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) { return new Insets(8, 12, 8, 12); }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(8, 12, 8, 12);
        return insets;
    }
}

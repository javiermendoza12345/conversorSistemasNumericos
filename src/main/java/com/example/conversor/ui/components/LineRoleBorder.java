package com.example.conversor.ui.components;

import com.example.conversor.ui.support.Palette;

import javax.swing.border.AbstractBorder;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;

/** One-pixel border in the current palette's border color. */
public class LineRoleBorder extends AbstractBorder {
    /** Creates the border. */
    public LineRoleBorder() {}

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        g.setColor(Palette.BORDER);
        g.drawRect(x, y, width - 1, height - 1);
    }

    @Override
    public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(1, 1, 1, 1);
        return insets;
    }
}

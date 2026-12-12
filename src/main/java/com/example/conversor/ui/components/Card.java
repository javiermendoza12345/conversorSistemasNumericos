package com.example.conversor.ui.components;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

/** Panel painted as a rounded rectangle with an optional outline. */
public class Card extends JPanel {
    private Supplier<Color> fill;
    private Supplier<Color> line;
    private final int arc;

    /**
     * Creates the panel.
     *
     * @param fill reads the fill color, so it follows the theme
     * @param line reads the outline color, or null for no outline
     * @param arc  diameter of the rounded corners, in pixels
     */
    public Card(Supplier<Color> fill, Supplier<Color> line, int arc) {
        this.fill = fill;
        this.line = line;
        this.arc = arc;
        setOpaque(false);
    }

    /**
     * Changes the colors, e.g. to show an error.
     *
     * @param fill reads the fill color
     * @param line reads the outline color, or null for no outline
     */
    public void setColors(Supplier<Color> fill, Supplier<Color> line) {
        this.fill = fill;
        this.line = line;
        repaint();
    }

    @Override
    public Dimension getMaximumSize() {
        // Let BoxLayout stretch cards horizontally but keep their natural height
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill.get());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
        if (line != null) {
            g2.setColor(line.get());
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

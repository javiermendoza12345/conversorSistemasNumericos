package com.example.conversor.ui.components;

import com.example.conversor.ui.support.Fonts;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.fg;

/** Flat rounded button with hover feedback. */
public class FlatButton extends JButton {
    private final Supplier<Color> bg;
    private final Supplier<Color> bgHover;
    private final Supplier<Color> line;
    private boolean hover;

    /** {@return a button for the main action of a card, filled with the primary color} */
    public static FlatButton primary() {
        FlatButton b = new FlatButton(() -> PRIMARY, () -> PRIMARY_HOVER, null, () -> ON_PRIMARY);
        b.setFont(Fonts.ui(Font.BOLD, 15));
        b.setBorder(new EmptyBorder(11, 18, 11, 18));
        return b;
    }

    /** {@return a smaller outlined button for secondary actions} */
    public static FlatButton secondary() {
        FlatButton b = new FlatButton(() -> CARD, () -> HOVER_SOFT, () -> BORDER, () -> TEXT);
        b.setFont(Fonts.ui(Font.PLAIN, 13));
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        return b;
    }

    /** {@return a translucent white button for the gradient header} */
    public static FlatButton onHeader() {
        FlatButton b = new FlatButton(() -> new Color(255, 255, 255, 36), () -> new Color(255, 255, 255, 64),
                () -> new Color(255, 255, 255, 80), () -> ON_PRIMARY);
        b.setFont(Fonts.ui(Font.BOLD, 13));
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        return b;
    }

    /**
     * Creates a button with its own colors; the factories cover the usual cases.
     *
     * @param bg      reads the fill color
     * @param bgHover reads the fill color under the mouse or while pressed
     * @param line    reads the outline color, or null for no outline
     * @param fg      reads the text color
     */
    FlatButton(Supplier<Color> bg, Supplier<Color> bgHover, Supplier<Color> line, Supplier<Color> fg) {
        this.bg = bg;
        this.bgHover = bgHover;
        this.line = line;
        fg(this, fg);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fill = !isEnabled() ? HOVER_SOFT : (getModel().isPressed() || hover) ? bgHover.get() : bg.get();
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
        if (line != null) {
            g2.setColor(line.get());
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
        }
        if (isFocusOwner()) {
            g2.setColor(new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 120));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 10, 10));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

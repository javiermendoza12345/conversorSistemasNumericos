package com.example.conversor.ui.components;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

import static com.example.conversor.ui.support.Palette.MUTED;
import static com.example.conversor.ui.support.Palette.SCROLL_THUMB;

/** Thin scrollbar with a rounded thumb and no arrow buttons. */
public class ThemedScrollBarUI extends BasicScrollBarUI {
    private final Supplier<Color> track;

    /**
     * Creates the UI; install it with {@link javax.swing.JScrollBar#setUI}.
     *
     * @param track color of the track, or null for a transparent track
     */
    public ThemedScrollBarUI(Supplier<Color> track) { this.track = track; }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        c.setOpaque(false);
    }

    @Override protected JButton createDecreaseButton(int orientation) { return emptyButton(); }
    @Override protected JButton createIncreaseButton(int orientation) { return emptyButton(); }

    private static JButton emptyButton() {
        JButton b = new JButton();
        Dimension zero = new Dimension(0, 0);
        b.setPreferredSize(zero);
        b.setMinimumSize(zero);
        b.setMaximumSize(zero);
        return b;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(10, 48) : new Dimension(48, 10);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        if (track == null) return;
        g.setColor(track.get());
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isThumbRollover() || isDragging ? MUTED : SCROLL_THUMB);
        g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6));
        g2.dispose();
    }
}

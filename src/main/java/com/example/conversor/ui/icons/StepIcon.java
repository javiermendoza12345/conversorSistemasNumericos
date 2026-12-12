package com.example.conversor.ui.icons;

import com.example.conversor.ui.support.Palette;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/** Media-style icons for the step-through controls, drawn so they do not depend on font glyphs. */
public class StepIcon implements Icon {
    /** Which control the icon stands for. */
    public enum Kind {
        /** ⏮ first step */
        FIRST,
        /** ◀ previous step */
        PREV,
        /** ▶ next step */
        NEXT,
        /** ▶ start playing */
        PLAY,
        /** ⏸ pause playing */
        PAUSE
    }

    private Kind kind;

    /**
     * Creates the icon.
     *
     * @param kind the control it stands for
     */
    public StepIcon(Kind kind) { this.kind = kind; }

    /**
     * Changes the symbol, e.g. between play and pause; the button must be repainted.
     *
     * @param kind the control it stands for
     */
    public void setKind(Kind kind) { this.kind = kind; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? Palette.TEXT : Palette.MUTED);
        switch (kind) {
            case FIRST:
                g2.fillRect(x + 2, y + 2, 2, 10);
                g2.fill(triangle(x + 12, y + 2, x + 5, y + 7, x + 12, y + 12));
                break;
            case PREV:
                g2.fill(triangle(x + 10, y + 2, x + 3, y + 7, x + 10, y + 12));
                break;
            case NEXT:
                g2.fill(triangle(x + 4, y + 2, x + 11, y + 7, x + 4, y + 12));
                break;
            case PLAY:
                g2.fill(triangle(x + 3, y + 1, x + 12, y + 7, x + 3, y + 13));
                break;
            case PAUSE:
                g2.fillRect(x + 3, y + 2, 3, 10);
                g2.fillRect(x + 8, y + 2, 3, 10);
                break;
        }
        g2.dispose();
    }

    private static Path2D triangle(float x1, float y1, float x2, float y2, float x3, float y3) {
        Path2D p = new Path2D.Float();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        p.closePath();
        return p;
    }

    @Override public int getIconWidth() { return 14; }
    @Override public int getIconHeight() { return 14; }
}

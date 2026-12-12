package com.example.conversor.ui.trace;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.function.IntSupplier;

/**
 * Lays out the legend items in rows, wrapping when they do not fit. The last two components are a
 * separator and a hint that move together; the separator is hidden when the hint starts a new row.
 */
class LegendLayout implements LayoutManager {
    private static final int GAP = 16;
    private static final int SEPARATOR_GAP = 6;
    private static final int ROW_GAP = 4;

    // Width available to the legend. Its own width is stale while the window is being resized,
    // because the preferred height is asked before the new bounds are set.
    private final IntSupplier availableWidth;

    /**
     * Creates the layout.
     *
     * @param availableWidth gives the width the legend can use, from its up-to-date container
     */
    LegendLayout(IntSupplier availableWidth) { this.availableWidth = availableWidth; }

    @Override
    public void addLayoutComponent(String name, Component comp) {}

    @Override
    public void removeLayoutComponent(Component comp) {}

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets();
        int width = availableWidth.getAsInt() - in.left - in.right;
        // Before the first layout there is no width yet: ask for a single row
        Dimension d = arrange(parent, width > 0 ? width : Integer.MAX_VALUE, false);
        return new Dimension(d.width + in.left + in.right, d.height + in.top + in.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) { return preferredLayoutSize(parent); }

    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        arrange(parent, parent.getWidth() - in.left - in.right, true);
    }

    /** Places the components (when apply is set) and returns the size they need. */
    private Dimension arrange(Container parent, int width, boolean apply) {
        Insets in = parent.getInsets();
        int n = parent.getComponentCount();
        int x = 0, y = 0, rowHeight = 0, maxWidth = 0;
        for (int i = 0; i < n - 2; i++) {
            Dimension p = parent.getComponent(i).getPreferredSize();
            if (x > 0 && x + GAP + p.width > width) {
                y += rowHeight + ROW_GAP;
                x = 0;
                rowHeight = 0;
            }
            if (x > 0) x += GAP;
            if (apply) parent.getComponent(i).setBounds(in.left + x, in.top + y, p.width, p.height);
            x += p.width;
            rowHeight = Math.max(rowHeight, p.height);
            maxWidth = Math.max(maxWidth, x);
        }
        Component separator = parent.getComponent(n - 2);
        Component hint = parent.getComponent(n - 1);
        Dimension s = separator.getPreferredSize();
        Dimension h = hint.getPreferredSize();
        boolean inline = x == 0 || x + GAP + s.width + SEPARATOR_GAP + h.width <= width;
        if (inline && x > 0) {
            int sx = x + GAP;
            int hx = sx + s.width + SEPARATOR_GAP;
            if (apply) {
                separator.setVisible(true);
                separator.setBounds(in.left + sx, in.top + y, s.width, s.height);
                hint.setBounds(in.left + hx, in.top + y, h.width, h.height);
            }
            x = hx + h.width;
            rowHeight = Math.max(rowHeight, Math.max(s.height, h.height));
        } else {
            // The hint gets a row of its own, without the separator in front
            if (x > 0) {
                y += rowHeight + ROW_GAP;
                rowHeight = 0;
            }
            if (apply) {
                separator.setVisible(false);
                hint.setBounds(in.left, in.top + y, h.width, h.height);
            }
            x = h.width;
            rowHeight = Math.max(rowHeight, h.height);
        }
        maxWidth = Math.max(maxWidth, x);
        return new Dimension(maxWidth, y + rowHeight);
    }
}

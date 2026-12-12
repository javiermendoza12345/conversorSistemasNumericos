package com.example.conversor.ui.components;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

/** Panel that follows the viewport width so cards never scroll horizontally. */
public class ScrollablePanel extends JPanel implements Scrollable {
    /** Creates the panel with a FlowLayout; callers usually set their own. */
    public ScrollablePanel() {}

    @Override
    public Dimension getPreferredSize() {
        // With CardLayout, size to the visible tab only so a short tab does not scroll
        if (getLayout() instanceof CardLayout) {
            for (Component child : getComponents()) {
                if (child.isVisible()) return child.getPreferredSize();
            }
        }
        return super.getPreferredSize();
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 16; }
    @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return visibleRect.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}

package com.example.conversor.ui.components;

import com.example.conversor.ui.support.Fonts;
import com.example.conversor.ui.support.Themes;

import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import static com.example.conversor.ui.support.Palette.*;

/** Toggle button used as one segment of the operator selector, the tabs and the language list. */
public class SegmentButton extends JToggleButton {
    // Tabs are drawn without outline when not selected
    private boolean outlined = true;

    /**
     * Creates the segment, outlined and unselected.
     *
     * @param text its label
     */
    public SegmentButton(String text) {
        super(text);
        setFont(Fonts.ui(Font.BOLD, 18));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(4, 0, 4, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Themes.fg(this, () -> isSelected() ? ON_PRIMARY : TEXT);
        addItemListener(e -> Themes.restyle(this));
    }

    /**
     * Chooses whether the segment shows an outline while not selected.
     *
     * @param outlined false for tabs and menu items
     */
    public void setOutlined(boolean outlined) {
        this.outlined = outlined;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(isSelected() ? PRIMARY : getModel().isRollover() ? HOVER_SOFT : CARD);
        g2.fill(shape);
        if (outlined || isSelected()) {
            g2.setColor(isSelected() ? PRIMARY : BORDER);
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

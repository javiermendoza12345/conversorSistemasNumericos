package com.example.conversor.ui.components;

import com.example.conversor.ui.icons.ChevronIcon;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import static com.example.conversor.ui.support.Palette.FIELD_BG;
import static com.example.conversor.ui.support.Palette.MUTED;

/** Combo box UI that follows the palette (the Windows look ignores custom colors). */
public class ThemedComboUI extends BasicComboBoxUI {
    /** Creates the UI; install it with {@link javax.swing.JComboBox#setUI}. */
    public ThemedComboUI() {}

    @Override
    protected JButton createArrowButton() {
        JButton b = new JButton(new ChevronIcon(() -> MUTED));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(0, 0, 0, 0));
        return b;
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox) {
            @Override
            protected JScrollPane createScroller() {
                JScrollPane sp = super.createScroller();
                sp.getVerticalScrollBar().setUI(new ThemedScrollBarUI(() -> FIELD_BG));
                return sp;
            }
        };
        popup.setBorder(new LineRoleBorder());
        return popup;
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.getBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10));
        g2.dispose();
        super.paint(g, c);
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        // background already painted with rounded corners in paint()
    }

    @Override
    @SuppressWarnings("unchecked")
    public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        // Always draw the closed value with normal colors; focus is shown by the border
        Component c = comboBox.getRenderer().getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
        c.setFont(comboBox.getFont());
        c.setForeground(comboBox.getForeground());
        if (c instanceof JComponent) ((JComponent) c).setOpaque(false);
        currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
    }
}

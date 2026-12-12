package com.example.conversor.ui.components;

import com.example.conversor.ui.support.Fonts;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.fg;

/** Clickable list row with a main text on the left and a muted detail on the right. */
public class ListRow extends FlatButton {
    /**
     * Creates the row.
     *
     * @param text   main text, also shown as tooltip in case it is cut
     * @param detail muted text on the right, such as a time
     */
    public ListRow(String text, String detail) {
        super(() -> CARD, () -> HOVER_SOFT, () -> BORDER, () -> TEXT);
        setLayout(new BorderLayout(12, 0));
        setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel main = fg(new JLabel(text), () -> TEXT);
        main.setFont(Fonts.code(Font.PLAIN, 14));
        JLabel side = fg(new JLabel(detail), () -> MUTED);
        side.setFont(Fonts.ui(Font.PLAIN, 12));
        add(main, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        // The text may be cut with "..." in a narrow column
        setToolTipText(text);
    }

    @Override
    public Dimension getPreferredSize() {
        // Size from the labels: the button UI would only measure the (empty) button text
        return getLayout().preferredLayoutSize(this);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}

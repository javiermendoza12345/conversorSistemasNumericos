package com.example.conversor.ui.components;

import com.example.conversor.core.Bases;
import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.icons.DotIcon;
import com.example.conversor.ui.support.Fonts;
import com.example.conversor.ui.support.Texts;

import javax.swing.AbstractAction;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.util.function.Supplier;

import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.bg;
import static com.example.conversor.ui.support.Themes.fg;
import static com.example.conversor.ui.support.Themes.styleText;

/** Factories for the styled labels, fields and combos shared by the screens. */
public final class Widgets {
    private Widgets() {}

    /**
     * {@return a bold title label}
     *
     * @param key a key of messages.properties
     */
    public static JLabel heading(String key) {
        JLabel l = fg(new JLabel(), () -> TEXT);
        Texts.bind(l, key);
        l.setFont(Fonts.ui(Font.BOLD, 18));
        return l;
    }

    /**
     * {@return a label for a field}
     *
     * @param key a key of messages.properties
     */
    public static JLabel fieldLabel(String key) {
        JLabel l = fg(new JLabel(), () -> TEXT);
        Texts.bind(l, key);
        l.setFont(Fonts.ui(Font.BOLD, 13));
        return l;
    }

    /**
     * {@return a small muted label with help text}
     *
     * @param key a key of messages.properties
     */
    public static JLabel hint(String key) {
        JLabel l = fg(new JLabel(), () -> MUTED);
        Texts.bind(l, key);
        l.setFont(Fonts.ui(Font.PLAIN, 12));
        return l;
    }

    /**
     * {@return a hint with a colored dot, for the trace legend}
     *
     * @param key   a key of messages.properties
     * @param color reads the dot color
     */
    public static JLabel legendItem(String key, Supplier<Color> color) {
        JLabel l = hint(key);
        l.setIcon(new DotIcon(color));
        l.setIconTextGap(6);
        return l;
    }

    /**
     * {@return a secondary button showing only an icon, with a translated tooltip}
     *
     * @param icon   the icon
     * @param tipKey a key of messages.properties for the tooltip
     */
    public static FlatButton iconButton(Icon icon, String tipKey) {
        FlatButton b = FlatButton.secondary();
        b.setIcon(icon);
        b.setBorder(new EmptyBorder(7, 10, 7, 10));
        Texts.bindTip(b, tipKey);
        return b;
    }

    /** {@return a rounded field with the monospaced font, for numbers} */
    public static JTextField numberField() {
        JTextField f = new RoundField();
        f.setFont(Fonts.code(Font.PLAIN, 17));
        fg(f, () -> TEXT);
        bg(f, () -> FIELD_BG);
        styleText(f);
        f.setBorder(new RoundBorder());
        return f;
    }

    /**
     * {@return a selector of the bases 2..36, showing the name of the common ones (e.g. "16 (F) · Hexadecimal")}
     *
     * @param selectedBase the base selected at first
     */
    public static JComboBox<Integer> baseCombo(int selectedBase) {
        Integer[] bases = new Integer[Bases.MAX - Bases.MIN + 1];
        for (int i = 0; i < bases.length; i++) bases[i] = i + Bases.MIN;
        JComboBox<Integer> combo = new JComboBox<>(bases);
        // Custom UI first: installing a UI resets opacity and border
        combo.setUI(new ThemedComboUI());
        combo.setOpaque(false);
        combo.setBorder(new RoundBorder());
        combo.setEditable(false);
        combo.setSelectedItem(selectedBase);
        combo.setMaximumRowCount(14);
        combo.setFont(Fonts.ui(Font.PLAIN, 14));
        fg(combo, () -> TEXT);
        bg(combo, () -> FIELD_BG);
        combo.setPreferredSize(new Dimension(120, 40));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    int base = (Integer) value;
                    String name = Messages.get("base." + base);
                    lbl.setText(name.startsWith("base.") ? Bases.displayName(base) : Bases.displayName(base) + " · " + name);
                }
                // index -1 is the value shown in the closed combo, padded by the combo border
                lbl.setOpaque(index >= 0);
                lbl.setBackground(isSelected ? PRIMARY : FIELD_BG);
                lbl.setForeground(isSelected ? ON_PRIMARY : TEXT);
                lbl.setBorder(index >= 0 ? new EmptyBorder(6, 10, 6, 10) : new EmptyBorder(0, 0, 0, 0));
                return lbl;
            }
        });
        return combo;
    }

    /**
     * {@return a panel that keeps the card at its natural height when CardLayout stretches the tab content}
     *
     * @param card the card
     */
    public static JPanel topAligned(JComponent card) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(card, BorderLayout.NORTH);
        return p;
    }

    /**
     * Runs the action when the key is pressed while the component has focus.
     *
     * @param c      the component
     * @param key    a {@link KeyStroke#getKeyStroke(String)} description, e.g. "SPACE"
     * @param action what to run
     */
    public static void bindKey(JComponent c, String key, Runnable action) {
        c.getInputMap().put(KeyStroke.getKeyStroke(key), key);
        c.getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    /**
     * Copies text to the system clipboard; null or empty text is ignored.
     *
     * @param text the text
     */
    public static void copyToClipboard(String text) {
        if (text == null || text.isEmpty()) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
    }
}

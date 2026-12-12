package com.example.conversor.ui.support;

import com.example.conversor.ui.components.LineRoleBorder;

import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.util.function.Supplier;

import static com.example.conversor.ui.support.Palette.*;

/**
 * Light/dark theme switching. Components register a color role (a Supplier reading the
 * {@link Palette}), and {@link #restyle} re-applies every role after the palette changes.
 */
public final class Themes {
    // Client property keys holding a Supplier<Color>, re-applied when the theme changes
    private static final String THEME_FG = "theme.fg";
    private static final String THEME_BG = "theme.bg";

    private Themes() {}

    /**
     * Loads a theme into the {@link Palette} and the tooltip defaults. Visible components change with
     * {@link #restyle}.
     *
     * @param dark true for the dark theme, false for the light one
     */
    public static void apply(boolean dark) {
        Palette.load(dark);
        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new LineRoleBorder());
    }

    /**
     * Gives a component a text color role, applied now and after every theme change.
     *
     * @param <T>   the component type
     * @param c     the component
     * @param color reads its color from the {@link Palette}
     * @return c, for chaining
     */
    public static <T extends JComponent> T fg(T c, Supplier<Color> color) {
        c.putClientProperty(THEME_FG, color);
        c.setForeground(color.get());
        return c;
    }

    /**
     * Gives a component a background color role, applied now and after every theme change.
     *
     * @param <T>   the component type
     * @param c     the component
     * @param color reads its color from the {@link Palette}
     * @return c, for chaining
     */
    public static <T extends JComponent> T bg(T c, Supplier<Color> color) {
        c.putClientProperty(THEME_BG, color);
        c.setBackground(color.get());
        return c;
    }

    /**
     * Colors the caret and the selection of a text component with the current theme.
     *
     * @param t the text component
     */
    public static void styleText(JTextComponent t) {
        t.setCaretColor(PRIMARY);
        t.setSelectionColor(PRIMARY_LINE);
        t.setSelectedTextColor(TEXT);
    }

    /**
     * Re-applies the color roles of a component tree after switching between light and dark mode,
     * and tells each {@link Themeable} about it.
     *
     * @param comp the root of the tree
     */
    @SuppressWarnings("unchecked")
    public static void restyle(Component comp) {
        if (comp instanceof JComponent) {
            JComponent jc = (JComponent) comp;
            Object f = jc.getClientProperty(THEME_FG);
            if (f instanceof Supplier) jc.setForeground(((Supplier<Color>) f).get());
            Object b = jc.getClientProperty(THEME_BG);
            if (b instanceof Supplier) jc.setBackground(((Supplier<Color>) b).get());
            if (jc instanceof JTextComponent) styleText((JTextComponent) jc);
            if (jc instanceof Themeable) ((Themeable) jc).themeChanged();
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) restyle(child);
        }
        comp.repaint();
    }
}

package com.example.conversor.ui.support;

import com.example.conversor.core.Bases;
import com.example.conversor.i18n.Messages;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;

/**
 * Binds components to message keys so their texts can be refreshed when the language changes.
 */
public final class Texts {
    // Client property keys used to refresh texts when the language changes
    private static final String I18N = "i18n";
    private static final String I18N_TIP = "i18n.tip";
    private static final String ALLOWED_FOR = "allowed.for";
    // Runnable that rebuilds a component's dynamic text when the language changes
    private static final String I18N_REFRESH = "i18n.refresh";

    private Texts() {}

    /**
     * Text of a label or button.
     *
     * @param c   a label or button
     * @param key a key of messages.properties
     */
    public static void bind(JComponent c, String key) { c.putClientProperty(I18N, key); }

    /**
     * Tooltip of a component.
     *
     * @param c   any component
     * @param key a key of messages.properties
     */
    public static void bindTip(JComponent c, String key) { c.putClientProperty(I18N_TIP, key); }

    /**
     * Appends the digits allowed by the base selected in the combo to the bound text, and updates it
     * whenever the selection changes.
     *
     * @param c     a label already bound with {@link #bind}
     * @param combo the base selector
     */
    public static void bindAllowedChars(JComponent c, JComboBox<Integer> combo) {
        c.putClientProperty(ALLOWED_FOR, combo);
        combo.addActionListener(e -> apply(c));
    }

    /**
     * Text built by code (e.g. with numbers in it), rebuilt by the given action.
     *
     * @param c       the component that owns the text
     * @param refresh rebuilds it in the current language
     */
    public static void bindRefresh(JComponent c, Runnable refresh) { c.putClientProperty(I18N_REFRESH, refresh); }

    /**
     * Walks the component tree and sets the texts and tooltips of every bound component in the
     * current language.
     *
     * @param comp the root of the tree; null does nothing
     */
    public static void apply(Component comp) {
        if (comp == null) return;
        if (comp instanceof JComponent) {
            JComponent jc = (JComponent) comp;
            Object key = jc.getClientProperty(I18N);
            if (key != null) {
                String text = Messages.get((String) key);
                Object combo = jc.getClientProperty(ALLOWED_FOR);
                if (combo instanceof JComboBox) {
                    text += Bases.allowedRange((Integer) ((JComboBox<?>) combo).getSelectedItem());
                }
                if (jc instanceof JLabel) ((JLabel) jc).setText(text);
                else if (jc instanceof AbstractButton) ((AbstractButton) jc).setText(text);
            }
            Object refresh = jc.getClientProperty(I18N_REFRESH);
            if (refresh instanceof Runnable) ((Runnable) refresh).run();
            Object tip = jc.getClientProperty(I18N_TIP);
            if (tip != null) jc.setToolTipText(Messages.get((String) tip));
            if (jc instanceof JComboBox) jc.repaint();
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) apply(child);
        }
    }
}

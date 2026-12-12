package com.example.conversor.ui.components;

import com.example.conversor.core.Bases;

import javax.swing.JComboBox;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.Toolkit;

/**
 * Restricts a field to the characters valid for the base selected in a combo, in upper case.
 * Invalid input is rejected with a beep.
 */
public class BaseInputFilter extends DocumentFilter {
    private final JComboBox<Integer> baseList;

    private BaseInputFilter(JComboBox<Integer> baseList) { this.baseList = baseList; }

    /**
     * Filters a field from now on. Text already in it is not checked.
     *
     * @param field    the number field
     * @param baseList the selector of the base its digits must belong to
     */
    public static void install(JTextComponent field, JComboBox<Integer> baseList) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new BaseInputFilter(baseList));
    }

    private int selectedBase() {
        Object sel = baseList.getSelectedItem();
        return sel instanceof Integer ? (Integer) sel : 10;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attrs) throws BadLocationException {
        StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
        sb.insert(offset, string);
        if (Bases.isValidPartial(sb.toString(), selectedBase())) {
            super.insertString(fb, offset, string.toUpperCase(), attrs);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
        sb.replace(offset, offset + length, text == null ? "" : text);
        if (Bases.isValidPartial(sb.toString(), selectedBase())) {
            super.replace(fb, offset, length, text == null ? null : text.toUpperCase(), attrs);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }
}

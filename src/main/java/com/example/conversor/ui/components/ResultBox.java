package com.example.conversor.ui.components;

import com.example.conversor.ui.support.Fonts;
import com.example.conversor.ui.support.Texts;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.function.Supplier;

import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.fg;
import static com.example.conversor.ui.support.Themes.styleText;

/** Box that shows the last result (with copy button) or an error message. */
public class ResultBox extends Card {
    private final JLabel caption = new JLabel();
    private final JTextField value = new JTextField("—");
    private final JLabel baseTag = new JLabel();
    private final FlatButton copyBtn = FlatButton.secondary();
    private String result;
    // Shown error, looked up again when the language changes
    private Supplier<String> error;

    /** Creates an empty box. */
    public ResultBox() {
        super(() -> PRIMARY_SOFT, () -> PRIMARY_LINE, 12);
        setLayout(new BorderLayout(10, 2));
        setBorder(new EmptyBorder(8, 14, 8, 10));
        Texts.bind(caption, "result.caption");
        caption.setFont(Fonts.ui(Font.BOLD, 11));
        fg(caption, () -> ACCENT_TEXT);
        value.setEditable(false);
        value.setOpaque(false);
        value.setBorder(null);
        styleText(value);
        baseTag.setFont(Fonts.ui(Font.PLAIN, 12));
        fg(baseTag, () -> MUTED);
        Texts.bind(copyBtn, "button.copy");
        copyBtn.setEnabled(false);
        copyBtn.addActionListener(e -> Widgets.copyToClipboard(result));
        Texts.bindRefresh(this, () -> { if (error != null) value.setText(error.get()); });

        JPanel valueRow = new JPanel(new BorderLayout(8, 0));
        valueRow.setOpaque(false);
        valueRow.add(value, BorderLayout.CENTER);
        valueRow.add(baseTag, BorderLayout.EAST);
        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(caption, BorderLayout.NORTH);
        text.add(valueRow, BorderLayout.CENTER);
        add(text, BorderLayout.CENTER);
        JPanel btnWrap = new JPanel(new GridBagLayout());
        btnWrap.setOpaque(false);
        btnWrap.add(copyBtn);
        add(btnWrap, BorderLayout.EAST);
        clear();
    }

    /** {@return the result shown, or null when the box is empty or shows an error} */
    public String lastResult() { return result; }

    /** Empties the box, showing "—". */
    public void clear() {
        result = null;
        error = null;
        setColors(() -> PRIMARY_SOFT, () -> PRIMARY_LINE);
        value.setFont(Fonts.code(Font.BOLD, 22));
        fg(value, () -> MUTED);
        value.setText("—");
        baseTag.setText("");
        copyBtn.setEnabled(false);
    }

    /**
     * Shows a result, which the copy button then copies.
     *
     * @param res  the number
     * @param base its base, shown next to it
     */
    public void showResult(String res, int base) {
        result = res;
        error = null;
        setColors(() -> PRIMARY_SOFT, () -> PRIMARY_LINE);
        value.setFont(Fonts.code(Font.BOLD, 22));
        fg(value, () -> ACCENT_TEXT);
        value.setText(res);
        value.setCaretPosition(0);
        baseTag.setText("base " + base);
        copyBtn.setEnabled(true);
    }

    /**
     * Shows an error whose text does not change with the language.
     *
     * @param msg the message
     */
    public void showError(String msg) { showError(() -> msg); }

    /**
     * Shows an error, looking its text up again when the language changes.
     *
     * @param message gives the message in the current language
     */
    public void showError(Supplier<String> message) {
        result = null;
        error = message;
        setColors(() -> ERROR_SOFT, () -> ERROR_LINE);
        value.setFont(Fonts.ui(Font.PLAIN, 14));
        fg(value, () -> ERROR_FG);
        value.setText(message.get());
        value.setCaretPosition(0);
        baseTag.setText("");
        copyBtn.setEnabled(false);
    }
}

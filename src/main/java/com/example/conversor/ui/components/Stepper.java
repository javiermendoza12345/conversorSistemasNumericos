package com.example.conversor.ui.components;

import com.example.conversor.ui.support.Fonts;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.IntConsumer;

import static com.example.conversor.ui.support.Palette.TEXT;
import static com.example.conversor.ui.support.Themes.fg;

/** "− value +" control for a whole number within a range. */
public class Stepper extends JPanel {
    private final int min;
    private final int max;
    private final FlatButton minus = FlatButton.secondary();
    private final FlatButton plus = FlatButton.secondary();
    private final JLabel valueLabel = fg(new JLabel("", SwingConstants.CENTER), () -> TEXT);
    private int value;
    private IntConsumer onChange = v -> {};

    /**
     * Creates the control.
     *
     * @param min   smallest value
     * @param max   largest value
     * @param value initial value, clamped to the range
     */
    public Stepper(int min, int max, int value) {
        super(new BorderLayout(6, 0));
        this.min = min;
        this.max = max;
        setOpaque(false);
        minus.setText("−");
        plus.setText("+");
        for (FlatButton b : new FlatButton[] {minus, plus}) {
            b.setFont(Fonts.ui(Font.BOLD, 15));
            b.setBorder(new EmptyBorder(5, 12, 5, 12));
        }
        valueLabel.setFont(Fonts.code(Font.BOLD, 16));
        // Wide enough for two digits so the buttons do not move
        valueLabel.setPreferredSize(new Dimension(34, valueLabel.getPreferredSize().height));
        minus.addActionListener(e -> change(this.value - 1));
        plus.addActionListener(e -> change(this.value + 1));
        add(minus, BorderLayout.WEST);
        add(valueLabel, BorderLayout.CENTER);
        add(plus, BorderLayout.EAST);
        setValue(value);
    }

    /**
     * Called with the new value when the user changes it.
     *
     * @param onChange the listener; replaces the previous one
     */
    public void setOnChange(IntConsumer onChange) { this.onChange = onChange; }

    /** {@return the value shown} */
    public int getValue() { return value; }

    /**
     * Shows a value without notifying the change listener.
     *
     * @param v the value, clamped to the range
     */
    public void setValue(int v) {
        value = Math.max(min, Math.min(max, v));
        valueLabel.setText(String.valueOf(value));
        minus.setEnabled(value > min);
        plus.setEnabled(value < max);
    }

    /**
     * Tooltip for the whole control, including its buttons.
     *
     * @param text the tooltip
     */
    public void setTips(String text) {
        setToolTipText(text);
        minus.setToolTipText(text);
        plus.setToolTipText(text);
        valueLabel.setToolTipText(text);
    }

    private void change(int v) {
        int old = value;
        setValue(v);
        if (value != old) onChange.accept(value);
    }
}

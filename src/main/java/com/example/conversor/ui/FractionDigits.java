package com.example.conversor.ui;

import com.example.conversor.core.Converter;
import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.components.Stepper;
import com.example.conversor.ui.components.Widgets;
import com.example.conversor.ui.support.Texts;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Maximum number of fractional digits in results, shared by the Conversion and Operations tabs.
 * Listeners run whenever the value changes.
 */
class FractionDigits {
    static final int MIN = 1;
    // Internal calculations keep 50 significant digits, so more digits would not be meaningful
    static final int MAX = 50;

    private int value = Converter.DEFAULT_FRACTION_DIGITS;
    private final List<Runnable> listeners = new ArrayList<>();

    int get() { return value; }

    void set(int v) {
        int clamped = Math.max(MIN, Math.min(MAX, v));
        if (clamped == value) return;
        value = clamped;
        for (Runnable r : listeners) r.run();
    }

    void addListener(Runnable r) { listeners.add(r); }

    /** Labeled "− n +" row that edits this value and follows changes made from the other tab. */
    JComponent createControl() {
        Stepper stepper = new Stepper(MIN, MAX, value);
        stepper.setOnChange(this::set);
        addListener(() -> stepper.setValue(value));
        Texts.bindRefresh(stepper, () -> stepper.setTips(Messages.get("tip.fracDigits")));
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(Widgets.fieldLabel("label.fracDigits"), BorderLayout.CENTER);
        row.add(stepper, BorderLayout.EAST);
        return row;
    }
}

package com.example.conversor.ui;

import com.example.conversor.core.Bases;
import com.example.conversor.core.Converter;
import com.example.conversor.core.Trace;
import com.example.conversor.history.History;
import com.example.conversor.history.HistoryEntry;
import com.example.conversor.ui.components.BaseInputFilter;
import com.example.conversor.ui.components.Card;
import com.example.conversor.ui.components.FlatButton;
import com.example.conversor.ui.components.ResultBox;
import com.example.conversor.ui.icons.SwapIcon;
import com.example.conversor.ui.support.Texts;
import com.example.conversor.ui.trace.TracePanel;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Map;

import static com.example.conversor.ui.components.Widgets.*;
import static com.example.conversor.ui.support.Palette.BORDER;
import static com.example.conversor.ui.support.Palette.CARD;

/** "Conversión" tab: a number, its base and the target base. */
public class ConversionPanel extends Card {
    private final JTextField inputField = numberField();
    private final JComboBox<Integer> fromBaseList = baseCombo(2);
    private final JComboBox<Integer> toBaseList = baseCombo(10);
    private final ResultBox convResult = new ResultBox();
    private final TracePanel trace;
    private final History history;
    private final FractionDigits fractionDigits;

    /**
     * Creates the tab.
     *
     * @param trace          where each conversion shows its steps
     * @param history        receives each conversion done from this tab
     * @param fractionDigits the digit limit shared with the Operations tab
     */
    public ConversionPanel(TracePanel trace, History history, FractionDigits fractionDigits) {
        super(() -> CARD, () -> BORDER, 16);
        this.trace = trace;
        this.history = history;
        this.fractionDigits = fractionDigits;
        fromBaseList.setName("list.from");
        toBaseList.setName("list.to");
        JLabel allowedTopLabel = hint("allowed.top");
        Texts.bindAllowedChars(allowedTopLabel, fromBaseList);
        FlatButton swapBtn = FlatButton.secondary();
        swapBtn.setIcon(new SwapIcon());
        swapBtn.setBorder(new EmptyBorder(8, 10, 8, 10));
        Texts.bindTip(swapBtn, "tip.swap");
        FlatButton convertBtn = FlatButton.primary();
        Texts.bind(convertBtn, "button.convert");

        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(16, 20, 18, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridwidth = 3; c.weightx = 1;
        c.gridy = 2; c.insets = new Insets(0, 0, 4, 0); add(fieldLabel("label.number"), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 4, 0); add(inputField, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 12, 0); add(allowedTopLabel, c);
        c.gridwidth = 1; c.gridy = 5; c.insets = new Insets(0, 0, 4, 0);
        c.gridx = 0; c.weightx = 0.5; add(fieldLabel("label.baseOrigin"), c);
        c.gridx = 2; add(fieldLabel("label.baseDest"), c);
        c.gridy = 6; c.insets = new Insets(0, 0, 0, 0);
        c.gridx = 0; add(fromBaseList, c);
        c.gridx = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE; c.insets = new Insets(0, 8, 0, 8); add(swapBtn, c);
        c.gridx = 2; c.weightx = 0.5; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(0, 0, 0, 0); add(toBaseList, c);
        c.gridx = 0; c.gridwidth = 3; c.weightx = 1;
        c.gridy = 7; c.insets = new Insets(14, 0, 0, 0); add(fractionDigits.createControl(), c);
        c.gridy = 8; c.insets = new Insets(14, 0, 12, 0); add(convertBtn, c);
        c.gridy = 9; c.insets = new Insets(0, 0, 0, 0); add(convResult, c);

        BaseInputFilter.install(inputField, fromBaseList);
        convertBtn.addActionListener(e -> convert(true));
        inputField.addActionListener(e -> convert(true));
        swapBtn.addActionListener(e -> swapBases());
        // A shown result follows the digit limit; only the visible tab recalculates, as it owns the trace
        fractionDigits.addListener(() -> {
            if (isShowing() && convResult.lastResult() != null) convert(false);
        });
    }

    /** Moves the keyboard focus to the first number field. */
    public void focusInput() { inputField.requestFocusInWindow(); }

    /**
     * Adds the inputs (and whether a result is shown) to the state saved on exit.
     *
     * @param state the values to save, keyed by setting
     */
    public void saveState(Map<String, String> state) {
        state.put("conv.value", inputField.getText());
        state.put("conv.from", String.valueOf(fromBaseList.getSelectedItem()));
        state.put("conv.to", String.valueOf(toBaseList.getSelectedItem()));
        state.put("conv.computed", String.valueOf(convResult.lastResult() != null));
    }

    /**
     * Restores the saved inputs; returns whether a result was shown, so it can be recalculated.
     *
     * @param state the values read from the config
     * @return whether a result was shown when the state was saved
     */
    public boolean restoreState(Map<String, String> state) {
        selectBase(fromBaseList, state.get("conv.from"));
        selectBase(toBaseList, state.get("conv.to"));
        // Set after the bases: the field only accepts digits of the origin base
        String value = state.get("conv.value");
        if (value != null) inputField.setText(value);
        return "true".equals(state.get("conv.computed"));
    }

    /**
     * Fills in a conversion from the history and runs it again.
     *
     * @param e a conversion entry
     */
    public void load(HistoryEntry e) {
        inputField.setText("");
        fromBaseList.setSelectedItem(e.baseA());
        toBaseList.setSelectedItem(e.resultBase());
        inputField.setText(e.a());
        convert(false);
    }

    /** Recalculates the current inputs without adding them to the history. */
    public void recalculate() { convert(false); }

    private void convert(boolean record) {
        try {
            String value = inputField.getText().trim();
            Integer fSel = (Integer) fromBaseList.getSelectedItem();
            Integer tSel = (Integer) toBaseList.getSelectedItem();
            if (fSel == null || tSel == null) throw new UserError("error.selectBases");
            int f = fSel;
            int t = tSel;
            if (!Bases.isValid(value, f)) throw new UserError("error.invalidNumberForBase", f);
            Trace steps = new Trace();
            String res = Converter.convert(value, f, t, steps, fractionDigits.get());
            trace.show(steps, "final", res);
            convResult.showResult(res, t);
            if (record) history.add(HistoryEntry.conversion(System.currentTimeMillis(), value, f, t, res));
        } catch (Exception ex) {
            trace.showError(UserError.messageOf(ex));
            convResult.showError(UserError.messageOf(ex));
        }
    }

    // Swap origin/destination; the last result becomes the new input
    private void swapBases() {
        Object from = fromBaseList.getSelectedItem();
        String lastResult = convResult.lastResult();
        fromBaseList.setSelectedItem(toBaseList.getSelectedItem());
        toBaseList.setSelectedItem(from);
        if (lastResult != null) {
            inputField.setText(lastResult);
            convResult.clear();
        }
        inputField.requestFocusInWindow();
    }

    /**
     * Selects a saved base, ignoring values that are missing or out of range.
     *
     * @param combo a base selector
     * @param saved the base as saved in the config, or null
     */
    static void selectBase(JComboBox<Integer> combo, String saved) {
        try {
            int base = Integer.parseInt(saved);
            if (base >= Bases.MIN && base <= Bases.MAX) combo.setSelectedItem(base);
        } catch (NumberFormatException ignore) {}
    }
}

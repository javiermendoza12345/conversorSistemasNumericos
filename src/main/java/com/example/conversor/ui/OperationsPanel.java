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
import com.example.conversor.ui.components.SegmentButton;
import com.example.conversor.ui.support.Texts;
import com.example.conversor.ui.trace.TracePanel;

import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Collections;
import java.util.Map;

import static com.example.conversor.ui.components.Widgets.*;
import static com.example.conversor.ui.support.Palette.BORDER;
import static com.example.conversor.ui.support.Palette.CARD;

/** "Operaciones" tab: A op B, each in its own base, with the result in a third base. */
public class OperationsPanel extends Card {
    private final JTextField aField = numberField();
    private final JComboBox<Integer> baseAList = baseCombo(10);
    private final JTextField bField = numberField();
    private final JComboBox<Integer> baseBList = baseCombo(10);
    private final JComboBox<Integer> resultBaseList = baseCombo(10);
    private final ButtonGroup opGroup = new ButtonGroup();
    private final ResultBox opResult = new ResultBox();
    private final TracePanel trace;
    private final History history;
    private final FractionDigits fractionDigits;

    /**
     * Creates the tab.
     *
     * @param trace          where each operation shows its steps
     * @param history        receives each operation done from this tab
     * @param fractionDigits the digit limit shared with the Conversion tab
     */
    public OperationsPanel(TracePanel trace, History history, FractionDigits fractionDigits) {
        super(() -> CARD, () -> BORDER, 16);
        this.trace = trace;
        this.history = history;
        this.fractionDigits = fractionDigits;
        baseAList.setName("list.A");
        baseBList.setName("list.B");
        resultBaseList.setName("list.result");
        JLabel allowedALabel = hint("allowed.a");
        Texts.bindAllowedChars(allowedALabel, baseAList);
        JLabel allowedBLabel = hint("allowed.b");
        Texts.bindAllowedChars(allowedBLabel, baseBList);
        JLabel allowedRLabel = hint("allowed.result");
        Texts.bindAllowedChars(allowedRLabel, resultBaseList);

        // Operator selector as a segmented control
        JPanel opSegment = new JPanel(new GridLayout(1, 4, 6, 0));
        opSegment.setOpaque(false);
        String[][] ops = {{"+", "+"}, {"-", "−"}, {"*", "×"}, {"/", "÷"}};
        for (String[] op : ops) {
            SegmentButton b = new SegmentButton(op[1]);
            b.setActionCommand(op[0]);
            b.setSelected(op[0].equals("+"));
            opGroup.add(b);
            opSegment.add(b);
        }
        FlatButton opBtn = FlatButton.primary();
        Texts.bind(opBtn, "button.calc");

        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(14, 20, 14, 20));
        GridBagConstraints r = new GridBagConstraints();
        r.fill = GridBagConstraints.HORIZONTAL;
        r.gridx = 0; r.gridwidth = 2; r.weightx = 1;
        addOperandRows(r, 2, "label.A", "label.baseA", aField, baseAList, allowedALabel);
        r.gridx = 0; r.gridwidth = 2; r.weightx = 1;
        r.gridy = 5; r.insets = new Insets(0, 0, 4, 0); add(fieldLabel("label.op"), r);
        r.gridy = 6; r.insets = new Insets(0, 0, 6, 0); add(opSegment, r);
        addOperandRows(r, 7, "label.B", "label.baseB", bField, baseBList, allowedBLabel);
        r.gridx = 0; r.gridwidth = 1; r.weightx = 0.65; r.gridy = 10; r.insets = new Insets(0, 0, 4, 8);
        add(fieldLabel("label.resultBase"), r);
        r.gridx = 1; r.weightx = 0.35; r.insets = new Insets(0, 0, 4, 0);
        add(resultBaseList, r);
        r.gridx = 0; r.gridwidth = 2; r.weightx = 1;
        r.gridy = 11; r.insets = new Insets(0, 0, 0, 0); add(allowedRLabel, r);
        r.gridy = 12; r.insets = new Insets(8, 0, 0, 0); add(fractionDigits.createControl(), r);
        r.gridy = 13; r.insets = new Insets(10, 0, 8, 0); add(opBtn, r);
        r.gridy = 14; r.insets = new Insets(0, 0, 0, 0); add(opResult, r);

        BaseInputFilter.install(aField, baseAList);
        BaseInputFilter.install(bField, baseBList);
        opBtn.addActionListener(e -> calculate(true));
        aField.addActionListener(e -> calculate(true));
        bField.addActionListener(e -> calculate(true));
        // A shown result follows the digit limit; only the visible tab recalculates, as it owns the trace
        fractionDigits.addListener(() -> {
            if (isShowing() && opResult.lastResult() != null) calculate(false);
        });
    }

    /** Moves the keyboard focus to the first number field. */
    public void focusInput() { aField.requestFocusInWindow(); }

    /**
     * Adds the inputs, bases and operator (and whether a result is shown) to the state saved on exit.
     *
     * @param state the values to save, keyed by setting
     */
    public void saveState(Map<String, String> state) {
        state.put("op.a", aField.getText());
        state.put("op.baseA", String.valueOf(baseAList.getSelectedItem()));
        state.put("op.b", bField.getText());
        state.put("op.baseB", String.valueOf(baseBList.getSelectedItem()));
        state.put("op.resultBase", String.valueOf(resultBaseList.getSelectedItem()));
        state.put("op.operator", opGroup.getSelection().getActionCommand());
        state.put("op.computed", String.valueOf(opResult.lastResult() != null));
    }

    /**
     * Restores the saved inputs; returns whether a result was shown, so it can be recalculated.
     *
     * @param state the values read from the config
     * @return whether a result was shown when the state was saved
     */
    public boolean restoreState(Map<String, String> state) {
        ConversionPanel.selectBase(baseAList, state.get("op.baseA"));
        ConversionPanel.selectBase(baseBList, state.get("op.baseB"));
        ConversionPanel.selectBase(resultBaseList, state.get("op.resultBase"));
        selectOperator(state.get("op.operator"));
        // Set after the bases: each field only accepts digits of its base
        if (state.get("op.a") != null) aField.setText(state.get("op.a"));
        if (state.get("op.b") != null) bField.setText(state.get("op.b"));
        return "true".equals(state.get("op.computed"));
    }

    /**
     * Fills in an operation from the history and runs it again.
     *
     * @param e an operation entry
     */
    public void load(HistoryEntry e) {
        aField.setText("");
        bField.setText("");
        baseAList.setSelectedItem(e.baseA());
        baseBList.setSelectedItem(e.baseB());
        resultBaseList.setSelectedItem(e.resultBase());
        selectOperator(String.valueOf(e.op()));
        aField.setText(e.a());
        bField.setText(e.b());
        calculate(false);
    }

    /** Recalculates the current inputs without adding them to the history. */
    public void recalculate() { calculate(false); }

    private void selectOperator(String command) {
        if (command == null) return;
        for (AbstractButton b : Collections.list(opGroup.getElements())) {
            if (b.getActionCommand().equals(command)) b.setSelected(true);
        }
    }

    // Adds "label / base label", "field / base combo" and the allowed-chars hint starting at the given row
    private void addOperandRows(GridBagConstraints r, int row, String labelKey, String baseKey,
                                JTextField field, JComboBox<Integer> combo, JLabel allowed) {
        r.gridwidth = 1;
        r.gridy = row; r.insets = new Insets(0, 0, 4, 8);
        r.gridx = 0; r.weightx = 0.65; add(fieldLabel(labelKey), r);
        r.gridx = 1; r.weightx = 0.35; r.insets = new Insets(0, 0, 4, 0); add(fieldLabel(baseKey), r);
        r.gridy = row + 1; r.insets = new Insets(0, 0, 4, 8);
        r.gridx = 0; r.weightx = 0.65; add(field, r);
        r.gridx = 1; r.weightx = 0.35; r.insets = new Insets(0, 0, 4, 0); add(combo, r);
        r.gridy = row + 2; r.gridx = 0; r.gridwidth = 2; r.weightx = 1; r.insets = new Insets(0, 0, 6, 0);
        add(allowed, r);
    }

    private void calculate(boolean record) {
        try {
            String a = aField.getText().trim();
            String b = bField.getText().trim();
            Integer bAVal = (Integer) baseAList.getSelectedItem();
            Integer bBVal = (Integer) baseBList.getSelectedItem();
            Integer bRVal = (Integer) resultBaseList.getSelectedItem();
            if (bAVal == null || bBVal == null || bRVal == null) throw new UserError("error.selectBases");
            int bA = bAVal;
            int bB = bBVal;
            int bR = bRVal;
            char op = opGroup.getSelection().getActionCommand().charAt(0);
            // Validate inputs according to base
            if (!Bases.isValid(a, bA)) throw new UserError("error.invalidAForBase", bA);
            if (!Bases.isValid(b, bB)) throw new UserError("error.invalidBForBase", bB);
            Trace steps = new Trace();
            String res = Converter.operate(a, bA, b, bB, op, bR, steps, fractionDigits.get());
            trace.show(steps, "result", res);
            opResult.showResult(res, bR);
            if (record) history.add(HistoryEntry.operation(System.currentTimeMillis(), a, bA, op, b, bB, bR, res));
        } catch (Exception ex) {
            trace.showError(UserError.messageOf(ex));
            opResult.showError(UserError.messageOf(ex));
        }
    }
}

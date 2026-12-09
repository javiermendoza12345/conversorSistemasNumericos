package com.example.conversor.ui;

import com.example.conversor.core.Bases;
import com.example.conversor.core.Converter;
import com.example.conversor.core.Trace;
import com.example.conversor.i18n.Messages;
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

    public ConversionPanel(TracePanel trace) {
        super(() -> CARD, () -> BORDER, 16);
        this.trace = trace;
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
        c.gridy = 7; c.insets = new Insets(16, 0, 12, 0); add(convertBtn, c);
        c.gridy = 8; c.insets = new Insets(0, 0, 0, 0); add(convResult, c);

        BaseInputFilter.install(inputField, fromBaseList);
        convertBtn.addActionListener(e -> convert());
        inputField.addActionListener(e -> convert());
        swapBtn.addActionListener(e -> swapBases());
    }

    public void focusInput() { inputField.requestFocusInWindow(); }

    private void convert() {
        try {
            String value = inputField.getText().trim();
            Integer fSel = (Integer) fromBaseList.getSelectedItem();
            Integer tSel = (Integer) toBaseList.getSelectedItem();
            if (fSel == null || tSel == null) throw new IllegalArgumentException(Messages.get("error.selectBases"));
            int f = fSel;
            int t = tSel;
            if (!Bases.isValid(value, f)) throw new IllegalArgumentException(Messages.get("error.invalidNumberForBase") + f);
            Trace steps = new Trace();
            String res = Converter.convert(value, f, t, steps);
            steps.add("\n" + Messages.get("final") + res);
            trace.show(steps.toString(), false);
            convResult.showResult(res, t);
        } catch (Exception ex) {
            String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
            trace.show(Messages.get("error.prefix") + msg, true);
            convResult.showError(msg);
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
}

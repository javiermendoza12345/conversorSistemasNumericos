package main.java.com.example.conversor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;

/**
 * Simple Swing GUI to use the Converter and display step-by-step traces.
 */
public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createAndShow());
    }

    // Helper to build display string for a base, e.g. "11 (A)" or "12 (B)" — show the highest letter only
    private static String baseDisplay(int base) {
        if (base <= 10) return String.valueOf(base);
        int highest = base - 1;
        char letter = (char) ('A' + (highest - 10));
        return base + " (" + letter + ")";
    }

    private static void createAndShow() {
        // Load saved language from config (codes: es,en,pt,zh)
        String saved = Config.loadLanguage();
        final String[] currentLang = new String[1];
        currentLang[0] = saved == null ? "es" : saved;
        // Apply system look & feel for a native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {}

        JFrame frame = new JFrame("Conversor de Sistemas Numéricos");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Start maximized by default
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout(8,8));
        root.setBorder(new EmptyBorder(10,10,10,10));

        // Menu bar with help and language selection
        JMenuBar menuBar = new JMenuBar();
        JMenu helpMenu = new JMenu();
        JMenuItem about = new JMenuItem();
        helpMenu.add(about);
        JMenu langMenu = new JMenu();
        JMenuItem enItem = new JMenuItem("English");
        JMenuItem esItem = new JMenuItem("Español");
        JMenuItem ptItem = new JMenuItem("Português");
        JMenuItem zhItem = new JMenuItem("中文");
        langMenu.add(enItem); langMenu.add(esItem); langMenu.add(ptItem); langMenu.add(zhItem);
        menuBar.add(langMenu);
        menuBar.add(helpMenu);
        frame.setJMenuBar(menuBar);

        // about action will be set after messages available
        about.addActionListener(e -> {
            String help = messages("help.text", currentLang[0]);
            JTextArea ta = new JTextArea(help);
            ta.setEditable(false);
            ta.setWrapStyleWord(true);
            ta.setLineWrap(true);
            ta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(frame, new JScrollPane(ta), messages("help.title", currentLang[0]), JOptionPane.INFORMATION_MESSAGE);
        });

        // language menu actions
        enItem.addActionListener(e -> { currentLang[0] = "en"; Config.saveLanguage("en"); applyLanguage(currentLang[0], frame); });
        esItem.addActionListener(e -> { currentLang[0] = "es"; Config.saveLanguage("es"); applyLanguage(currentLang[0], frame); });
        ptItem.addActionListener(e -> { currentLang[0] = "pt"; Config.saveLanguage("pt"); applyLanguage(currentLang[0], frame); });
        zhItem.addActionListener(e -> { currentLang[0] = "zh"; Config.saveLanguage("zh"); applyLanguage(currentLang[0], frame); });

        // Top: input and controls
        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField inputField = new JTextField();
        JLabel labelNumber = new JLabel();
        labelNumber.setName("label.number");
        // Base selectors as JList (allowed values 2..36)
        Integer[] bases = new Integer[35];
        for (int i = 0; i < 35; i++) bases[i] = i + 2;
        JComboBox<Integer> fromBaseList = new JComboBox<>(bases);
        fromBaseList.setName("list.from");
        fromBaseList.setEditable(false);
        fromBaseList.setPrototypeDisplayValue(99);
        fromBaseList.setSelectedIndex(0); // base 2
        fromBaseList.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    lbl.setText(baseDisplay((Integer) value));
                }
                return lbl;
            }
        });
        JComboBox<Integer> toBaseList = new JComboBox<>(bases);
        toBaseList.setEditable(false);
        toBaseList.setPrototypeDisplayValue(99);
        // select base 10 by default (index = base - 2)
        int idxBase10 = 10 - 2;
        toBaseList.setSelectedIndex(idxBase10);
        toBaseList.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    lbl.setText(baseDisplay((Integer) value));
                }
                return lbl;
            }
        });
        toBaseList.setName("list.to");
        // Result base selector (separate instance so it can be used independently)
        JComboBox<Integer> resultBaseList = new JComboBox<>(bases);
        resultBaseList.setEditable(false);
        resultBaseList.setPrototypeDisplayValue(99);
        resultBaseList.setSelectedIndex(idxBase10);
        resultBaseList.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    lbl.setText(baseDisplay((Integer) value));
                }
                return lbl;
            }
        });
        resultBaseList.setName("list.result");

        JButton convertBtn = new JButton("Convertir");
        convertBtn.setName("button.convert");

        JLabel labelBaseOrigin = new JLabel();
        labelBaseOrigin.setName("label.baseOrigin");
        JLabel labelBaseDest = new JLabel();
        labelBaseDest.setName("label.baseDest");
        c.gridx = 0; c.gridy = 0; c.weightx = 0.1; top.add(labelNumber, c);
        c.gridx = 1; c.gridy = 0; c.weightx = 0.9; top.add(inputField, c);
        c.gridx = 0; c.gridy = 1; top.add(labelBaseOrigin, c);
        JScrollPane fromScroll = new JScrollPane(fromBaseList);
        c.gridx = 1; c.gridy = 1; top.add(fromScroll, c);
        c.gridx = 0; c.gridy = 2; top.add(labelBaseDest, c);
        JScrollPane toScroll = new JScrollPane(toBaseList);
        c.gridx = 1; c.gridy = 2; top.add(toScroll, c);
        c.gridx = 1; c.gridy = 3; top.add(convertBtn, c);

        // Center: trace area
        JTextArea traceArea = new JTextArea();
        traceArea.setEditable(false);
        traceArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane traceScroll = new JScrollPane(traceArea);

        // Right: arithmetic panel
        JPanel right = new JPanel(new GridBagLayout());
        right.setName("panel.right");
        right.setBorder(BorderFactory.createTitledBorder(""));
        GridBagConstraints r = new GridBagConstraints(); r.insets = new Insets(4,4,4,4); r.fill = GridBagConstraints.HORIZONTAL;
        JTextField aField = new JTextField();
        JLabel labelA = new JLabel(); labelA.setName("label.A");
        JLabel labelBaseA = new JLabel(); labelBaseA.setName("label.baseA");
        JLabel labelB = new JLabel(); labelB.setName("label.B");
        JLabel labelBaseB = new JLabel(); labelBaseB.setName("label.baseB");
        JLabel labelOp = new JLabel(); labelOp.setName("label.op");
        JLabel labelResultBase = new JLabel(); labelResultBase.setName("label.resultBase");
        JComboBox<Integer> baseAList = new JComboBox<>(bases);
        baseAList.setEditable(false);
        baseAList.setPrototypeDisplayValue(99);
        baseAList.setSelectedIndex(idxBase10);
        baseAList.setName("list.A");
        JTextField bField = new JTextField();
        JComboBox<Integer> baseBList = new JComboBox<>(bases);
        baseBList.setEditable(false);
        baseBList.setPrototypeDisplayValue(99);
        baseBList.setSelectedIndex(idxBase10);
        baseBList.setName("list.B");
        JComboBox<String> opBox = new JComboBox<>(new String[]{"+","-","*","/"});
        opBox.setName("op.box");
        // JTextField resBase removed; using resultBaseList instead
        JButton opBtn = new JButton("Calcular");
        opBtn.setName("button.calc");

        r.gridx=0; r.gridy=0; right.add(labelA, r); r.gridx=1; right.add(aField, r);
        r.gridx=0; r.gridy=1; right.add(labelBaseA, r); JScrollPane baseAScroll = new JScrollPane(baseAList); baseAScroll.setPreferredSize(new Dimension(80,70)); r.gridx=1; right.add(baseAScroll, r);
        r.gridx=0; r.gridy=2; right.add(labelB, r); r.gridx=1; right.add(bField, r);
        r.gridx=0; r.gridy=3; right.add(labelBaseB, r); JScrollPane baseBScroll = new JScrollPane(baseBList); baseBScroll.setPreferredSize(new Dimension(80,70)); r.gridx=1; right.add(baseBScroll, r);
        r.gridx=0; r.gridy=4; right.add(labelOp, r); r.gridx=1; right.add(opBox, r);
        r.gridx=0; r.gridy=5; right.add(labelResultBase, r); JScrollPane resultBaseScroll = new JScrollPane(resultBaseList); resultBaseScroll.setPreferredSize(new Dimension(80,70)); r.gridx=1; right.add(resultBaseScroll, r);
        r.gridx=1; r.gridy=6; right.add(opBtn, r);

        // Info labels that show allowed characters for selected bases
        JLabel allowedTopLabel = new JLabel();
        allowedTopLabel.setName("allowed.top");
        allowedTopLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        allowedTopLabel.setForeground(new Color(50,50,50));
        c.gridx = 1; c.gridy = 4; top.add(allowedTopLabel, c);

        // Styling: set background color and font for trace area
        traceArea.setBackground(new Color(250, 250, 245));
        traceArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        // Layout
        root.add(top, BorderLayout.NORTH);
        root.add(traceScroll, BorderLayout.CENTER);
        root.add(right, BorderLayout.EAST);

        // Input validation: DocumentFilter that restricts characters according to selected base
        class BaseDocumentFilter extends DocumentFilter {
            private final JComboBox<Integer> baseList;
            BaseDocumentFilter(JComboBox<Integer> baseList) { this.baseList = baseList; }

            private int selectedBase() {
                Object sel = baseList.getSelectedItem();
                Integer v = sel instanceof Integer ? (Integer) sel : null;
                return v == null ? 10 : v.intValue();
            }

            private boolean okText(String text, int base) {
                if (text == null) return true;
                String t = text.toUpperCase();
                if (t.startsWith("-")) t = t.substring(1);
                int dots = 0;
                for (int i = 0; i < t.length(); i++) {
                    char c = t.charAt(i);
                    if (c == '.') { dots++; if (dots > 1) return false; continue; }
                    if (c >= '0' && c <= '9') {
                        if (c - '0' >= base) return false;
                        continue;
                    }
                    if (c >= 'A' && c <= 'Z') {
                        int d = 10 + (c - 'A');
                        if (d >= base) return false;
                        continue;
                    }
                    return false;
                }
                return true;
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attrs) throws BadLocationException {
                StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
                sb.insert(offset, string);
                if (okText(sb.toString(), selectedBase())) {
                    super.insertString(fb, offset, string.toUpperCase(), attrs);
                } else {
                    // beep to indicate invalid
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
                sb.replace(offset, offset+length, text == null ? "" : text);
                if (okText(sb.toString(), selectedBase())) {
                    super.replace(fb, offset, length, text == null ? null : text.toUpperCase(), attrs);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                super.remove(fb, offset, length);
            }
        }

        // Attach document filters now that lists exist
        ((AbstractDocument)inputField.getDocument()).setDocumentFilter(new BaseDocumentFilter(fromBaseList));
        ((AbstractDocument)aField.getDocument()).setDocumentFilter(new BaseDocumentFilter(baseAList));
        ((AbstractDocument)bField.getDocument()).setDocumentFilter(new BaseDocumentFilter(baseBList));

        // Convert button action (was missing after refactor)
        convertBtn.addActionListener(e -> {
            traceArea.setText("");
            try {
                String value = inputField.getText().trim();
                Integer fSel = (Integer) fromBaseList.getSelectedItem();
                Integer tSel = (Integer) toBaseList.getSelectedItem();
                if (fSel == null || tSel == null) throw new IllegalArgumentException(messages("error.selectBases", currentLang[0]));
                int f = fSel.intValue();
                int t = tSel.intValue();
                if (!Converter.validForBase(value, f)) throw new IllegalArgumentException(messages("error.invalidNumberForBase", currentLang[0]) + f);
                Converter.Trace trace = new Converter.Trace();
                String res = Converter.convert(value, f, t, trace);
                trace.add("\n" + messages("final", currentLang[0]) + res);
                String out = trace.toString();
                traceArea.setText(out);
                traceArea.setCaretPosition(0);
                // show result prominently
                JOptionPane.showMessageDialog(frame, messages("final", currentLang[0]) + res, messages("title", currentLang[0]), JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                traceArea.setText(messages("error.prefix", currentLang[0]) + msg);
                JOptionPane.showMessageDialog(frame, messages("error.prefix", currentLang[0]) + msg, messages("title", currentLang[0]), JOptionPane.ERROR_MESSAGE);
            }
        });

        // Labels for allowed chars in right panel
        JLabel allowedALabel = new JLabel();
        allowedALabel.setName("allowed.a");
        JLabel allowedBLabel = new JLabel();
        allowedBLabel.setName("allowed.b");
        JLabel allowedRLabel = new JLabel();
        allowedRLabel.setName("allowed.result");
        allowedALabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        allowedBLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        allowedRLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        r.gridx=1; r.gridy=7; right.add(allowedALabel, r);
        r.gridx=1; r.gridy=8; right.add(allowedBLabel, r);
        r.gridx=1; r.gridy=9; right.add(allowedRLabel, r);

        // Helper to build allowed chars string
        java.util.function.Function<Integer,String> allowedChars = base -> {
            if (base == null) return "";
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < Math.min(base,10); i++) {
                if (i > 0) s.append(',');
                s.append(i);
            }
            if (base > 10) {
                s.append(",");
                for (int i = 10; i < base; i++) {
                    if (i > 10) s.append(',');
                    s.append((char)('A'+(i-10)));
                }
            }
            return s.toString();
        };

        // Update allowed labels when selection changes
        fromBaseList.addActionListener(e -> {
            Integer fb = (Integer) fromBaseList.getSelectedItem();
            allowedTopLabel.setText(messages("allowed.top", currentLang[0]) + allowedChars.apply(fb));
        });
        // trigger initial
        fromBaseList.setSelectedIndex(0);
        baseAList.addActionListener(e -> allowedALabel.setText(messages("allowed.a", currentLang[0]) + allowedChars.apply((Integer)baseAList.getSelectedItem())));
        baseBList.addActionListener(e -> allowedBLabel.setText(messages("allowed.b", currentLang[0]) + allowedChars.apply((Integer)baseBList.getSelectedItem())));
        resultBaseList.addActionListener(e -> allowedRLabel.setText(messages("allowed.result", currentLang[0]) + allowedChars.apply((Integer)resultBaseList.getSelectedItem())));
        baseAList.setSelectedIndex(idxBase10);
        baseBList.setSelectedIndex(idxBase10);
        resultBaseList.setSelectedIndex(idxBase10);

        opBtn.addActionListener(e -> {
            traceArea.setText("");
            try {
                String A = aField.getText().trim();
                String B = bField.getText().trim();
                Integer bAVal = (Integer) baseAList.getSelectedItem();
                Integer bBVal = (Integer) baseBList.getSelectedItem();
                Integer bRVal = (Integer) resultBaseList.getSelectedItem();
                if (bAVal == null || bBVal == null || bRVal == null) throw new IllegalArgumentException(messages("error.selectBases", currentLang[0]));
                int bA = bAVal.intValue();
                int bB = bBVal.intValue();
                int bR = bRVal.intValue();
                char op = ((String)opBox.getSelectedItem()).charAt(0);
                // Validate inputs according to base
                if (!Converter.validForBase(A, bA)) throw new IllegalArgumentException(messages("error.invalidAForBase", currentLang[0]) + bA);
                if (!Converter.validForBase(B, bB)) throw new IllegalArgumentException(messages("error.invalidBForBase", currentLang[0]) + bB);
                Converter.Trace trace = new Converter.Trace();
                String res = Converter.operate(A, bA, B, bB, op, bR, trace);
                trace.add("\n" + messages("result", currentLang[0]) + res);
                String out = trace.toString();
                traceArea.setText(out);
                traceArea.setCaretPosition(0);
                JOptionPane.showMessageDialog(frame, messages("result", currentLang[0]) + res, messages("title", currentLang[0]), JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                traceArea.setText(messages("error.prefix", currentLang[0]) + msg);
                JOptionPane.showMessageDialog(frame, messages("error.prefix", currentLang[0]) + msg, messages("title", currentLang[0]), JOptionPane.ERROR_MESSAGE);
            }
        });

        // Set initial texts for labels and buttons according to language
        String lang = currentLang[0];
        labelNumber.setText(messages("label.number", lang));
        labelBaseOrigin.setText(messages("label.baseOrigin", lang));
        labelBaseDest.setText(messages("label.baseDest", lang));
        convertBtn.setText(messages("button.convert", lang));
        // Right panel labels
        labelA.setText(messages("label.A", lang));
        labelBaseA.setText(messages("label.baseA", lang));
        labelB.setText(messages("label.B", lang));
        labelBaseB.setText(messages("label.baseB", lang));
        labelOp.setText(messages("label.op", lang));
        labelResultBase.setText(messages("label.resultBase", lang));
        opBtn.setText(messages("button.calc", lang));
        // Titled border for right panel
        right.setBorder(BorderFactory.createTitledBorder(messages("op.title", lang)));
        // Allowed labels initial
        allowedTopLabel.setText(messages("allowed.top", lang) + allowedChars.apply((Integer)fromBaseList.getSelectedItem()));
        allowedALabel.setText(messages("allowed.a", lang) + allowedChars.apply((Integer)baseAList.getSelectedItem()));
        allowedBLabel.setText(messages("allowed.b", lang) + allowedChars.apply((Integer)baseBList.getSelectedItem()));
        allowedRLabel.setText(messages("allowed.result", lang) + allowedChars.apply((Integer)resultBaseList.getSelectedItem()));

        // Apply menu/window texts
        applyLanguage(currentLang[0], frame);

        frame.setContentPane(root);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

            // Update UI texts according to language code
            private static void applyLanguage(String lang, JFrame frame) {
                // Walk the component tree and update known texts by searching for components by type
                // Simpler: update frame title and top-level items using their defaults via messages() calls
                frame.setTitle(messages("title", lang));
                JMenuBar mb = frame.getJMenuBar();
                if (mb != null && mb.getMenuCount() >= 2) {
                    JMenu langMenu = mb.getMenu(0);
                    JMenu helpMenu = mb.getMenu(1);
                    if (langMenu != null) langMenu.setText(messages("menu.language", lang));
                    if (helpMenu != null) helpMenu.setText(messages("menu.help", lang));
                }
                        // Update components by name within the frame content
                        Container root = frame.getContentPane();
                        updateTextsRecursively(root, lang);
                        // After updating prefixes, append the allowed characters dynamic text
                        Component fromList = findComponentByName(root, "list.from");
                        Component baseAList = findComponentByName(root, "list.A");
                        Component baseBList = findComponentByName(root, "list.B");
                        Component resList = findComponentByName(root, "list.result");
                        Component allowedTop = findComponentByName(root, "allowed.top");
                        Component allowedA = findComponentByName(root, "allowed.a");
                        Component allowedB = findComponentByName(root, "allowed.b");
                        Component allowedR = findComponentByName(root, "allowed.result");
                        if (allowedTop instanceof JLabel && fromList instanceof JComboBox) {
                            Integer v = (Integer) ((JComboBox<?>)fromList).getSelectedItem();
                            ((JLabel)allowedTop).setText(messages("allowed.top", lang) + allowedCharsForBase(v));
                        }
                        if (allowedA instanceof JLabel && baseAList instanceof JComboBox) {
                            Integer v = (Integer) ((JComboBox<?>)baseAList).getSelectedItem();
                            ((JLabel)allowedA).setText(messages("allowed.a", lang) + allowedCharsForBase(v));
                        }
                        if (allowedB instanceof JLabel && baseBList instanceof JComboBox) {
                            Integer v = (Integer) ((JComboBox<?>)baseBList).getSelectedItem();
                            ((JLabel)allowedB).setText(messages("allowed.b", lang) + allowedCharsForBase(v));
                        }
                        if (allowedR instanceof JLabel && resList instanceof JComboBox) {
                            Integer v = (Integer) ((JComboBox<?>)resList).getSelectedItem();
                            ((JLabel)allowedR).setText(messages("allowed.result", lang) + allowedCharsForBase(v));
                        }
                        // Update titled border of right panel
                        Component rightComp = findComponentByName(root, "panel.right");
                        if (rightComp instanceof JPanel) {
                            ((JPanel) rightComp).setBorder(BorderFactory.createTitledBorder(messages("op.title", lang)));
                        }
            }

                    private static void updateTextsRecursively(Component comp, String lang) {
                        if (comp == null) return;
                        if (comp instanceof Container) {
                            for (Component child : ((Container) comp).getComponents()) {
                                updateTextsRecursively(child, lang);
                            }
                        }
                        String name = comp.getName();
                        if (name == null) return;
                        try {
                            if (comp instanceof JLabel) {
                                switch (name) {
                                    case "label.number": ((JLabel)comp).setText(messages("label.number", lang)); break;
                                    case "label.baseOrigin": ((JLabel)comp).setText(messages("label.baseOrigin", lang)); break;
                                    case "label.baseDest": ((JLabel)comp).setText(messages("label.baseDest", lang)); break;
                                    case "label.A": ((JLabel)comp).setText(messages("label.A", lang)); break;
                                    case "label.baseA": ((JLabel)comp).setText(messages("label.baseA", lang)); break;
                                    case "label.B": ((JLabel)comp).setText(messages("label.B", lang)); break;
                                    case "label.baseB": ((JLabel)comp).setText(messages("label.baseB", lang)); break;
                                    case "label.op": ((JLabel)comp).setText(messages("label.op", lang)); break;
                                    case "label.resultBase": ((JLabel)comp).setText(messages("label.resultBase", lang)); break;
                                    case "allowed.top": ((JLabel)comp).setText(messages("allowed.top", lang)); break;
                                    case "allowed.a": ((JLabel)comp).setText(messages("allowed.a", lang)); break;
                                    case "allowed.b": ((JLabel)comp).setText(messages("allowed.b", lang)); break;
                                    case "allowed.result": ((JLabel)comp).setText(messages("allowed.result", lang)); break;
                                }
                            } else if (comp instanceof JButton) {
                                switch (name) {
                                    case "button.convert": ((JButton)comp).setText(messages("button.convert", lang)); break;
                                    case "button.calc": ((JButton)comp).setText(messages("button.calc", lang)); break;
                                }
                            } else if (comp instanceof JComboBox) {
                                // nothing (combo boxes handled elsewhere)
                            }
                        } catch (Exception ignore) {}
                    }

            private static Component findComponentByName(Container root, String name) {
                if (root == null) return null;
                for (Component c : root.getComponents()) {
                    if (name.equals(c.getName())) return c;
                    if (c instanceof Container) {
                        Component r = findComponentByName((Container)c, name);
                        if (r != null) return r;
                    }
                }
                return null;
            }

            private static String allowedCharsForBase(Integer base) {
                if (base == null) return "";
                StringBuilder s = new StringBuilder();
                for (int i = 0; i < Math.min(base,10); i++) {
                    if (i > 0) s.append(',');
                    s.append(i);
                }
                if (base > 10) {
                    s.append(",");
                    for (int i = 10; i < base; i++) {
                        if (i > 10) s.append(',');
                        s.append((char)('A'+(i-10)));
                    }
                }
                return s.toString();
            }

            private static String messages(String key, String lang) {
                // Minimal translations
                switch (key) {
                    case "title":
                        switch (lang) { case "en": return "Numeric Base Converter"; case "pt": return "Conversor de Bases Numéricas"; case "zh": return "数值进制转换器"; default: return "Conversor de Sistemas Numéricos"; }
                    case "menu.language":
                        switch (lang) { case "en": return "Language"; case "pt": return "Idioma"; case "zh": return "语言"; default: return "Idioma"; }
                    case "menu.help":
                        switch (lang) { case "en": return "Help"; case "pt": return "Ajuda"; case "zh": return "帮助"; default: return "Ayuda"; }
                    case "help.title":
                        switch (lang) { case "en": return "Help - Converter"; case "pt": return "Ajuda - Conversor"; case "zh": return "帮助 - 转换器"; default: return "Ayuda - Conversor"; }
                            case "help.text":
                        switch (lang) {
                            case "en":
                                return "Quick usage:\n1) Select origin and destination bases.\n2) Type number (use '.' for fraction).\n3) Press Convert to see step-by-step trace.\n\nOperations:\n- Enter A and B, select bases and result base, choose op and press Calculate.\n\nInput rules:\n- Only digits/letters valid for the base are accepted.\n- Only one '.' for fraction and optional leading '-'.\n\nPrecision:\n- Fraction conversions generate up to 20 digits in target base.\n- Internal precision uses BigDecimal with 50 significant digits.";
                            case "pt":
                                return "Uso rápido:\n1) Selecione a base de origem e a base de destino.\n2) Digite o número (use '.' para parte fracionária).\n3) Clique em 'Converter' para ver a traca passo a passo.\n\nOperações:\n- Insira A e B no painel da direita, selecione as bases de A, B e a base do resultado, escolha a operação e clique em 'Calcular'.\n\nRegras de entrada:\n- Só são aceitos dígitos/letras válidos para a base (ex.: base 12 aceita 0-9, A, B).\n- Apenas um ponto '.' para a parte fracionária e opcionalmente um sinal '-' no início.\n\nPrecisão:\n- Conversões de fração geram até 20 dígitos na base destino.\n- A precisão interna usa BigDecimal com 50 dígitos significativos.";
                            case "zh":
                                return "快速使用：\n1) 选择源进制和目标进制。\n2) 输入数字（小数用'.'表示）。\n3) 点击“转换”查看逐步计算过程。\n\n运算：\n- 在右侧面板输入 A 和 B，选择它们的进制以及结果进制，选择运算并点击“计算”。\n\n输入规则：\n- 仅允许该进制的数字/字母（例如，进制12允许0-9和A、B）。\n- 仅允许一个小数点和可选的前导负号。\n\n精度：\n- 小数部分转换在目标进制中最多产生20位小数。\n- 内部计算使用具有50位有效数字的 BigDecimal。";
                            default:
                                return "Uso rápido:\n1) Seleccione la base origen y la base destino desde las listas.\n2) Escriba el número (opcionalmente con parte fraccionaria usando '.') en el campo 'Número'.\n3) Pulse 'Convertir' para ver la traza paso a paso.\n\nOperaciones:\n- En el panel derecho ingrese A y B, seleccione sus bases y la base resultado, elija operación y pulse 'Calcular'.\n- Se muestran pasos detallados de parseo y de la operación.\n\nReglas de entrada:\n- Solo se permiten los dígitos y letras válidas según la base (p.ej. base 12 permite 0-9 y A,B).\n- Se permite un '-' inicial y a lo más un '.' decimal.\n\nPrecisión:\n- Las conversiones de parte fraccionaria generan hasta 20 dígitos en la base destino.\n- La precisión interna usa BigDecimal con 50 cifras significativas.";
                        }
                    case "label.number":
                        switch (lang) { case "en": return "Number:"; case "pt": return "Número:"; case "zh": return "数字:"; default: return "Número:"; }
                    case "label.baseOrigin":
                        switch (lang) { case "en": return "Base origin:"; case "pt": return "Base origem:"; case "zh": return "来源进制:"; default: return "Base origen:"; }
                    case "label.baseDest":
                        switch (lang) { case "en": return "Base destination:"; case "pt": return "Base destino:"; case "zh": return "目标进制:"; default: return "Base destino:"; }
                    case "button.convert":
                        switch (lang) { case "en": return "Convert"; case "pt": return "Converter"; case "zh": return "转换"; default: return "Convertir"; }
                    case "label.A":
                        switch (lang) { case "en": return "A:"; case "pt": return "A:"; case "zh": return "A："; default: return "A:"; }
                    case "label.baseA":
                        switch (lang) { case "en": return "base A:"; case "pt": return "base A:"; case "zh": return "A 进制:"; default: return "base A:"; }
                    case "label.B":
                        switch (lang) { case "en": return "B:"; case "pt": return "B:"; case "zh": return "B："; default: return "B:"; }
                    case "label.baseB":
                        switch (lang) { case "en": return "base B:"; case "pt": return "base B:"; case "zh": return "B 进制:"; default: return "base B:"; }
                    case "label.op":
                        switch (lang) { case "en": return "op:"; case "pt": return "op:"; case "zh": return "运算:"; default: return "op:"; }
                    case "label.resultBase":
                        switch (lang) { case "en": return "result base:"; case "pt": return "base resultado:"; case "zh": return "结果进制:"; default: return "base resultado:"; }
                    case "button.calc":
                        switch (lang) { case "en": return "Calculate"; case "pt": return "Calcular"; case "zh": return "计算"; default: return "Calcular"; }
                    case "op.title":
                        switch (lang) { case "en": return "Operations"; case "pt": return "Operações"; case "zh": return "运算"; default: return "Operaciones"; }
                    case "allowed.top":
                        switch (lang) { case "en": return "Allowed chars: "; case "pt": return "Caracteres permitidos: "; case "zh": return "允许字符: "; default: return "Caracteres permitidos: "; }
                    case "allowed.a":
                        switch (lang) { case "en": return "A allowed: "; case "pt": return "A permitido: "; case "zh": return "A 允许: "; default: return "A permitidos: "; }
                    case "allowed.b":
                        switch (lang) { case "en": return "B allowed: "; case "pt": return "B permitido: "; case "zh": return "B 允许: "; default: return "B permitidos: "; }
                    case "allowed.result":
                        switch (lang) { case "en": return "Result allowed: "; case "pt": return "Resultado permitido: "; case "zh": return "结果允许: "; default: return "Resultado permitidos: "; }
                    case "final":
                        switch (lang) { case "en": return "Final: "; case "pt": return "Final: "; case "zh": return "结果: "; default: return "Final: "; }
                    case "result":
                        switch (lang) { case "en": return "Result: "; case "pt": return "Resultado: "; case "zh": return "结果: "; default: return "Resultado: "; }
                    case "error.prefix":
                        switch (lang) { case "en": return "Error: "; case "pt": return "Erro: "; case "zh": return "错误: "; default: return "Error: "; }
                    case "error.selectBases":
                        switch (lang) { case "en": return "Please select valid bases"; case "pt": return "Selecione bases válidas"; case "zh": return "请选择有效的进制"; default: return "Seleccione bases válidas"; }
                    case "error.invalidNumberForBase":
                        switch (lang) { case "en": return "Number not valid for base "; case "pt": return "Número inválido para a base "; case "zh": return "数字不适用于进制 "; default: return "Número no válido para la base "; }
                    case "error.invalidAForBase":
                        switch (lang) { case "en": return "A not valid for base "; case "pt": return "A inválido para a base "; case "zh": return "A 不适用于进制 "; default: return "A no es válido para la base "; }
                    case "error.invalidBForBase":
                        switch (lang) { case "en": return "B not valid for base "; case "pt": return "B inválido para a base "; case "zh": return "B 不适用于进制 "; default: return "B no es válido para la base "; }
                }
                return key;
            }
}

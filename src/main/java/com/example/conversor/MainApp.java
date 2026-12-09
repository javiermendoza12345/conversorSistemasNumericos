package main.java.com.example.conversor;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;

/**
 * Swing GUI to use the Converter and display step-by-step traces.
 */
public class MainApp {
    // Palette
    private static final Color BG = new Color(0xF1F4F9);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(0xDCE1EA);
    private static final Color PRIMARY = new Color(0x3B5BDB);
    private static final Color PRIMARY_DARK = new Color(0x2B45B0);
    private static final Color PRIMARY_SOFT = new Color(0xEDF2FF);
    private static final Color PRIMARY_LINE = new Color(0xC5D0F5);
    private static final Color HOVER_SOFT = new Color(0xF3F4F6);
    private static final Color TEXT = new Color(0x1F2937);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color ERROR_FG = new Color(0xC92A2A);
    private static final Color ERROR_SOFT = new Color(0xFFF0F0);
    private static final Color ERROR_LINE = new Color(0xF5C2C2);
    private static final Color TRACE_BG = new Color(0xFAFBFD);

    // Client property keys used to refresh texts when the language changes
    private static final String I18N = "i18n";
    private static final String I18N_TIP = "i18n.tip";
    private static final String ALLOWED_FOR = "allowed.for";

    private static String lang = "es";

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

    private static Font uiFont(int style, float size) {
        return new Font(Font.SANS_SERIF, style, Math.round(size));
    }

    private static Font codeFont(int style, float size) {
        boolean hasConsolas = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains("Consolas");
        return new Font(hasConsolas ? "Consolas" : Font.MONOSPACED, style, Math.round(size));
    }

    private static void createAndShow() {
        // Load saved language from config (codes: es,en,pt,zh)
        String saved = Config.loadLanguage();
        lang = saved == null ? "es" : saved;
        // Apply system look & feel for a native appearance (combos, scrollbars, menus)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {}
        UIManager.put("ToolTip.font", uiFont(Font.PLAIN, 12));

        JFrame frame = new JFrame(messages("title", lang));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1000, 700));
        // Start maximized by default
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Menu bar with language selection and help
        JMenuBar menuBar = new JMenuBar();
        JMenu langMenu = new JMenu();
        i18n(langMenu, "menu.language");
        ButtonGroup langGroup = new ButtonGroup();
        String[][] languages = {{"es", "Español"}, {"en", "English"}, {"pt", "Português"}, {"zh", "中文"}};
        for (String[] l : languages) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(l[1], l[0].equals(lang));
            item.addActionListener(e -> { lang = l[0]; Config.saveLanguage(l[0]); applyLanguage(frame); });
            langGroup.add(item);
            langMenu.add(item);
        }
        JMenu helpMenu = new JMenu();
        i18n(helpMenu, "menu.help");
        JMenuItem about = new JMenuItem();
        i18n(about, "menu.howto");
        helpMenu.add(about);
        menuBar.add(langMenu);
        menuBar.add(helpMenu);
        frame.setJMenuBar(menuBar);

        about.addActionListener(e -> {
            JTextArea ta = new JTextArea(messages("help.text", lang));
            ta.setEditable(false);
            ta.setWrapStyleWord(true);
            ta.setLineWrap(true);
            ta.setFont(uiFont(Font.PLAIN, 13));
            ta.setBorder(new EmptyBorder(8, 8, 8, 8));
            JScrollPane sp = new JScrollPane(ta);
            sp.setPreferredSize(new Dimension(520, 340));
            JOptionPane.showMessageDialog(frame, sp, messages("help.title", lang), JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        // ---------- Conversion card ----------
        JTextField inputField = styledField();
        JComboBox<Integer> fromBaseList = baseCombo(2);
        fromBaseList.setName("list.from");
        JComboBox<Integer> toBaseList = baseCombo(10);
        toBaseList.setName("list.to");
        JLabel allowedTopLabel = hint("allowed.top");
        allowedTopLabel.putClientProperty(ALLOWED_FOR, fromBaseList);
        FlatButton swapBtn = FlatButton.secondary();
        swapBtn.setIcon(new SwapIcon());
        swapBtn.setBorder(new EmptyBorder(8, 10, 8, 10));
        i18nTip(swapBtn, "tip.swap");
        FlatButton convertBtn = FlatButton.primary();
        i18n(convertBtn, "button.convert");
        ResultBox convResult = new ResultBox();

        Card convCard = new Card(CARD, BORDER, 16);
        convCard.setLayout(new GridBagLayout());
        convCard.setBorder(new EmptyBorder(16, 20, 18, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridwidth = 3; c.weightx = 1;
        c.gridy = 2; c.insets = new Insets(0, 0, 4, 0); convCard.add(fieldLabel("label.number"), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 4, 0); convCard.add(inputField, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 12, 0); convCard.add(allowedTopLabel, c);
        c.gridwidth = 1; c.gridy = 5; c.insets = new Insets(0, 0, 4, 0);
        c.gridx = 0; c.weightx = 0.5; convCard.add(fieldLabel("label.baseOrigin"), c);
        c.gridx = 2; convCard.add(fieldLabel("label.baseDest"), c);
        c.gridy = 6; c.insets = new Insets(0, 0, 0, 0);
        c.gridx = 0; convCard.add(fromBaseList, c);
        c.gridx = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE; c.insets = new Insets(0, 8, 0, 8); convCard.add(swapBtn, c);
        c.gridx = 2; c.weightx = 0.5; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(0, 0, 0, 0); convCard.add(toBaseList, c);
        c.gridx = 0; c.gridwidth = 3; c.weightx = 1;
        c.gridy = 7; c.insets = new Insets(16, 0, 12, 0); convCard.add(convertBtn, c);
        c.gridy = 8; c.insets = new Insets(0, 0, 0, 0); convCard.add(convResult, c);

        // ---------- Operations card ----------
        JTextField aField = styledField();
        JComboBox<Integer> baseAList = baseCombo(10);
        baseAList.setName("list.A");
        JLabel allowedALabel = hint("allowed.a");
        allowedALabel.putClientProperty(ALLOWED_FOR, baseAList);
        JTextField bField = styledField();
        JComboBox<Integer> baseBList = baseCombo(10);
        baseBList.setName("list.B");
        JLabel allowedBLabel = hint("allowed.b");
        allowedBLabel.putClientProperty(ALLOWED_FOR, baseBList);
        JComboBox<Integer> resultBaseList = baseCombo(10);
        resultBaseList.setName("list.result");
        JLabel allowedRLabel = hint("allowed.result");
        allowedRLabel.putClientProperty(ALLOWED_FOR, resultBaseList);

        // Operator selector as a segmented control
        JPanel opSegment = new JPanel(new GridLayout(1, 4, 6, 0));
        opSegment.setOpaque(false);
        ButtonGroup opGroup = new ButtonGroup();
        String[][] ops = {{"+", "+"}, {"-", "\u2212"}, {"*", "\u00D7"}, {"/", "\u00F7"}};
        for (String[] op : ops) {
            SegmentButton b = new SegmentButton(op[1]);
            b.setActionCommand(op[0]);
            b.setSelected(op[0].equals("+"));
            opGroup.add(b);
            opSegment.add(b);
        }
        FlatButton opBtn = FlatButton.primary();
        i18n(opBtn, "button.calc");
        ResultBox opResult = new ResultBox();

        Card opCard = new Card(CARD, BORDER, 16);
        opCard.setLayout(new GridBagLayout());
        opCard.setBorder(new EmptyBorder(14, 20, 14, 20));
        GridBagConstraints r = new GridBagConstraints();
        r.fill = GridBagConstraints.HORIZONTAL;
        r.gridx = 0; r.gridwidth = 2; r.weightx = 1;
        addOperandRows(opCard, r, 2, "label.A", "label.baseA", aField, baseAList, allowedALabel);
        r.gridx = 0; r.gridwidth = 2; r.weightx = 1;
        r.gridy = 5; r.insets = new Insets(0, 0, 4, 0); opCard.add(fieldLabel("label.op"), r);
        r.gridy = 6; r.insets = new Insets(0, 0, 6, 0); opCard.add(opSegment, r);
        addOperandRows(opCard, r, 7, "label.B", "label.baseB", bField, baseBList, allowedBLabel);
        r.gridx = 0; r.gridwidth = 1; r.weightx = 0.65; r.gridy = 10; r.insets = new Insets(0, 0, 4, 8);
        opCard.add(fieldLabel("label.resultBase"), r);
        r.gridx = 1; r.weightx = 0.35; r.insets = new Insets(0, 0, 4, 0);
        opCard.add(resultBaseList, r);
        r.gridx = 0; r.gridwidth = 2; r.weightx = 1;
        r.gridy = 11; r.insets = new Insets(0, 0, 0, 0); opCard.add(allowedRLabel, r);
        r.gridy = 12; r.insets = new Insets(8, 0, 8, 0); opCard.add(opBtn, r);
        r.gridy = 13; r.insets = new Insets(0, 0, 0, 0); opCard.add(opResult, r);

        // ---------- Trace card ----------
        JTextArea traceArea = new JTextArea();
        traceArea.setEditable(false);
        traceArea.setFont(codeFont(Font.PLAIN, 14));
        traceArea.setForeground(TEXT);
        traceArea.setBackground(TRACE_BG);
        traceArea.setMargin(new Insets(14, 16, 14, 16));
        JScrollPane traceScroll = new JScrollPane(traceArea);
        traceScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        traceScroll.getViewport().setBackground(TRACE_BG);

        FlatButton copyTraceBtn = FlatButton.secondary();
        i18n(copyTraceBtn, "button.copy");
        FlatButton clearTraceBtn = FlatButton.secondary();
        i18n(clearTraceBtn, "button.clear");
        copyTraceBtn.addActionListener(e -> copyToClipboard(traceArea.getText()));
        clearTraceBtn.addActionListener(e -> traceArea.setText(""));

        JPanel traceHeader = new JPanel(new BorderLayout());
        traceHeader.setOpaque(false);
        JPanel traceTitles = new JPanel(new GridLayout(2, 1, 0, 2));
        traceTitles.setOpaque(false);
        traceTitles.add(heading("trace.title"));
        traceTitles.add(hint("trace.subtitle"));
        JPanel traceButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        traceButtons.setOpaque(false);
        traceButtons.add(copyTraceBtn);
        traceButtons.add(clearTraceBtn);
        traceHeader.add(traceTitles, BorderLayout.CENTER);
        traceHeader.add(traceButtons, BorderLayout.EAST);
        traceHeader.setBorder(new EmptyBorder(0, 0, 14, 0));

        Card traceCard = new Card(CARD, BORDER, 16);
        traceCard.setLayout(new BorderLayout());
        traceCard.setBorder(new EmptyBorder(18, 20, 20, 20));
        traceCard.add(traceHeader, BorderLayout.NORTH);
        traceCard.add(traceScroll, BorderLayout.CENTER);

        // ---------- Body layout: tabbed controls on the left, trace on the right ----------
        CardLayout tabsLayout = new CardLayout();
        ScrollablePanel leftCol = new ScrollablePanel();
        leftCol.setLayout(tabsLayout);
        leftCol.setOpaque(false);
        leftCol.add(topAligned(convCard), "conv");
        leftCol.add(topAligned(opCard), "op");

        // Tab bar styled like the operator selector
        Card tabBar = new Card(CARD, BORDER, 14);
        tabBar.setLayout(new GridLayout(1, 2, 6, 0));
        tabBar.setBorder(new EmptyBorder(5, 5, 5, 5));
        ButtonGroup tabGroup = new ButtonGroup();
        String[][] tabs = {{"conv", "conv.title"}, {"op", "op.title"}};
        for (String[] tab : tabs) {
            SegmentButton t = new SegmentButton("");
            t.outlined = false;
            t.setFont(uiFont(Font.BOLD, 15));
            t.setBorder(new EmptyBorder(9, 0, 9, 0));
            i18n(t, tab[1]);
            t.setSelected(tab[0].equals("conv"));
            t.addActionListener(e -> {
                tabsLayout.show(leftCol, tab[0]);
                leftCol.revalidate();
                (tab[0].equals("conv") ? inputField : aField).requestFocusInWindow();
            });
            tabGroup.add(t);
            tabBar.add(t);
        }

        JScrollPane leftScroll = new JScrollPane(leftCol, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.setBorder(null);
        leftScroll.setOpaque(false);
        leftScroll.getViewport().setOpaque(false);
        leftScroll.getVerticalScrollBar().setUnitIncrement(16);
        leftScroll.setPreferredSize(new Dimension(470, 100));
        leftScroll.setMinimumSize(new Dimension(470, 100));

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(18, 18, 18, 18));
        GridBagConstraints b = new GridBagConstraints();
        b.fill = GridBagConstraints.BOTH; b.weighty = 1;
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setOpaque(false);
        left.add(tabBar, BorderLayout.NORTH);
        left.add(leftScroll, BorderLayout.CENTER);
        b.gridx = 0; b.weightx = 0; body.add(left, b);
        b.gridx = 1; b.weightx = 1; b.insets = new Insets(0, 18, 0, 0); body.add(traceCard, b);
        root.add(body, BorderLayout.CENTER);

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

        // Update allowed-character hints when selection changes
        fromBaseList.addActionListener(e -> applyTexts(allowedTopLabel));
        baseAList.addActionListener(e -> applyTexts(allowedALabel));
        baseBList.addActionListener(e -> applyTexts(allowedBLabel));
        resultBaseList.addActionListener(e -> applyTexts(allowedRLabel));

        Runnable doConvert = () -> {
            try {
                String value = inputField.getText().trim();
                Integer fSel = (Integer) fromBaseList.getSelectedItem();
                Integer tSel = (Integer) toBaseList.getSelectedItem();
                if (fSel == null || tSel == null) throw new IllegalArgumentException(messages("error.selectBases", lang));
                int f = fSel.intValue();
                int t = tSel.intValue();
                if (!Converter.validForBase(value, f)) throw new IllegalArgumentException(messages("error.invalidNumberForBase", lang) + f);
                Converter.Trace trace = new Converter.Trace();
                String res = Converter.convert(value, f, t, trace);
                trace.add("\n" + messages("final", lang) + res);
                traceArea.setText(trace.toString());
                traceArea.setCaretPosition(0);
                convResult.showResult(res, t);
            } catch (Exception ex) {
                String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                traceArea.setText(messages("error.prefix", lang) + msg);
                convResult.showError(msg);
            }
        };
        convertBtn.addActionListener(e -> doConvert.run());
        inputField.addActionListener(e -> doConvert.run());

        // Swap origin/destination; the last result becomes the new input
        swapBtn.addActionListener(e -> {
            Object from = fromBaseList.getSelectedItem();
            String lastResult = convResult.lastResult();
            fromBaseList.setSelectedItem(toBaseList.getSelectedItem());
            toBaseList.setSelectedItem(from);
            if (lastResult != null) {
                inputField.setText(lastResult);
                convResult.clear();
            }
            inputField.requestFocusInWindow();
        });

        Runnable doCalc = () -> {
            try {
                String A = aField.getText().trim();
                String B = bField.getText().trim();
                Integer bAVal = (Integer) baseAList.getSelectedItem();
                Integer bBVal = (Integer) baseBList.getSelectedItem();
                Integer bRVal = (Integer) resultBaseList.getSelectedItem();
                if (bAVal == null || bBVal == null || bRVal == null) throw new IllegalArgumentException(messages("error.selectBases", lang));
                int bA = bAVal.intValue();
                int bB = bBVal.intValue();
                int bR = bRVal.intValue();
                char op = opGroup.getSelection().getActionCommand().charAt(0);
                // Validate inputs according to base
                if (!Converter.validForBase(A, bA)) throw new IllegalArgumentException(messages("error.invalidAForBase", lang) + bA);
                if (!Converter.validForBase(B, bB)) throw new IllegalArgumentException(messages("error.invalidBForBase", lang) + bB);
                Converter.Trace trace = new Converter.Trace();
                String res = Converter.operate(A, bA, B, bB, op, bR, trace);
                trace.add("\n" + messages("result", lang) + res);
                traceArea.setText(trace.toString());
                traceArea.setCaretPosition(0);
                opResult.showResult(res, bR);
            } catch (Exception ex) {
                String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                traceArea.setText(messages("error.prefix", lang) + msg);
                opResult.showError(msg);
            }
        };
        opBtn.addActionListener(e -> doCalc.run());
        aField.addActionListener(e -> doCalc.run());
        bField.addActionListener(e -> doCalc.run());

        frame.setContentPane(root);
        // Apply menu/window texts
        applyLanguage(frame);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        inputField.requestFocusInWindow();
    }

    // Adds "label / base label", "field / base combo" and the allowed-chars hint starting at the given row
    private static void addOperandRows(JPanel card, GridBagConstraints r, int row, String labelKey, String baseKey,
                                       JTextField field, JComboBox<Integer> combo, JLabel allowed) {
        r.gridwidth = 1;
        r.gridy = row; r.insets = new Insets(0, 0, 4, 8);
        r.gridx = 0; r.weightx = 0.65; card.add(fieldLabel(labelKey), r);
        r.gridx = 1; r.weightx = 0.35; r.insets = new Insets(0, 0, 4, 0); card.add(fieldLabel(baseKey), r);
        r.gridy = row + 1; r.insets = new Insets(0, 0, 4, 8);
        r.gridx = 0; r.weightx = 0.65; card.add(field, r);
        r.gridx = 1; r.weightx = 0.35; r.insets = new Insets(0, 0, 4, 0); card.add(combo, r);
        r.gridy = row + 2; r.gridx = 0; r.gridwidth = 2; r.weightx = 1; r.insets = new Insets(0, 0, 6, 0);
        card.add(allowed, r);
    }

    // Keeps a card at its natural height when CardLayout stretches the tab content
    private static JPanel topAligned(JComponent card) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(card, BorderLayout.NORTH);
        return p;
    }

    private static JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x364FC7), getWidth(), 0, new Color(0x5C7CFA)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = new JLabel();
        i18n(title, "title");
        title.setFont(uiFont(Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel();
        i18n(subtitle, "app.subtitle");
        subtitle.setFont(uiFont(Font.PLAIN, 14));
        subtitle.setForeground(new Color(0xDBE4FF));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.CENTER);
        return header;
    }

    private static JLabel heading(String key) {
        JLabel l = new JLabel();
        i18n(l, key);
        l.setFont(uiFont(Font.BOLD, 18));
        l.setForeground(TEXT);
        return l;
    }

    private static JLabel fieldLabel(String key) {
        JLabel l = new JLabel();
        i18n(l, key);
        l.setFont(uiFont(Font.BOLD, 13));
        l.setForeground(TEXT);
        return l;
    }

    private static JLabel hint(String key) {
        JLabel l = new JLabel();
        i18n(l, key);
        l.setFont(uiFont(Font.PLAIN, 12));
        l.setForeground(MUTED);
        return l;
    }

    private static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(codeFont(Font.PLAIN, 17));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setCaretColor(PRIMARY);
        f.setBorder(new RoundBorder());
        // Repaint so the border reflects the focus state
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.repaint(); }
            @Override public void focusLost(FocusEvent e) { f.repaint(); }
        });
        return f;
    }

    private static JComboBox<Integer> baseCombo(int selectedBase) {
        Integer[] bases = new Integer[35];
        for (int i = 0; i < 35; i++) bases[i] = i + 2;
        JComboBox<Integer> combo = new JComboBox<>(bases);
        combo.setEditable(false);
        combo.setSelectedItem(selectedBase);
        combo.setMaximumRowCount(14);
        combo.setFont(uiFont(Font.PLAIN, 14));
        combo.setPreferredSize(new Dimension(120, 38));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    int base = (Integer) value;
                    String name = messages("base." + base, lang);
                    lbl.setText(name.startsWith("base.") ? baseDisplay(base) : baseDisplay(base) + " \u00B7 " + name);
                }
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                return lbl;
            }
        });
        return combo;
    }

    private static void i18n(JComponent c, String key) { c.putClientProperty(I18N, key); }

    private static void i18nTip(JComponent c, String key) { c.putClientProperty(I18N_TIP, key); }

    private static void copyToClipboard(String text) {
        if (text == null || text.isEmpty()) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
    }

    // Update UI texts according to the current language
    private static void applyLanguage(JFrame frame) {
        frame.setTitle(messages("title", lang));
        applyTexts(frame.getJMenuBar());
        applyTexts(frame.getContentPane());
        frame.getContentPane().revalidate();
        frame.getContentPane().repaint();
    }

    // Walk the component tree and set texts/tooltips of components tagged with an i18n key
    private static void applyTexts(Component comp) {
        if (comp == null) return;
        if (comp instanceof JComponent) {
            JComponent jc = (JComponent) comp;
            Object key = jc.getClientProperty(I18N);
            if (key != null) {
                String text = messages((String) key, lang);
                Object combo = jc.getClientProperty(ALLOWED_FOR);
                if (combo instanceof JComboBox) {
                    text += allowedCharsForBase((Integer) ((JComboBox<?>) combo).getSelectedItem());
                }
                if (jc instanceof JLabel) ((JLabel) jc).setText(text);
                else if (jc instanceof AbstractButton) ((AbstractButton) jc).setText(text);
            }
            Object tip = jc.getClientProperty(I18N_TIP);
            if (tip != null) jc.setToolTipText(messages((String) tip, lang));
            if (jc instanceof JComboBox) jc.repaint();
        }
        if (comp instanceof JMenu) {
            for (Component child : ((JMenu) comp).getMenuComponents()) applyTexts(child);
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) applyTexts(child);
        }
    }

    // Compact description of the valid digits, e.g. "0–7" or "0–9, A–F"
    private static String allowedCharsForBase(Integer base) {
        if (base == null) return "";
        String digits = "0\u2013" + Math.min(base - 1, 9);
        if (base <= 10) return digits;
        char last = (char) ('A' + (base - 11));
        return digits + ", " + (last == 'A' ? "A" : "A\u2013" + last);
    }

    // ---------- Custom components ----------

    /** Panel painted as a rounded rectangle with an optional outline. */
    private static class Card extends JPanel {
        private Color fill;
        private Color line;
        private final int arc;

        Card(Color fill, Color line, int arc) {
            this.fill = fill;
            this.line = line;
            this.arc = arc;
            setOpaque(false);
        }

        void setColors(Color fill, Color line) {
            this.fill = fill;
            this.line = line;
            repaint();
        }

        @Override
        public Dimension getMaximumSize() {
            // Let BoxLayout stretch cards horizontally but keep their natural height
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
            if (line != null) {
                g2.setColor(line);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Box that shows the last result (with copy button) or an error message. */
    private static class ResultBox extends Card {
        private final JLabel caption = new JLabel();
        private final JTextField value = new JTextField("\u2014");
        private final JLabel baseTag = new JLabel();
        private final FlatButton copyBtn = FlatButton.secondary();
        private String result;

        ResultBox() {
            super(PRIMARY_SOFT, PRIMARY_LINE, 12);
            setLayout(new BorderLayout(10, 2));
            setBorder(new EmptyBorder(8, 14, 8, 10));
            i18n(caption, "result.caption");
            caption.setFont(uiFont(Font.BOLD, 11));
            caption.setForeground(PRIMARY_DARK);
            value.setEditable(false);
            value.setOpaque(false);
            value.setBorder(null);
            baseTag.setFont(uiFont(Font.PLAIN, 12));
            baseTag.setForeground(MUTED);
            i18n(copyBtn, "button.copy");
            copyBtn.setEnabled(false);
            copyBtn.addActionListener(e -> copyToClipboard(result));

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

        String lastResult() { return result; }

        void clear() {
            result = null;
            setColors(PRIMARY_SOFT, PRIMARY_LINE);
            value.setFont(codeFont(Font.BOLD, 22));
            value.setForeground(MUTED);
            value.setText("\u2014");
            baseTag.setText("");
            copyBtn.setEnabled(false);
        }

        void showResult(String res, int base) {
            result = res;
            setColors(PRIMARY_SOFT, PRIMARY_LINE);
            value.setFont(codeFont(Font.BOLD, 22));
            value.setForeground(PRIMARY_DARK);
            value.setText(res);
            value.setCaretPosition(0);
            baseTag.setText("base " + base);
            copyBtn.setEnabled(true);
        }

        void showError(String msg) {
            result = null;
            setColors(ERROR_SOFT, ERROR_LINE);
            value.setFont(uiFont(Font.PLAIN, 14));
            value.setForeground(ERROR_FG);
            value.setText(msg);
            value.setCaretPosition(0);
            baseTag.setText("");
            copyBtn.setEnabled(false);
        }
    }

    /** Flat rounded button with hover feedback. */
    private static class FlatButton extends JButton {
        private final Color bg;
        private final Color bgHover;
        private final Color line;
        private boolean hover;

        static FlatButton primary() {
            FlatButton b = new FlatButton(PRIMARY, PRIMARY_DARK, null, Color.WHITE);
            b.setFont(uiFont(Font.BOLD, 15));
            b.setBorder(new EmptyBorder(11, 18, 11, 18));
            return b;
        }

        static FlatButton secondary() {
            FlatButton b = new FlatButton(Color.WHITE, HOVER_SOFT, BORDER, TEXT);
            b.setFont(uiFont(Font.PLAIN, 13));
            b.setBorder(new EmptyBorder(7, 14, 7, 14));
            return b;
        }

        FlatButton(Color bg, Color bgHover, Color line, Color fg) {
            this.bg = bg;
            this.bgHover = bgHover;
            this.line = line;
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = !isEnabled() ? HOVER_SOFT : (getModel().isPressed() || hover) ? bgHover : bg;
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            if (line != null) {
                g2.setColor(line);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            }
            if (isFocusOwner()) {
                g2.setColor(new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 120));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Toggle button used as one segment of the operator selector. */
    private static class SegmentButton extends JToggleButton {
        // Tabs are drawn without outline when not selected
        private boolean outlined = true;

        SegmentButton(String text) {
            super(text);
            setFont(uiFont(Font.BOLD, 18));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 0, 4, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addItemListener(e -> setForeground(isSelected() ? Color.WHITE : TEXT));
            setForeground(TEXT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(isSelected() ? PRIMARY : getModel().isRollover() ? HOVER_SOFT : Color.WHITE);
            g2.fill(shape);
            if (outlined || isSelected()) {
                g2.setColor(isSelected() ? PRIMARY : BORDER);
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Rounded text-field border that highlights on focus. */
    private static class RoundBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean focused = c.hasFocus();
            g2.setColor(focused ? PRIMARY : BORDER);
            g2.setStroke(new BasicStroke(focused ? 2f : 1f));
            g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, width - 2.5f, height - 2.5f, 10, 10));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(8, 12, 8, 12); }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(8, 12, 8, 12);
            return insets;
        }
    }

    /** Two opposite arrows, drawn so it does not depend on font glyph coverage. */
    private static class SwapIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PRIMARY);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Float();
            // Top arrow pointing right
            p.moveTo(x + 2, y + 6); p.lineTo(x + 16, y + 6);
            p.moveTo(x + 12, y + 2); p.lineTo(x + 16, y + 6); p.lineTo(x + 12, y + 10);
            // Bottom arrow pointing left
            p.moveTo(x + 16, y + 14); p.lineTo(x + 2, y + 14);
            p.moveTo(x + 6, y + 10); p.lineTo(x + 2, y + 14); p.lineTo(x + 6, y + 18);
            g2.draw(p);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 18; }
        @Override public int getIconHeight() { return 20; }
    }

    /** Panel that follows the viewport width so cards never scroll horizontally. */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredSize() {
            // With CardLayout, size to the visible tab only so a short tab does not scroll
            if (getLayout() instanceof CardLayout) {
                for (Component child : getComponents()) {
                    if (child.isVisible()) return child.getPreferredSize();
                }
            }
            return super.getPreferredSize();
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return visibleRect.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

            private static String messages(String key, String lang) {
                // Minimal translations
                switch (key) {
                    case "title":
                        switch (lang) { case "en": return "Numeric Base Converter"; case "pt": return "Conversor de Bases Numéricas"; case "zh": return "数值进制转换器"; default: return "Conversor de Sistemas Numéricos"; }
                    case "app.subtitle":
                        switch (lang) { case "en": return "Convert between bases 2–36 and operate with them, step by step"; case "pt": return "Converta entre bases 2–36 e opere com elas, passo a passo"; case "zh": return "在 2–36 进制之间转换并进行运算，逐步展示"; default: return "Convierte entre bases 2–36 y opera con ellas, paso a paso"; }
                    case "menu.language":
                        switch (lang) { case "en": return "Language"; case "pt": return "Idioma"; case "zh": return "语言"; default: return "Idioma"; }
                    case "menu.help":
                        switch (lang) { case "en": return "Help"; case "pt": return "Ajuda"; case "zh": return "帮助"; default: return "Ayuda"; }
                    case "menu.howto":
                        switch (lang) { case "en": return "How to use"; case "pt": return "Como usar"; case "zh": return "使用说明"; default: return "Cómo usar"; }
                    case "help.title":
                        switch (lang) { case "en": return "Help - Converter"; case "pt": return "Ajuda - Conversor"; case "zh": return "帮助 - 转换器"; default: return "Ayuda - Conversor"; }
                            case "help.text":
                        switch (lang) {
                            case "en":
                                return "Quick usage:\n1) Select origin and destination bases.\n2) Type number (use '.' for fraction).\n3) Press Convert (or Enter) to see step-by-step trace.\n\nOperations:\n- Enter A and B, select bases and result base, choose op and press Calculate.\n\nInput rules:\n- Only digits/letters valid for the base are accepted.\n- Only one '.' for fraction and optional leading '-'.\n\nPrecision:\n- Fraction conversions generate up to 20 digits in target base.\n- Internal precision uses BigDecimal with 50 significant digits.";
                            case "pt":
                                return "Uso rápido:\n1) Selecione a base de origem e a base de destino.\n2) Digite o número (use '.' para parte fracionária).\n3) Clique em 'Converter' (ou Enter) para ver a traça passo a passo.\n\nOperações:\n- Insira A e B, selecione as bases de A, B e a base do resultado, escolha a operação e clique em 'Calcular'.\n\nRegras de entrada:\n- Só são aceitos dígitos/letras válidos para a base (ex.: base 12 aceita 0-9, A, B).\n- Apenas um ponto '.' para a parte fracionária e opcionalmente um sinal '-' no início.\n\nPrecisão:\n- Conversões de fração geram até 20 dígitos na base destino.\n- A precisão interna usa BigDecimal com 50 dígitos significativos.";
                            case "zh":
                                return "快速使用：\n1) 选择源进制和目标进制。\n2) 输入数字（小数用'.'表示）。\n3) 点击“转换”（或按回车）查看逐步计算过程。\n\n运算：\n- 输入 A 和 B，选择它们的进制以及结果进制，选择运算并点击“计算”。\n\n输入规则：\n- 仅允许该进制的数字/字母（例如，进制12允许0-9和A、B）。\n- 仅允许一个小数点和可选的前导负号。\n\n精度：\n- 小数部分转换在目标进制中最多产生20位小数。\n- 内部计算使用具有50位有效数字的 BigDecimal。";
                            default:
                                return "Uso rápido:\n1) Seleccione la base origen y la base destino desde las listas.\n2) Escriba el número (opcionalmente con parte fraccionaria usando '.') en el campo 'Número'.\n3) Pulse 'Convertir' (o Enter) para ver la traza paso a paso.\n4) Use el botón de intercambio para invertir las bases y reutilizar el resultado.\n\nOperaciones:\n- Ingrese A y B, seleccione sus bases y la base resultado, elija operación y pulse 'Calcular'.\n- Se muestran pasos detallados de parseo y de la operación.\n\nReglas de entrada:\n- Solo se permiten los dígitos y letras válidas según la base (p.ej. base 12 permite 0-9 y A,B).\n- Se permite un '-' inicial y a lo más un '.' decimal.\n\nPrecisión:\n- Las conversiones de parte fraccionaria generan hasta 20 dígitos en la base destino.\n- La precisión interna usa BigDecimal con 50 cifras significativas.";
                        }
                    case "conv.title":
                        switch (lang) { case "en": return "Conversion"; case "pt": return "Conversão"; case "zh": return "进制转换"; default: return "Conversión"; }
                    case "trace.title":
                        switch (lang) { case "en": return "Step-by-step trace"; case "pt": return "Passo a passo"; case "zh": return "逐步过程"; default: return "Traza paso a paso"; }
                    case "trace.subtitle":
                        switch (lang) { case "en": return "Each conversion or operation shows its steps here"; case "pt": return "Cada conversão ou operação mostra seus passos aqui"; case "zh": return "每次转换或运算的步骤将显示在这里"; default: return "Aquí aparecen los pasos de cada conversión u operación"; }
                    case "result.caption":
                        switch (lang) { case "en": return "RESULT"; case "pt": return "RESULTADO"; case "zh": return "结果"; default: return "RESULTADO"; }
                    case "button.copy":
                        switch (lang) { case "en": return "Copy"; case "pt": return "Copiar"; case "zh": return "复制"; default: return "Copiar"; }
                    case "button.clear":
                        switch (lang) { case "en": return "Clear"; case "pt": return "Limpar"; case "zh": return "清除"; default: return "Limpiar"; }
                    case "tip.swap":
                        switch (lang) { case "en": return "Swap bases (uses the result as input)"; case "pt": return "Inverter bases (usa o resultado como entrada)"; case "zh": return "交换进制（将结果作为输入）"; default: return "Intercambiar bases (usa el resultado como entrada)"; }
                    case "base.2":
                        switch (lang) { case "en": return "Binary"; case "pt": return "Binário"; case "zh": return "二进制"; default: return "Binario"; }
                    case "base.8":
                        switch (lang) { case "en": return "Octal"; case "pt": return "Octal"; case "zh": return "八进制"; default: return "Octal"; }
                    case "base.10":
                        switch (lang) { case "en": return "Decimal"; case "pt": return "Decimal"; case "zh": return "十进制"; default: return "Decimal"; }
                    case "base.16":
                        switch (lang) { case "en": return "Hexadecimal"; case "pt": return "Hexadecimal"; case "zh": return "十六进制"; default: return "Hexadecimal"; }
                    case "label.number":
                        switch (lang) { case "en": return "Number"; case "pt": return "Número"; case "zh": return "数字"; default: return "Número"; }
                    case "label.baseOrigin":
                        switch (lang) { case "en": return "From base"; case "pt": return "Base origem"; case "zh": return "来源进制"; default: return "Base origen"; }
                    case "label.baseDest":
                        switch (lang) { case "en": return "To base"; case "pt": return "Base destino"; case "zh": return "目标进制"; default: return "Base destino"; }
                    case "button.convert":
                        switch (lang) { case "en": return "Convert"; case "pt": return "Converter"; case "zh": return "转换"; default: return "Convertir"; }
                    case "label.A":
                        return "A";
                    case "label.baseA":
                        switch (lang) { case "en": return "Base A"; case "pt": return "Base A"; case "zh": return "A 进制"; default: return "Base A"; }
                    case "label.B":
                        return "B";
                    case "label.baseB":
                        switch (lang) { case "en": return "Base B"; case "pt": return "Base B"; case "zh": return "B 进制"; default: return "Base B"; }
                    case "label.op":
                        switch (lang) { case "en": return "Operation"; case "pt": return "Operação"; case "zh": return "运算"; default: return "Operación"; }
                    case "label.resultBase":
                        switch (lang) { case "en": return "Result base"; case "pt": return "Base do resultado"; case "zh": return "结果进制"; default: return "Base del resultado"; }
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

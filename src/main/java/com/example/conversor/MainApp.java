package main.java.com.example.conversor;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.DocumentFilter;
import javax.swing.text.Element;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Swing GUI to use the Converter and display step-by-step traces.
 */
public class MainApp {
    // Palette: values are swapped by applyPalette() when switching between light and dark mode
    private static Color BG, CARD, FIELD_BG, BORDER, PRIMARY, PRIMARY_HOVER, ACCENT_TEXT, PRIMARY_SOFT, PRIMARY_LINE,
            HOVER_SOFT, TEXT, MUTED, ERROR_FG, ERROR_SOFT, ERROR_LINE, TRACE_BG, SCROLL_THUMB,
            HEADER_FROM, HEADER_TO, HEADER_SUB, SUCCESS, SUCCESS_SOFT, DIGIT;
    private static final Color ON_PRIMARY = Color.WHITE;
    private static boolean dark;

    // Client property keys used to refresh texts when the language changes
    private static final String I18N = "i18n";
    private static final String I18N_TIP = "i18n.tip";
    private static final String ALLOWED_FOR = "allowed.for";
    // Runnable that rebuilds a component's dynamic text when the language changes
    private static final String I18N_REFRESH = "i18n.refresh";
    // Client property keys holding a Supplier<Color>, re-applied when the theme changes
    private static final String THEME_FG = "theme.fg";
    private static final String THEME_BG = "theme.bg";

    private static String lang = "es";
    private static final String[][] LANGUAGES = {{"es", "Español"}, {"en", "English"}, {"pt", "Português"}, {"zh", "中文"}};

    private static void applyPalette(boolean darkMode) {
        dark = darkMode;
        if (dark) {
            BG = new Color(0x0F1520);
            CARD = new Color(0x182030);
            FIELD_BG = new Color(0x111827);
            BORDER = new Color(0x2D3748);
            PRIMARY = new Color(0x4C6EF5);
            PRIMARY_HOVER = new Color(0x3B5BDB);
            ACCENT_TEXT = new Color(0x91A7FF);
            PRIMARY_SOFT = new Color(0x1B2440);
            PRIMARY_LINE = new Color(0x2F3E73);
            HOVER_SOFT = new Color(0x232D40);
            TEXT = new Color(0xE5E7EB);
            MUTED = new Color(0x9AA3B2);
            ERROR_FG = new Color(0xFF8787);
            ERROR_SOFT = new Color(0x2F1A20);
            ERROR_LINE = new Color(0x6B2C35);
            TRACE_BG = new Color(0x121926);
            SCROLL_THUMB = new Color(0x3A4558);
            HEADER_FROM = new Color(0x1F2D6E);
            HEADER_TO = new Color(0x34489E);
            HEADER_SUB = new Color(0xB8C4F0);
            SUCCESS = new Color(0x69DB7C);
            SUCCESS_SOFT = new Color(0x1A2E22);
            DIGIT = new Color(0xFFA94D);
        } else {
            BG = new Color(0xF1F4F9);
            CARD = Color.WHITE;
            FIELD_BG = Color.WHITE;
            BORDER = new Color(0xDCE1EA);
            PRIMARY = new Color(0x3B5BDB);
            PRIMARY_HOVER = new Color(0x2B45B0);
            ACCENT_TEXT = new Color(0x2B45B0);
            PRIMARY_SOFT = new Color(0xEDF2FF);
            PRIMARY_LINE = new Color(0xC5D0F5);
            HOVER_SOFT = new Color(0xF3F4F6);
            TEXT = new Color(0x1F2937);
            MUTED = new Color(0x6B7280);
            ERROR_FG = new Color(0xC92A2A);
            ERROR_SOFT = new Color(0xFFF0F0);
            ERROR_LINE = new Color(0xF5C2C2);
            TRACE_BG = new Color(0xFAFBFD);
            SCROLL_THUMB = new Color(0xC9CFDA);
            HEADER_FROM = new Color(0x364FC7);
            HEADER_TO = new Color(0x5C7CFA);
            HEADER_SUB = new Color(0xDBE4FF);
            SUCCESS = new Color(0x2B8A3E);
            SUCCESS_SOFT = new Color(0xEBFBEE);
            DIGIT = new Color(0xD9480F);
        }
        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new LineRoleBorder());
    }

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
        applyPalette("dark".equals(Config.loadTheme()));

        JFrame frame = new JFrame(messages("title", lang));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1000, 700));
        // Start maximized by default
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = bg(new JPanel(new BorderLayout()), () -> BG);
        root.add(buildHeader(frame), BorderLayout.NORTH);
        // F1 opens the help dialog
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F1"), "help");
        root.getActionMap().put("help", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { showHelp(frame); }
        });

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

        Card convCard = new Card(() -> CARD, () -> BORDER, 16);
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

        Card opCard = new Card(() -> CARD, () -> BORDER, 16);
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
        TracePane traceArea = new TracePane();
        traceArea.setFont(codeFont(Font.PLAIN, 14));
        fg(traceArea, () -> TEXT);
        bg(traceArea, () -> TRACE_BG);
        styleText(traceArea);
        traceArea.setMargin(new Insets(14, 16, 14, 16));
        JScrollPane traceScroll = bg(new JScrollPane(traceArea), () -> TRACE_BG);
        traceScroll.setBorder(new LineRoleBorder());
        bg(traceScroll.getViewport(), () -> TRACE_BG);
        traceScroll.getVerticalScrollBar().setUI(new ThemedScrollBarUI(null));
        traceScroll.getHorizontalScrollBar().setUI(new ThemedScrollBarUI(null));

        FlatButton copyTraceBtn = FlatButton.secondary();
        i18n(copyTraceBtn, "button.copy");
        FlatButton clearTraceBtn = FlatButton.secondary();
        i18n(clearTraceBtn, "button.clear");
        copyTraceBtn.addActionListener(e -> copyToClipboard(traceArea.fullText()));
        clearTraceBtn.addActionListener(e -> traceArea.clear());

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

        Card traceCard = new Card(() -> CARD, () -> BORDER, 16);
        traceCard.setLayout(new BorderLayout());
        traceCard.setBorder(new EmptyBorder(18, 20, 20, 20));
        traceCard.add(traceHeader, BorderLayout.NORTH);
        traceCard.add(traceScroll, BorderLayout.CENTER);

        // Color legend for the trace highlighting
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        legend.setOpaque(false);
        legend.setBorder(new EmptyBorder(10, 0, 0, 0));
        legend.add(legendItem("legend.section", () -> ACCENT_TEXT));
        legend.add(legendItem("legend.digit", () -> DIGIT));
        legend.add(legendItem("legend.result", () -> SUCCESS));
        legend.add(hint("legend.click"));

        // Step-through controls: reveal the trace one line at a time
        FlatButton firstBtn = stepButton(new StepIcon(StepIcon.Kind.FIRST), "tip.first");
        FlatButton prevBtn = stepButton(new StepIcon(StepIcon.Kind.PREV), "tip.prev");
        StepIcon playIcon = new StepIcon(StepIcon.Kind.PLAY);
        FlatButton playBtn = stepButton(playIcon, "tip.play");
        FlatButton nextBtn = stepButton(new StepIcon(StepIcon.Kind.NEXT), "tip.next");
        FlatButton allBtn = FlatButton.secondary();
        i18n(allBtn, "button.showAll");
        i18nTip(allBtn, "tip.showAll");
        JLabel stepLabel = fg(new JLabel(), () -> MUTED);
        stepLabel.setFont(uiFont(Font.PLAIN, 12));
        Timer playTimer = new Timer(900, null);

        Runnable updateStepBar = () -> {
            int n = traceArea.stepCount();
            boolean stepping = traceArea.isStepping();
            // A new trace or "show all" ends playback
            if (!stepping) playTimer.stop();
            firstBtn.setEnabled(n > 0 && !(stepping && traceArea.currentStep() == 0));
            prevBtn.setEnabled(stepping && traceArea.currentStep() > 0);
            nextBtn.setEnabled(n > 0 && !traceArea.atEnd());
            playBtn.setEnabled(n > 0);
            allBtn.setEnabled(stepping);
            boolean playing = playTimer.isRunning();
            playIcon.setKind(playing ? StepIcon.Kind.PAUSE : StepIcon.Kind.PLAY);
            i18nTip(playBtn, playing ? "tip.pause" : "tip.play");
            playBtn.setToolTipText(messages(playing ? "tip.pause" : "tip.play", lang));
            playBtn.repaint();
            if (n == 0) stepLabel.setText("");
            else if (stepping) stepLabel.setText(String.format(messages("step.counter", lang), traceArea.currentStep() + 1, n));
            else stepLabel.setText(String.format(messages("step.total", lang), n));
        };
        // Counter text depends on the language, so refresh it when the language changes
        stepLabel.putClientProperty(I18N_REFRESH, updateStepBar);
        traceArea.setOnStepChange(updateStepBar);

        playTimer.addActionListener(e -> {
            traceArea.next();
            if (traceArea.atEnd()) playTimer.stop();
            updateStepBar.run();
        });
        playBtn.addActionListener(e -> {
            if (playTimer.isRunning()) {
                playTimer.stop();
            } else {
                if (!traceArea.isStepping() || traceArea.atEnd()) traceArea.first();
                if (!traceArea.atEnd()) playTimer.start();
            }
            updateStepBar.run();
        });
        firstBtn.addActionListener(e -> { playTimer.stop(); traceArea.first(); });
        prevBtn.addActionListener(e -> { playTimer.stop(); traceArea.prev(); });
        nextBtn.addActionListener(e -> { playTimer.stop(); traceArea.next(); });
        allBtn.addActionListener(e -> { playTimer.stop(); traceArea.showAll(); });

        // Keyboard shortcuts while the trace has focus
        bindKey(traceArea, "LEFT", prevBtn::doClick);
        bindKey(traceArea, "RIGHT", nextBtn::doClick);
        bindKey(traceArea, "HOME", firstBtn::doClick);
        bindKey(traceArea, "END", allBtn::doClick);
        bindKey(traceArea, "SPACE", playBtn::doClick);

        JPanel stepButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        stepButtons.setOpaque(false);
        stepButtons.add(firstBtn);
        stepButtons.add(prevBtn);
        stepButtons.add(playBtn);
        stepButtons.add(nextBtn);
        stepButtons.add(allBtn);
        JPanel stepBar = new JPanel(new BorderLayout(12, 0));
        stepBar.setOpaque(false);
        stepBar.setBorder(new EmptyBorder(12, 0, 0, 0));
        stepBar.add(stepButtons, BorderLayout.WEST);
        stepBar.add(stepLabel, BorderLayout.CENTER);
        updateStepBar.run();

        JPanel traceFooter = new JPanel(new BorderLayout());
        traceFooter.setOpaque(false);
        traceFooter.add(stepBar, BorderLayout.NORTH);
        traceFooter.add(legend, BorderLayout.SOUTH);
        traceCard.add(traceFooter, BorderLayout.SOUTH);

        // ---------- Body layout: tabbed controls on the left, trace on the right ----------
        CardLayout tabsLayout = new CardLayout();
        ScrollablePanel leftCol = new ScrollablePanel();
        leftCol.setLayout(tabsLayout);
        leftCol.setOpaque(false);
        leftCol.add(topAligned(convCard), "conv");
        leftCol.add(topAligned(opCard), "op");

        // Tab bar styled like the operator selector
        Card tabBar = new Card(() -> CARD, () -> BORDER, 14);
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
        leftScroll.getVerticalScrollBar().setUI(new ThemedScrollBarUI(null));
        leftScroll.setPreferredSize(new Dimension(470, 100));
        leftScroll.setMinimumSize(new Dimension(470, 100));

        JPanel body = new JPanel(new GridBagLayout());
        bg(body, () -> BG);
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
                traceArea.show(trace.toString(), false);
                convResult.showResult(res, t);
            } catch (Exception ex) {
                String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                traceArea.show(messages("error.prefix", lang) + msg, true);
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
                traceArea.show(trace.toString(), false);
                opResult.showResult(res, bR);
            } catch (Exception ex) {
                String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                traceArea.show(messages("error.prefix", lang) + msg, true);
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

    // Header with title plus language, help and theme controls (replaces the native menu bar,
    // which cannot follow the dark palette)
    private static JComponent buildHeader(JFrame frame) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, HEADER_FROM, getWidth(), 0, HEADER_TO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = fg(new JLabel(), () -> ON_PRIMARY);
        i18n(title, "title");
        title.setFont(uiFont(Font.BOLD, 22));
        JLabel subtitle = fg(new JLabel(), () -> HEADER_SUB);
        i18n(subtitle, "app.subtitle");
        subtitle.setFont(uiFont(Font.PLAIN, 14));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.CENTER);

        FlatButton langBtn = FlatButton.onHeader();
        langBtn.setText(languageName(lang));
        langBtn.setIcon(new ChevronIcon(() -> ON_PRIMARY));
        langBtn.setHorizontalTextPosition(SwingConstants.LEADING);
        langBtn.setIconTextGap(8);
        i18nTip(langBtn, "menu.language");
        langBtn.addActionListener(e -> showLanguagePopup(frame, langBtn));

        FlatButton helpBtn = FlatButton.onHeader();
        i18n(helpBtn, "menu.help");
        i18nTip(helpBtn, "tip.help");
        helpBtn.addActionListener(e -> showHelp(frame));

        FlatButton themeBtn = FlatButton.onHeader();
        themeBtn.setIcon(new ThemeIcon());
        themeBtn.setBorder(new EmptyBorder(7, 10, 7, 10));
        i18nTip(themeBtn, dark ? "tip.light" : "tip.dark");
        themeBtn.addActionListener(e -> {
            applyPalette(!dark);
            Config.saveTheme(dark ? "dark" : "light");
            i18nTip(themeBtn, dark ? "tip.light" : "tip.dark");
            restyle(frame.getContentPane());
            applyTexts(themeBtn);
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(langBtn);
        controls.add(helpBtn);
        controls.add(themeBtn);
        JPanel controlsWrap = new JPanel(new GridBagLayout());
        controlsWrap.setOpaque(false);
        controlsWrap.add(controls);
        header.add(controlsWrap, BorderLayout.EAST);
        return header;
    }

    private static String languageName(String code) {
        for (String[] l : LANGUAGES) if (l[0].equals(code)) return l[1];
        return code;
    }

    // Themed dropdown with the available languages, shown under the header button
    private static void showLanguagePopup(JFrame frame, FlatButton langBtn) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(new LineRoleBorder());
        JPanel list = bg(new JPanel(new GridLayout(LANGUAGES.length, 1, 0, 4)), () -> CARD);
        list.setBorder(new EmptyBorder(6, 6, 6, 6));
        ButtonGroup group = new ButtonGroup();
        for (String[] l : LANGUAGES) {
            SegmentButton item = new SegmentButton(l[1]);
            item.outlined = false;
            item.setFont(uiFont(Font.PLAIN, 14));
            item.setHorizontalAlignment(SwingConstants.LEFT);
            item.setBorder(new EmptyBorder(8, 14, 8, 28));
            item.setSelected(l[0].equals(lang));
            item.addActionListener(e -> {
                popup.setVisible(false);
                lang = l[0];
                Config.saveLanguage(l[0]);
                langBtn.setText(l[1]);
                applyLanguage(frame);
            });
            group.add(item);
            list.add(item);
        }
        // Extra width so names are never truncated, and at least as wide as the button
        Dimension size = list.getPreferredSize();
        list.setPreferredSize(new Dimension(Math.max(size.width + 16, langBtn.getWidth()), size.height));
        popup.add(list);
        popup.show(langBtn, 0, langBtn.getHeight() + 4);
    }

    private static void showHelp(JFrame frame) {
        JDialog dialog = new JDialog(frame, messages("help.title", lang), true);
        JTextArea ta = new JTextArea(messages("help.text", lang));
        ta.setEditable(false);
        ta.setWrapStyleWord(true);
        ta.setLineWrap(true);
        ta.setFont(uiFont(Font.PLAIN, 14));
        fg(ta, () -> TEXT);
        bg(ta, () -> CARD);
        styleText(ta);
        JScrollPane sp = bg(new JScrollPane(ta), () -> CARD);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new ThemedScrollBarUI(null));
        FlatButton close = FlatButton.primary();
        close.setText(messages("button.close", lang));
        close.addActionListener(e -> dialog.dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(close);
        JPanel content = bg(new JPanel(new BorderLayout(0, 16)), () -> CARD);
        content.setBorder(new EmptyBorder(20, 22, 18, 22));
        content.add(sp, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(close);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setSize(600, 460);
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private static JLabel heading(String key) {
        JLabel l = fg(new JLabel(), () -> TEXT);
        i18n(l, key);
        l.setFont(uiFont(Font.BOLD, 18));
        return l;
    }

    private static JLabel fieldLabel(String key) {
        JLabel l = fg(new JLabel(), () -> TEXT);
        i18n(l, key);
        l.setFont(uiFont(Font.BOLD, 13));
        return l;
    }

    private static JLabel hint(String key) {
        JLabel l = fg(new JLabel(), () -> MUTED);
        i18n(l, key);
        l.setFont(uiFont(Font.PLAIN, 12));
        return l;
    }

    private static FlatButton stepButton(Icon icon, String tipKey) {
        FlatButton b = FlatButton.secondary();
        b.setIcon(icon);
        b.setBorder(new EmptyBorder(7, 10, 7, 10));
        i18nTip(b, tipKey);
        return b;
    }

    private static void bindKey(JComponent c, String key, Runnable action) {
        c.getInputMap().put(KeyStroke.getKeyStroke(key), key);
        c.getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { action.run(); }
        });
    }

    private static JLabel legendItem(String key, Supplier<Color> color) {
        JLabel l = hint(key);
        l.setIcon(new DotIcon(color));
        l.setIconTextGap(6);
        return l;
    }

    private static JTextField styledField() {
        JTextField f = new RoundField();
        f.setFont(codeFont(Font.PLAIN, 17));
        fg(f, () -> TEXT);
        bg(f, () -> FIELD_BG);
        styleText(f);
        f.setBorder(new RoundBorder());
        return f;
    }

    private static JComboBox<Integer> baseCombo(int selectedBase) {
        Integer[] bases = new Integer[35];
        for (int i = 0; i < 35; i++) bases[i] = i + 2;
        JComboBox<Integer> combo = new JComboBox<>(bases);
        // Custom UI first: installing a UI resets opacity and border
        combo.setUI(new ThemedComboUI());
        combo.setOpaque(false);
        combo.setBorder(new RoundBorder());
        combo.setEditable(false);
        combo.setSelectedItem(selectedBase);
        combo.setMaximumRowCount(14);
        combo.setFont(uiFont(Font.PLAIN, 14));
        fg(combo, () -> TEXT);
        bg(combo, () -> FIELD_BG);
        combo.setPreferredSize(new Dimension(120, 40));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    int base = (Integer) value;
                    String name = messages("base." + base, lang);
                    lbl.setText(name.startsWith("base.") ? baseDisplay(base) : baseDisplay(base) + " \u00B7 " + name);
                }
                // index -1 is the value shown in the closed combo, padded by the combo border
                lbl.setOpaque(index >= 0);
                lbl.setBackground(isSelected ? PRIMARY : FIELD_BG);
                lbl.setForeground(isSelected ? ON_PRIMARY : TEXT);
                lbl.setBorder(index >= 0 ? new EmptyBorder(6, 10, 6, 10) : new EmptyBorder(0, 0, 0, 0));
                return lbl;
            }
        });
        return combo;
    }

    private static <T extends JComponent> T fg(T c, Supplier<Color> color) {
        c.putClientProperty(THEME_FG, color);
        c.setForeground(color.get());
        return c;
    }

    private static <T extends JComponent> T bg(T c, Supplier<Color> color) {
        c.putClientProperty(THEME_BG, color);
        c.setBackground(color.get());
        return c;
    }

    private static void styleText(JTextComponent t) {
        t.setCaretColor(PRIMARY);
        t.setSelectionColor(PRIMARY_LINE);
        t.setSelectedTextColor(TEXT);
    }

    // Re-apply themed colors after switching between light and dark mode
    @SuppressWarnings("unchecked")
    private static void restyle(Component comp) {
        if (comp instanceof JComponent) {
            JComponent jc = (JComponent) comp;
            Object f = jc.getClientProperty(THEME_FG);
            if (f instanceof Supplier) jc.setForeground(((Supplier<Color>) f).get());
            Object b = jc.getClientProperty(THEME_BG);
            if (b instanceof Supplier) jc.setBackground(((Supplier<Color>) b).get());
            if (jc instanceof JTextComponent) styleText((JTextComponent) jc);
            if (jc instanceof TracePane) ((TracePane) jc).refresh();
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) restyle(child);
        }
        comp.repaint();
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
            Object refresh = jc.getClientProperty(I18N_REFRESH);
            if (refresh instanceof Runnable) ((Runnable) refresh).run();
            Object tip = jc.getClientProperty(I18N_TIP);
            if (tip != null) jc.setToolTipText(messages((String) tip, lang));
            if (jc instanceof JComboBox) jc.repaint();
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
        private Supplier<Color> fill;
        private Supplier<Color> line;
        private final int arc;

        Card(Supplier<Color> fill, Supplier<Color> line, int arc) {
            this.fill = fill;
            this.line = line;
            this.arc = arc;
            setOpaque(false);
        }

        void setColors(Supplier<Color> fill, Supplier<Color> line) {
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
            g2.setColor(fill.get());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
            if (line != null) {
                g2.setColor(line.get());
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
            super(() -> PRIMARY_SOFT, () -> PRIMARY_LINE, 12);
            setLayout(new BorderLayout(10, 2));
            setBorder(new EmptyBorder(8, 14, 8, 10));
            i18n(caption, "result.caption");
            caption.setFont(uiFont(Font.BOLD, 11));
            fg(caption, () -> ACCENT_TEXT);
            value.setEditable(false);
            value.setOpaque(false);
            value.setBorder(null);
            styleText(value);
            baseTag.setFont(uiFont(Font.PLAIN, 12));
            fg(baseTag, () -> MUTED);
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
            setColors(() -> PRIMARY_SOFT, () -> PRIMARY_LINE);
            value.setFont(codeFont(Font.BOLD, 22));
            fg(value, () -> MUTED);
            value.setText("\u2014");
            baseTag.setText("");
            copyBtn.setEnabled(false);
        }

        void showResult(String res, int base) {
            result = res;
            setColors(() -> PRIMARY_SOFT, () -> PRIMARY_LINE);
            value.setFont(codeFont(Font.BOLD, 22));
            fg(value, () -> ACCENT_TEXT);
            value.setText(res);
            value.setCaretPosition(0);
            baseTag.setText("base " + base);
            copyBtn.setEnabled(true);
        }

        void showError(String msg) {
            result = null;
            setColors(() -> ERROR_SOFT, () -> ERROR_LINE);
            value.setFont(uiFont(Font.PLAIN, 14));
            fg(value, () -> ERROR_FG);
            value.setText(msg);
            value.setCaretPosition(0);
            baseTag.setText("");
            copyBtn.setEnabled(false);
        }
    }

    /** Flat rounded button with hover feedback. */
    private static class FlatButton extends JButton {
        private final Supplier<Color> bg;
        private final Supplier<Color> bgHover;
        private final Supplier<Color> line;
        private boolean hover;

        static FlatButton primary() {
            FlatButton b = new FlatButton(() -> PRIMARY, () -> PRIMARY_HOVER, null, () -> ON_PRIMARY);
            b.setFont(uiFont(Font.BOLD, 15));
            b.setBorder(new EmptyBorder(11, 18, 11, 18));
            return b;
        }

        static FlatButton secondary() {
            FlatButton b = new FlatButton(() -> CARD, () -> HOVER_SOFT, () -> BORDER, () -> TEXT);
            b.setFont(uiFont(Font.PLAIN, 13));
            b.setBorder(new EmptyBorder(7, 14, 7, 14));
            return b;
        }

        // Translucent white button for the gradient header
        static FlatButton onHeader() {
            FlatButton b = new FlatButton(() -> new Color(255, 255, 255, 36), () -> new Color(255, 255, 255, 64),
                    () -> new Color(255, 255, 255, 80), () -> ON_PRIMARY);
            b.setFont(uiFont(Font.BOLD, 13));
            b.setBorder(new EmptyBorder(7, 14, 7, 14));
            return b;
        }

        FlatButton(Supplier<Color> bg, Supplier<Color> bgHover, Supplier<Color> line, Supplier<Color> fg) {
            this.bg = bg;
            this.bgHover = bgHover;
            this.line = line;
            fg(this, fg);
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
            Color fill = !isEnabled() ? HOVER_SOFT : (getModel().isPressed() || hover) ? bgHover.get() : bg.get();
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            if (line != null) {
                g2.setColor(line.get());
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
            fg(this, () -> isSelected() ? ON_PRIMARY : TEXT);
            addItemListener(e -> restyle(this));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(isSelected() ? PRIMARY : getModel().isRollover() ? HOVER_SOFT : CARD);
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

    /**
     * Trace viewer that highlights each kind of line: stages, indented steps with the digit each
     * step produces, intermediate results and the final result. Clicking a line marks it.
     * The plain text is unchanged, so copying the trace still gives the original text.
     */
    private static class TracePane extends JTextPane {
        // Group 1 is the digit (or value) produced by the step
        private static final Pattern[] DIGIT_PATTERNS = {
                Pattern.compile("rem (\\S+)$"),
                Pattern.compile("-> digit (\\S+)$"),
                Pattern.compile("^(?:Int )?[Ss]tep: acc=\\S+ \\* \\d+ \\+ (\\S+)$"),
                Pattern.compile("^Frac step: add (\\S+)/"),
                Pattern.compile("division: .* = (\\S+)$"),
        };

        private String text = "";
        private boolean error;
        private boolean updating;
        private Object lineTag;
        // Step-through state: indices of the non-blank lines, and the last step shown (-1 = whole trace)
        private final List<Integer> stepLines = new ArrayList<>();
        private int current = -1;
        private Runnable onStepChange = () -> {};

        // Paints the marked line across the full width, with an accent bar on the left
        private final Highlighter.HighlightPainter linePainter = (g, p0, p1, bounds, c) -> {
            try {
                Rectangle2D r = c.modelToView2D(p0);
                int y = (int) r.getY();
                int h = (int) Math.ceil(r.getHeight());
                g.setColor(PRIMARY_SOFT);
                g.fillRect(0, y, c.getWidth(), h);
                g.setColor(PRIMARY);
                g.fillRect(0, y, 3, h);
            } catch (BadLocationException ignore) {}
        };

        TracePane() {
            setEditable(false);
            addCaretListener(e -> { if (!updating) markCaretLine(); });
        }

        void show(String text, boolean error) {
            this.text = text == null ? "" : text;
            this.error = error;
            stepLines.clear();
            String[] lines = this.text.split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                if (!lines[i].trim().isEmpty()) stepLines.add(i);
            }
            current = -1;
            refresh();
            onStepChange.run();
        }

        void clear() { show("", false); }

        /** The whole trace, even while only some steps are visible. */
        String fullText() { return text; }

        void setOnStepChange(Runnable r) { onStepChange = r; }

        int stepCount() { return error ? 0 : stepLines.size(); }

        int currentStep() { return current; }

        boolean isStepping() { return current >= 0; }

        boolean atEnd() { return isStepping() && current == stepCount() - 1; }

        void first() { if (stepCount() > 0) goTo(0); }

        void next() {
            if (!isStepping()) first();
            else if (!atEnd()) goTo(current + 1);
        }

        void prev() { if (isStepping() && current > 0) goTo(current - 1); }

        void showAll() {
            current = -1;
            refresh();
            onStepChange.run();
        }

        private void goTo(int step) {
            current = step;
            refresh();
            onStepChange.run();
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            // No wrapping: long lines scroll horizontally
            return getParent() == null || getUI().getPreferredSize(this).width <= getParent().getWidth();
        }

        // Rebuilds the styled document with the current palette
        void refresh() {
            StyledDocument doc = new DefaultStyledDocument();
            SimpleAttributeSet base = new SimpleAttributeSet();
            StyleConstants.setFontFamily(base, getFont().getFamily());
            StyleConstants.setFontSize(base, getFont().getSize());
            StyleConstants.setForeground(base, TEXT);
            String[] lines = text.split("\n", -1);
            int last = lines.length - 1;
            while (last > 0 && lines[last].trim().isEmpty()) last--;
            // While stepping, only the lines up to the current step are shown
            int limit = isStepping() ? stepLines.get(current) : lines.length - 1;
            try {
                for (int i = 0; i <= limit; i++) {
                    String line = lines[i];
                    int start = doc.getLength();
                    SimpleAttributeSet chars = new SimpleAttributeSet(base);
                    SimpleAttributeSet para = new SimpleAttributeSet();
                    boolean step = false;
                    if (error) {
                        StyleConstants.setForeground(chars, ERROR_FG);
                    } else if (i == last && i > 0) {
                        StyleConstants.setBold(chars, true);
                        StyleConstants.setForeground(chars, SUCCESS);
                        StyleConstants.setBackground(chars, SUCCESS_SOFT);
                        StyleConstants.setFontSize(chars, getFont().getSize() + 2);
                    } else if (line.startsWith("Parsing") || line.startsWith("Converting") || line.startsWith("Operation:")) {
                        StyleConstants.setBold(chars, true);
                        StyleConstants.setForeground(chars, ACCENT_TEXT);
                        if (i > 0) StyleConstants.setSpaceAbove(para, 10);
                    } else if (line.startsWith("Result")) {
                        StyleConstants.setBold(chars, true);
                        StyleConstants.setForeground(chars, SUCCESS);
                        StyleConstants.setLeftIndent(para, 18);
                    } else if (!line.trim().isEmpty()) {
                        step = true;
                        StyleConstants.setLeftIndent(para, 18);
                    }
                    doc.insertString(start, i < limit ? line + "\n" : line, chars);
                    doc.setParagraphAttributes(start, line.length(), para, false);
                    if (step) highlightDigit(doc, start, line, chars);
                }
            } catch (BadLocationException ignore) {}
            updating = true;
            // Highlights survive a document swap, so drop the old line mark explicitly
            getHighlighter().removeAllHighlights();
            setDocument(doc);
            lineTag = null;
            setCaretPosition(0);
            updating = false;
            if (isStepping()) {
                // Mark the step just revealed and keep it in view once the new document is laid out
                markLine(limit);
                Element line = doc.getDefaultRootElement().getElement(limit);
                SwingUtilities.invokeLater(() -> {
                    try {
                        Rectangle2D r = modelToView2D(line.getStartOffset());
                        if (r != null) scrollRectToVisible(new Rectangle(0, (int) r.getY() - 40, 1, (int) r.getHeight() + 80));
                    } catch (BadLocationException ignore) {}
                });
            }
        }

        private static void highlightDigit(StyledDocument doc, int start, String line, AttributeSet chars) {
            for (Pattern p : DIGIT_PATTERNS) {
                Matcher m = p.matcher(line);
                if (m.find()) {
                    SimpleAttributeSet d = new SimpleAttributeSet(chars);
                    StyleConstants.setBold(d, true);
                    StyleConstants.setForeground(d, DIGIT);
                    doc.setCharacterAttributes(start + m.start(1), m.end(1) - m.start(1), d, false);
                    return;
                }
            }
        }

        private void markCaretLine() {
            Element root = getDocument().getDefaultRootElement();
            markLine(root.getElementIndex(getCaretPosition()));
        }

        private void markLine(int lineIndex) {
            Highlighter h = getHighlighter();
            if (lineTag != null) h.removeHighlight(lineTag);
            lineTag = null;
            if (!text.isEmpty()) {
                Element line = getDocument().getDefaultRootElement().getElement(lineIndex);
                try {
                    lineTag = h.addHighlight(line.getStartOffset(), line.getEndOffset(), linePainter);
                } catch (BadLocationException ignore) {}
            }
            repaint();
        }
    }

    /** Media-style icons for the step-through controls, drawn so they do not depend on font glyphs. */
    private static class StepIcon implements Icon {
        enum Kind { FIRST, PREV, NEXT, PLAY, PAUSE }

        private Kind kind;

        StepIcon(Kind kind) { this.kind = kind; }

        void setKind(Kind kind) { this.kind = kind; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isEnabled() ? TEXT : MUTED);
            switch (kind) {
                case FIRST:
                    g2.fillRect(x + 2, y + 2, 2, 10);
                    g2.fill(triangle(x + 12, y + 2, x + 5, y + 7, x + 12, y + 12));
                    break;
                case PREV:
                    g2.fill(triangle(x + 10, y + 2, x + 3, y + 7, x + 10, y + 12));
                    break;
                case NEXT:
                    g2.fill(triangle(x + 4, y + 2, x + 11, y + 7, x + 4, y + 12));
                    break;
                case PLAY:
                    g2.fill(triangle(x + 3, y + 1, x + 12, y + 7, x + 3, y + 13));
                    break;
                case PAUSE:
                    g2.fillRect(x + 3, y + 2, 3, 10);
                    g2.fillRect(x + 8, y + 2, 3, 10);
                    break;
            }
            g2.dispose();
        }

        private static Path2D triangle(float x1, float y1, float x2, float y2, float x3, float y3) {
            Path2D p = new Path2D.Float();
            p.moveTo(x1, y1);
            p.lineTo(x2, y2);
            p.lineTo(x3, y3);
            p.closePath();
            return p;
        }

        @Override public int getIconWidth() { return 14; }
        @Override public int getIconHeight() { return 14; }
    }

    /** Small filled circle used in the trace legend. */
    private static class DotIcon implements Icon {
        private final Supplier<Color> color;

        DotIcon(Supplier<Color> color) { this.color = color; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color.get());
            g2.fill(new Ellipse2D.Float(x, y, 9, 9));
            g2.dispose();
        }

        @Override public int getIconWidth() { return 9; }
        @Override public int getIconHeight() { return 9; }
    }

    /** Text field with a rounded background so its corners blend with the card. */
    private static class RoundField extends JTextField {
        RoundField() {
            setOpaque(false);
            // Repaint so the border reflects the focus state
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** One-pixel border in the current palette's border color. */
    private static class LineRoleBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(BORDER);
            g.drawRect(x, y, width - 1, height - 1);
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(1, 1, 1, 1);
            return insets;
        }
    }

    /** Combo box UI that follows the palette (the Windows look ignores custom colors). */
    private static class ThemedComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton(new ChevronIcon(() -> MUTED));
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            return b;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    JScrollPane sp = super.createScroller();
                    sp.getVerticalScrollBar().setUI(new ThemedScrollBarUI(() -> FIELD_BG));
                    return sp;
                }
            };
            popup.setBorder(new LineRoleBorder());
            return popup;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10));
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // background already painted with rounded corners in paint()
        }

        @Override
        @SuppressWarnings("unchecked")
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            // Always draw the closed value with normal colors; focus is shown by the border
            Component c = comboBox.getRenderer().getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            c.setForeground(comboBox.getForeground());
            if (c instanceof JComponent) ((JComponent) c).setOpaque(false);
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
        }
    }

    /** Thin scrollbar with a rounded thumb and no arrow buttons. */
    private static class ThemedScrollBarUI extends BasicScrollBarUI {
        private final Supplier<Color> track;

        ThemedScrollBarUI(Supplier<Color> track) { this.track = track; }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            c.setOpaque(false);
        }

        @Override protected JButton createDecreaseButton(int orientation) { return emptyButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return emptyButton(); }

        private static JButton emptyButton() {
            JButton b = new JButton();
            Dimension zero = new Dimension(0, 0);
            b.setPreferredSize(zero);
            b.setMinimumSize(zero);
            b.setMaximumSize(zero);
            return b;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(10, 48) : new Dimension(48, 10);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            if (track == null) return;
            g.setColor(track.get());
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() || isDragging ? MUTED : SCROLL_THUMB);
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6));
            g2.dispose();
        }
    }

    /** Small downward chevron used by combo boxes and the language button. */
    private static class ChevronIcon implements Icon {
        private final Supplier<Color> color;

        ChevronIcon(Supplier<Color> color) { this.color = color; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color.get());
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Float();
            p.moveTo(x + 1, y + 1); p.lineTo(x + 6, y + 6); p.lineTo(x + 11, y + 1);
            g2.draw(p);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 12; }
        @Override public int getIconHeight() { return 8; }
    }

    /** Moon in light mode (switch to dark), sun in dark mode (switch to light). */
    private static class ThemeIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ON_PRIMARY);
            if (dark) {
                g2.fill(new Ellipse2D.Float(x + 5, y + 5, 8, 8));
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    double cx = x + 9, cy = y + 9;
                    g2.draw(new java.awt.geom.Line2D.Double(cx + Math.cos(a) * 6.5, cy + Math.sin(a) * 6.5,
                            cx + Math.cos(a) * 8.5, cy + Math.sin(a) * 8.5));
                }
            } else {
                Area moon = new Area(new Ellipse2D.Float(x + 2, y + 2, 14, 14));
                moon.subtract(new Area(new Ellipse2D.Float(x + 7, y - 1, 13, 13)));
                g2.fill(moon);
            }
            g2.dispose();
        }

        @Override public int getIconWidth() { return 18; }
        @Override public int getIconHeight() { return 18; }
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
                    case "tip.help":
                        switch (lang) { case "en": return "How to use (F1)"; case "pt": return "Como usar (F1)"; case "zh": return "使用说明 (F1)"; default: return "Cómo usar (F1)"; }
                    case "tip.dark":
                        switch (lang) { case "en": return "Dark mode"; case "pt": return "Modo escuro"; case "zh": return "深色模式"; default: return "Modo oscuro"; }
                    case "tip.light":
                        switch (lang) { case "en": return "Light mode"; case "pt": return "Modo claro"; case "zh": return "浅色模式"; default: return "Modo claro"; }
                    case "tip.first":
                        switch (lang) { case "en": return "First step (Home)"; case "pt": return "Primeiro passo (Home)"; case "zh": return "第一步 (Home)"; default: return "Primer paso (Inicio)"; }
                    case "tip.prev":
                        switch (lang) { case "en": return "Previous step (←)"; case "pt": return "Passo anterior (←)"; case "zh": return "上一步 (←)"; default: return "Paso anterior (←)"; }
                    case "tip.next":
                        switch (lang) { case "en": return "Next step (→)"; case "pt": return "Próximo passo (→)"; case "zh": return "下一步 (→)"; default: return "Paso siguiente (→)"; }
                    case "tip.play":
                        switch (lang) { case "en": return "Play step by step (Space)"; case "pt": return "Reproduzir passo a passo (Espaço)"; case "zh": return "逐步播放 (空格)"; default: return "Reproducir paso a paso (Espacio)"; }
                    case "tip.pause":
                        switch (lang) { case "en": return "Pause (Space)"; case "pt": return "Pausar (Espaço)"; case "zh": return "暂停 (空格)"; default: return "Pausar (Espacio)"; }
                    case "tip.showAll":
                        switch (lang) { case "en": return "Show the whole trace (End)"; case "pt": return "Mostrar todo o rastreamento (End)"; case "zh": return "显示全部过程 (End)"; default: return "Mostrar toda la traza (Fin)"; }
                    case "button.showAll":
                        switch (lang) { case "en": return "Show all"; case "pt": return "Ver tudo"; case "zh": return "显示全部"; default: return "Ver todo"; }
                    case "step.counter":
                        switch (lang) { case "en": return "Step %d of %d"; case "pt": return "Passo %d de %d"; case "zh": return "第 %d 步，共 %d 步"; default: return "Paso %d de %d"; }
                    case "step.total":
                        switch (lang) { case "en": return "%d steps · use the controls to go step by step"; case "pt": return "%d passos · use os controles para avançar passo a passo"; case "zh": return "共 %d 步 · 使用控制按钮逐步查看"; default: return "%d pasos · usa los controles para avanzar paso a paso"; }
                    case "legend.section":
                        switch (lang) { case "en": return "Stage"; case "pt": return "Etapa"; case "zh": return "阶段"; default: return "Etapa"; }
                    case "legend.digit":
                        switch (lang) { case "en": return "Digit produced"; case "pt": return "Dígito obtido"; case "zh": return "得到的数字"; default: return "Dígito obtenido"; }
                    case "legend.result":
                        switch (lang) { case "en": return "Result"; case "pt": return "Resultado"; case "zh": return "结果"; default: return "Resultado"; }
                    case "legend.click":
                        switch (lang) { case "en": return "· Click a line to mark it"; case "pt": return "· Clique em uma linha para marcá-la"; case "zh": return "· 点击某行进行标记"; default: return "· Haz clic en una línea para marcarla"; }
                    case "button.close":
                        switch (lang) { case "en": return "Close"; case "pt": return "Fechar"; case "zh": return "关闭"; default: return "Cerrar"; }
                    case "help.title":
                        switch (lang) { case "en": return "Help - Converter"; case "pt": return "Ajuda - Conversor"; case "zh": return "帮助 - 转换器"; default: return "Ayuda - Conversor"; }
                            case "help.text":
                        switch (lang) {
                            case "en":
                                return "Quick usage:\n1) Select origin and destination bases.\n2) Type number (use '.' for fraction).\n3) Press Convert (or Enter) to see step-by-step trace.\n4) Use the controls under the trace (or ← →, Space) to reveal it one step at a time.\n\nOperations:\n- Enter A and B, select bases and result base, choose op and press Calculate.\n\nInput rules:\n- Only digits/letters valid for the base are accepted.\n- Only one '.' for fraction and optional leading '-'.\n\nPrecision:\n- Fraction conversions generate up to 20 digits in target base.\n- Internal precision uses BigDecimal with 50 significant digits.";
                            case "pt":
                                return "Uso rápido:\n1) Selecione a base de origem e a base de destino.\n2) Digite o número (use '.' para parte fracionária).\n3) Clique em 'Converter' (ou Enter) para ver a traça passo a passo.\n4) Use os controles abaixo da traça (ou ← →, Espaço) para revelá-la passo a passo.\n\nOperações:\n- Insira A e B, selecione as bases de A, B e a base do resultado, escolha a operação e clique em 'Calcular'.\n\nRegras de entrada:\n- Só são aceitos dígitos/letras válidos para a base (ex.: base 12 aceita 0-9, A, B).\n- Apenas um ponto '.' para a parte fracionária e opcionalmente um sinal '-' no início.\n\nPrecisão:\n- Conversões de fração geram até 20 dígitos na base destino.\n- A precisão interna usa BigDecimal com 50 dígitos significativos.";
                            case "zh":
                                return "快速使用：\n1) 选择源进制和目标进制。\n2) 输入数字（小数用'.'表示）。\n3) 点击“转换”（或按回车）查看逐步计算过程。\n4) 使用过程下方的控制按钮（或 ← →、空格）逐步显示。\n\n运算：\n- 输入 A 和 B，选择它们的进制以及结果进制，选择运算并点击“计算”。\n\n输入规则：\n- 仅允许该进制的数字/字母（例如，进制12允许0-9和A、B）。\n- 仅允许一个小数点和可选的前导负号。\n\n精度：\n- 小数部分转换在目标进制中最多产生20位小数。\n- 内部计算使用具有50位有效数字的 BigDecimal。";
                            default:
                                return "Uso rápido:\n1) Seleccione la base origen y la base destino desde las listas.\n2) Escriba el número (opcionalmente con parte fraccionaria usando '.') en el campo 'Número'.\n3) Pulse 'Convertir' (o Enter) para ver la traza paso a paso.\n4) Use el botón de intercambio para invertir las bases y reutilizar el resultado.\n5) Con los controles bajo la traza (o ← →, Espacio) puede revelarla paso a paso.\n\nOperaciones:\n- Ingrese A y B, seleccione sus bases y la base resultado, elija operación y pulse 'Calcular'.\n- Se muestran pasos detallados de parseo y de la operación.\n\nReglas de entrada:\n- Solo se permiten los dígitos y letras válidas según la base (p.ej. base 12 permite 0-9 y A,B).\n- Se permite un '-' inicial y a lo más un '.' decimal.\n\nPrecisión:\n- Las conversiones de parte fraccionaria generan hasta 20 dígitos en la base destino.\n- La precisión interna usa BigDecimal con 50 cifras significativas.";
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

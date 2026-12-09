package com.example.conversor.ui;

import com.example.conversor.config.Config;
import com.example.conversor.history.History;
import com.example.conversor.history.HistoryEntry;
import com.example.conversor.i18n.Language;
import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.components.Card;
import com.example.conversor.ui.components.ScrollablePanel;
import com.example.conversor.ui.components.SegmentButton;
import com.example.conversor.ui.components.ThemedScrollBarUI;
import com.example.conversor.ui.support.Fonts;
import com.example.conversor.ui.support.Palette;
import com.example.conversor.ui.support.Texts;
import com.example.conversor.ui.support.Themes;
import com.example.conversor.ui.trace.TracePanel;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.example.conversor.ui.components.Widgets.topAligned;
import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.bg;

/**
 * Main window: header on top, Conversion/Operations/History tabs on the left and the trace on the right.
 * The session (tab, inputs, bases, operator, language and theme) is saved when the window closes
 * and restored on the next start; the history is saved whenever it changes.
 */
public final class MainWindow {
    private static final String TAB_CONV = "conv";
    private static final String TAB_OP = "op";
    private static final String TAB_HIST = "hist";
    private static final String HISTORY_KEY = "history";

    private final JFrame frame = new JFrame();
    private final CardLayout tabsLayout = new CardLayout();
    private final ScrollablePanel leftCol = new ScrollablePanel();
    private final Map<String, SegmentButton> tabButtons = new LinkedHashMap<>();
    private String currentTab = TAB_CONV;
    private ConversionPanel conversion;
    private OperationsPanel operations;
    private TracePanel tracePanel;
    private final FractionDigits fractionDigits = new FractionDigits();

    private MainWindow() {}

    /** Loads the saved preferences and shows the window. Must run on the event dispatch thread. */
    public static void open() {
        Messages.setLanguage(Language.fromCode(Config.loadLanguage()));
        // Apply system look & feel for a native appearance (combos, scrollbars, menus)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {}
        UIManager.put("ToolTip.font", Fonts.ui(Font.PLAIN, 12));
        Themes.apply("dark".equals(Config.loadTheme()));
        new MainWindow().build();
    }

    private void build() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1000, 700));
        // Start maximized by default
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = bg(new JPanel(new BorderLayout()), () -> BG);
        root.add(new HeaderBar(this::applyLanguage, () -> Themes.restyle(frame.getContentPane()),
                () -> HelpDialog.show(frame)), BorderLayout.NORTH);
        // F1 opens the help dialog
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F1"), "help");
        root.getActionMap().put("help", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { HelpDialog.show(frame); }
        });

        History history = History.decode(Config.getList(HISTORY_KEY));
        history.addListener(() -> Config.putList(HISTORY_KEY, history.encode()));
        tracePanel = new TracePanel();
        conversion = new ConversionPanel(tracePanel, history, fractionDigits);
        operations = new OperationsPanel(tracePanel, history, fractionDigits);
        HistoryPanel historyPanel = new HistoryPanel(history, this::repeat);

        // ---------- Body layout: tabbed controls on the left, trace on the right ----------
        leftCol.setLayout(tabsLayout);
        leftCol.setOpaque(false);
        leftCol.add(topAligned(conversion), TAB_CONV);
        leftCol.add(topAligned(operations), TAB_OP);
        leftCol.add(topAligned(historyPanel), TAB_HIST);

        // Tab bar styled like the operator selector
        Card tabBar = new Card(() -> CARD, () -> BORDER, 14);
        tabBar.setLayout(new GridLayout(1, 3, 6, 0));
        tabBar.setBorder(new EmptyBorder(5, 5, 5, 5));
        ButtonGroup tabGroup = new ButtonGroup();
        String[][] tabs = {{TAB_CONV, "conv.title"}, {TAB_OP, "op.title"}, {TAB_HIST, "hist.title"}};
        for (String[] tab : tabs) {
            SegmentButton t = new SegmentButton("");
            t.setOutlined(false);
            t.setFont(Fonts.ui(Font.BOLD, 15));
            t.setBorder(new EmptyBorder(9, 0, 9, 0));
            Texts.bind(t, tab[1]);
            t.addActionListener(e -> selectTab(tab[0]));
            tabGroup.add(t);
            tabBar.add(t);
            tabButtons.put(tab[0], t);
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
        b.gridx = 1; b.weightx = 1; b.insets = new Insets(0, 18, 0, 0); body.add(tracePanel, b);
        root.add(body, BorderLayout.CENTER);

        frame.setContentPane(root);
        restoreState();
        applyLanguage();
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { saveState(); }
        });
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        focusCurrentTab();
    }

    private void selectTab(String tab) {
        currentTab = tab;
        tabButtons.get(tab).setSelected(true);
        tabsLayout.show(leftCol, tab);
        leftCol.revalidate();
        focusCurrentTab();
    }

    private void focusCurrentTab() {
        if (currentTab.equals(TAB_CONV)) conversion.focusInput();
        else if (currentTab.equals(TAB_OP)) operations.focusInput();
    }

    // Repeats a history entry in its own tab
    private void repeat(HistoryEntry e) {
        if (e.kind() == HistoryEntry.Kind.CONVERSION) {
            selectTab(TAB_CONV);
            conversion.load(e);
        } else {
            selectTab(TAB_OP);
            operations.load(e);
        }
    }

    private void saveState() {
        Map<String, String> state = new HashMap<>();
        state.put("tab", currentTab);
        state.put("language", Messages.language().code());
        state.put("theme", Palette.isDark() ? "dark" : "light");
        conversion.saveState(state);
        operations.saveState(state);
        tracePanel.saveState(state);
        state.put("fraction.digits", String.valueOf(fractionDigits.get()));
        Config.putAll(state);
    }

    private void restoreState() {
        Map<String, String> state = Config.getAll();
        // Before the inputs, so restored results are recalculated with the saved limit
        try {
            fractionDigits.set(Integer.parseInt(state.get("fraction.digits")));
        } catch (NumberFormatException ignore) {}
        String tab = state.get("tab");
        selectTab(tabButtons.containsKey(tab) ? tab : TAB_CONV);
        boolean convComputed = conversion.restoreState(state);
        boolean opComputed = operations.restoreState(state);
        tracePanel.restoreState(state);
        // Recalculate the results that were shown; the active tab last, so the trace is its own
        if (currentTab.equals(TAB_OP)) {
            if (convComputed) conversion.recalculate();
            if (opComputed) operations.recalculate();
        } else {
            if (opComputed) operations.recalculate();
            if (convComputed) conversion.recalculate();
        }
    }

    // Update UI texts according to the current language
    private void applyLanguage() {
        frame.setTitle(Messages.get("title"));
        Texts.apply(frame.getContentPane());
        frame.getContentPane().revalidate();
        frame.getContentPane().repaint();
    }
}

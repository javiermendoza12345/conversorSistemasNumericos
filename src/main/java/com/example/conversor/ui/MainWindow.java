package com.example.conversor.ui;

import com.example.conversor.config.Config;
import com.example.conversor.i18n.Language;
import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.components.Card;
import com.example.conversor.ui.components.ScrollablePanel;
import com.example.conversor.ui.components.SegmentButton;
import com.example.conversor.ui.components.ThemedScrollBarUI;
import com.example.conversor.ui.support.Fonts;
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

import static com.example.conversor.ui.components.Widgets.topAligned;
import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.bg;

/**
 * Main window: header on top, Conversion/Operations tabs on the left and the trace on the right.
 */
public final class MainWindow {
    private final JFrame frame = new JFrame();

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

        TracePanel tracePanel = new TracePanel();
        ConversionPanel conversion = new ConversionPanel(tracePanel);
        OperationsPanel operations = new OperationsPanel(tracePanel);

        // ---------- Body layout: tabbed controls on the left, trace on the right ----------
        CardLayout tabsLayout = new CardLayout();
        ScrollablePanel leftCol = new ScrollablePanel();
        leftCol.setLayout(tabsLayout);
        leftCol.setOpaque(false);
        leftCol.add(topAligned(conversion), "conv");
        leftCol.add(topAligned(operations), "op");

        // Tab bar styled like the operator selector
        Card tabBar = new Card(() -> CARD, () -> BORDER, 14);
        tabBar.setLayout(new GridLayout(1, 2, 6, 0));
        tabBar.setBorder(new EmptyBorder(5, 5, 5, 5));
        ButtonGroup tabGroup = new ButtonGroup();
        String[][] tabs = {{"conv", "conv.title"}, {"op", "op.title"}};
        for (String[] tab : tabs) {
            SegmentButton t = new SegmentButton("");
            t.setOutlined(false);
            t.setFont(Fonts.ui(Font.BOLD, 15));
            t.setBorder(new EmptyBorder(9, 0, 9, 0));
            Texts.bind(t, tab[1]);
            t.setSelected(tab[0].equals("conv"));
            t.addActionListener(e -> {
                tabsLayout.show(leftCol, tab[0]);
                leftCol.revalidate();
                if (tab[0].equals("conv")) conversion.focusInput();
                else operations.focusInput();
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
        b.gridx = 1; b.weightx = 1; b.insets = new Insets(0, 18, 0, 0); body.add(tracePanel, b);
        root.add(body, BorderLayout.CENTER);

        frame.setContentPane(root);
        applyLanguage();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        conversion.focusInput();
    }

    // Update UI texts according to the current language
    private void applyLanguage() {
        frame.setTitle(Messages.get("title"));
        Texts.apply(frame.getContentPane());
        frame.getContentPane().revalidate();
        frame.getContentPane().repaint();
    }
}

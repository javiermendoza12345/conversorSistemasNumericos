package com.example.conversor.ui;

import com.example.conversor.config.Config;
import com.example.conversor.i18n.Language;
import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.components.FlatButton;
import com.example.conversor.ui.components.LineRoleBorder;
import com.example.conversor.ui.components.SegmentButton;
import com.example.conversor.ui.icons.ChevronIcon;
import com.example.conversor.ui.icons.ThemeIcon;
import com.example.conversor.ui.support.Fonts;
import com.example.conversor.ui.support.Palette;
import com.example.conversor.ui.support.Texts;
import com.example.conversor.ui.support.Themes;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.bg;
import static com.example.conversor.ui.support.Themes.fg;

/**
 * Header with title plus language, help and theme controls (replaces the native menu bar,
 * which cannot follow the dark palette). Changes are saved to the config and reported to the
 * window through the given callbacks.
 */
class HeaderBar extends JPanel {
    private final FlatButton langBtn = FlatButton.onHeader();
    private final Runnable onLanguageChanged;

    /**
     * Creates the header.
     *
     * @param onLanguageChanged runs after a new language is chosen and saved
     * @param onThemeChanged    runs after the theme is switched and saved
     * @param onHelp            runs when the help button is pressed
     */
    HeaderBar(Runnable onLanguageChanged, Runnable onThemeChanged, Runnable onHelp) {
        super(new BorderLayout());
        this.onLanguageChanged = onLanguageChanged;
        setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = fg(new JLabel(), () -> ON_PRIMARY);
        Texts.bind(title, "title");
        title.setFont(Fonts.ui(Font.BOLD, 22));
        JLabel subtitle = fg(new JLabel(), () -> HEADER_SUB);
        Texts.bind(subtitle, "app.subtitle");
        subtitle.setFont(Fonts.ui(Font.PLAIN, 14));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        add(titles, BorderLayout.CENTER);

        langBtn.setText(Messages.language().displayName());
        langBtn.setIcon(new ChevronIcon(() -> ON_PRIMARY));
        langBtn.setHorizontalTextPosition(SwingConstants.LEADING);
        langBtn.setIconTextGap(8);
        Texts.bindTip(langBtn, "menu.language");
        langBtn.addActionListener(e -> showLanguagePopup());

        FlatButton helpBtn = FlatButton.onHeader();
        Texts.bind(helpBtn, "menu.help");
        Texts.bindTip(helpBtn, "tip.help");
        helpBtn.addActionListener(e -> onHelp.run());

        FlatButton themeBtn = FlatButton.onHeader();
        themeBtn.setIcon(new ThemeIcon());
        themeBtn.setBorder(new EmptyBorder(7, 10, 7, 10));
        Texts.bindTip(themeBtn, Palette.isDark() ? "tip.light" : "tip.dark");
        themeBtn.addActionListener(e -> {
            Themes.apply(!Palette.isDark());
            Config.saveTheme(Palette.isDark() ? "dark" : "light");
            Texts.bindTip(themeBtn, Palette.isDark() ? "tip.light" : "tip.dark");
            onThemeChanged.run();
            Texts.apply(themeBtn);
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(langBtn);
        controls.add(helpBtn);
        controls.add(themeBtn);
        JPanel controlsWrap = new JPanel(new GridBagLayout());
        controlsWrap.setOpaque(false);
        controlsWrap.add(controls);
        add(controlsWrap, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, HEADER_FROM, getWidth(), 0, HEADER_TO));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }

    // Themed dropdown with the available languages, shown under the header button
    private void showLanguagePopup() {
        Language[] languages = Language.values();
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(new LineRoleBorder());
        JPanel list = bg(new JPanel(new GridLayout(languages.length, 1, 0, 4)), () -> CARD);
        list.setBorder(new EmptyBorder(6, 6, 6, 6));
        ButtonGroup group = new ButtonGroup();
        for (Language l : languages) {
            SegmentButton item = new SegmentButton(l.displayName());
            item.setOutlined(false);
            item.setFont(Fonts.ui(Font.PLAIN, 14));
            item.setHorizontalAlignment(SwingConstants.LEFT);
            item.setBorder(new EmptyBorder(8, 14, 8, 28));
            item.setSelected(l == Messages.language());
            item.addActionListener(e -> {
                popup.setVisible(false);
                Messages.setLanguage(l);
                Config.saveLanguage(l.code());
                langBtn.setText(l.displayName());
                onLanguageChanged.run();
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
}

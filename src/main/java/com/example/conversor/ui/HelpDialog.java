package com.example.conversor.ui;

import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.components.FlatButton;
import com.example.conversor.ui.components.ThemedScrollBarUI;
import com.example.conversor.ui.support.Fonts;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import static com.example.conversor.ui.support.Palette.CARD;
import static com.example.conversor.ui.support.Palette.TEXT;
import static com.example.conversor.ui.support.Themes.bg;
import static com.example.conversor.ui.support.Themes.fg;
import static com.example.conversor.ui.support.Themes.styleText;

/** Modal quick guide, opened from the header or with F1. */
final class HelpDialog {
    private HelpDialog() {}

    /**
     * Shows the guide in the current language and waits until it is closed.
     *
     * @param frame the window it belongs to
     */
    static void show(JFrame frame) {
        JDialog dialog = new JDialog(frame, Messages.get("help.title"), true);
        JTextArea ta = new JTextArea(Messages.get("help.text"));
        ta.setEditable(false);
        ta.setWrapStyleWord(true);
        ta.setLineWrap(true);
        ta.setFont(Fonts.ui(Font.PLAIN, 14));
        fg(ta, () -> TEXT);
        bg(ta, () -> CARD);
        styleText(ta);
        JScrollPane sp = bg(new JScrollPane(ta), () -> CARD);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new ThemedScrollBarUI(null));
        FlatButton close = FlatButton.primary();
        close.setText(Messages.get("button.close"));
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
}

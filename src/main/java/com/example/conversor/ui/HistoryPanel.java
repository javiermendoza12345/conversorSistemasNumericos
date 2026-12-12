package com.example.conversor.ui;

import com.example.conversor.history.History;
import com.example.conversor.history.HistoryEntry;
import com.example.conversor.ui.components.Card;
import com.example.conversor.ui.components.FlatButton;
import com.example.conversor.ui.components.ListRow;
import com.example.conversor.ui.support.Texts;

import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

import static com.example.conversor.ui.components.Widgets.heading;
import static com.example.conversor.ui.components.Widgets.hint;
import static com.example.conversor.ui.support.Palette.BORDER;
import static com.example.conversor.ui.support.Palette.CARD;

/** "Historial" tab: the latest conversions and operations; clicking one repeats it. */
class HistoryPanel extends Card {
    private static final DateTimeFormatter TODAY = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter OTHER_DAY = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final History history;
    private final Consumer<HistoryEntry> onSelect;
    private final JPanel rows = new JPanel();
    private final JLabel emptyLabel = hint("hist.empty");
    private final FlatButton clearBtn = FlatButton.secondary();

    /**
     * Creates the tab, which rebuilds its list whenever the history changes.
     *
     * @param history  the entries to list
     * @param onSelect receives the entry the user clicks
     */
    HistoryPanel(History history, Consumer<HistoryEntry> onSelect) {
        super(() -> CARD, () -> BORDER, 16);
        this.history = history;
        this.onSelect = onSelect;
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(16, 20, 18, 20));

        Texts.bind(clearBtn, "button.clearHistory");
        clearBtn.addActionListener(e -> history.clear());
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(heading("hist.title"));
        titles.add(hint("hist.subtitle"));
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(titles, BorderLayout.CENTER);
        JPanel clearWrap = new JPanel(new BorderLayout());
        clearWrap.setOpaque(false);
        clearWrap.add(clearBtn, BorderLayout.NORTH);
        header.add(clearWrap, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        add(rows, BorderLayout.CENTER);

        history.addListener(this::rebuild);
        rebuild();
    }

    private void rebuild() {
        rows.removeAll();
        if (history.entries().isEmpty()) {
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            // Not in the window while there are entries, so it may have missed a language change
            Texts.apply(emptyLabel);
            rows.add(emptyLabel);
        }
        for (HistoryEntry e : history.entries()) {
            if (rows.getComponentCount() > 0) rows.add(Box.createVerticalStrut(6));
            ListRow row = new ListRow(e.describe(), formatTime(e.time()));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.addActionListener(ev -> onSelect.accept(e));
            rows.add(row);
        }
        clearBtn.setEnabled(!history.entries().isEmpty());
        revalidate();
        repaint();
    }

    private static String formatTime(long millis) {
        LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
        return (t.toLocalDate().equals(LocalDate.now()) ? TODAY : OTHER_DAY).format(t);
    }
}

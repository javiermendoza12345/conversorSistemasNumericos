package com.example.conversor.ui.trace;

import com.example.conversor.core.Trace;
import com.example.conversor.i18n.Messages;
import com.example.conversor.ui.components.Card;
import com.example.conversor.ui.components.FlatButton;
import com.example.conversor.ui.components.LineRoleBorder;
import com.example.conversor.ui.components.SegmentButton;
import com.example.conversor.ui.components.ThemedScrollBarUI;
import com.example.conversor.ui.icons.StepIcon;
import com.example.conversor.ui.support.Fonts;
import com.example.conversor.ui.support.Texts;

import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import static com.example.conversor.ui.components.Widgets.*;
import static com.example.conversor.ui.support.Palette.*;
import static com.example.conversor.ui.support.Themes.bg;
import static com.example.conversor.ui.support.Themes.fg;
import static com.example.conversor.ui.support.Themes.styleText;

/**
 * Card with the trace viewer: copy/export/clear buttons, step-through controls and the color legend.
 */
public class TracePanel extends Card {
    // Playback speeds and the delay between steps, in milliseconds
    private static final String[] SPEEDS = {"0.5", "1", "2", "4"};
    private static final String DEFAULT_SPEED = "1";
    private static final int NORMAL_DELAY = 900;
    // Space kept for the step counter before the speed selector moves to its own row
    private static final int MIN_COUNTER_WIDTH = 200;

    private final TracePane traceArea = new TracePane();

    private final FlatButton firstBtn = iconButton(new StepIcon(StepIcon.Kind.FIRST), "tip.first");
    private final FlatButton prevBtn = iconButton(new StepIcon(StepIcon.Kind.PREV), "tip.prev");
    private final StepIcon playIcon = new StepIcon(StepIcon.Kind.PLAY);
    private final FlatButton playBtn = iconButton(playIcon, "tip.play");
    private final FlatButton nextBtn = iconButton(new StepIcon(StepIcon.Kind.NEXT), "tip.next");
    private final FlatButton allBtn = FlatButton.secondary();
    private final JLabel stepLabel = fg(new JLabel(), () -> MUTED);
    private final Timer playTimer = new Timer(NORMAL_DELAY, null);
    private final Map<String, SegmentButton> speedButtons = new LinkedHashMap<>();
    private String speed = DEFAULT_SPEED;
    // Folder of the last export, offered again next time
    private String exportDir;

    /** Creates the panel with an empty trace. */
    public TracePanel() {
        super(() -> CARD, () -> BORDER, 16);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(18, 20, 20, 20));

        traceArea.setFont(Fonts.code(Font.PLAIN, 14));
        fg(traceArea, () -> TEXT);
        bg(traceArea, () -> TRACE_BG);
        styleText(traceArea);
        traceArea.setMargin(new Insets(14, 16, 14, 16));
        // On a language change the trace shown is written again in the new language
        Texts.bindRefresh(traceArea, traceArea::relocalize);
        JScrollPane traceScroll = bg(new JScrollPane(traceArea), () -> TRACE_BG);
        traceScroll.setBorder(new LineRoleBorder());
        bg(traceScroll.getViewport(), () -> TRACE_BG);
        traceScroll.getVerticalScrollBar().setUI(new ThemedScrollBarUI(null));
        traceScroll.getHorizontalScrollBar().setUI(new ThemedScrollBarUI(null));

        add(buildHeader(), BorderLayout.NORTH);
        add(traceScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(buildStepBar(), BorderLayout.NORTH);
        footer.add(buildLegend(), BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Shows a new trace in full, followed by the final line (label key and result).
     *
     * @param trace    the steps of the calculation
     * @param finalKey key of the label before the result, e.g. "final"
     * @param result   the result, appended to the label
     */
    public void show(Trace trace, String finalKey, String result) {
        traceArea.show(() -> TraceLine.render(trace, Messages.get(finalKey) + result));
    }

    /**
     * Shows an error instead of a trace.
     *
     * @param message gives the message in the current language
     */
    public void showError(Supplier<String> message) {
        traceArea.show(() -> TraceLine.error(Messages.get("error.prefix") + message.get()));
    }

    /**
     * Adds the playback speed and the folder of the last export to the state saved on exit.
     *
     * @param state the values to save, keyed by setting
     */
    public void saveState(Map<String, String> state) {
        state.put("trace.speed", speed);
        if (exportDir != null) state.put("trace.exportDir", exportDir);
    }

    /**
     * Restores the playback speed and the export folder, ignoring unknown speeds.
     *
     * @param state the values read from the config
     */
    public void restoreState(Map<String, String> state) {
        String saved = state.get("trace.speed");
        setSpeed(speedButtons.containsKey(saved) ? saved : DEFAULT_SPEED);
        exportDir = state.get("trace.exportDir");
    }

    private void setSpeed(String value) {
        speed = value;
        speedButtons.get(value).setSelected(true);
        int delay = (int) Math.round(NORMAL_DELAY / Double.parseDouble(value));
        playTimer.setDelay(delay);
        playTimer.setInitialDelay(delay);
        // Apply the new speed right away instead of after the pending step
        if (playTimer.isRunning()) playTimer.restart();
    }

    private JComponent buildHeader() {
        FlatButton copyTraceBtn = FlatButton.secondary();
        Texts.bind(copyTraceBtn, "button.copy");
        FlatButton exportTraceBtn = FlatButton.secondary();
        Texts.bind(exportTraceBtn, "button.export");
        Texts.bindTip(exportTraceBtn, "tip.export");
        FlatButton clearTraceBtn = FlatButton.secondary();
        Texts.bind(clearTraceBtn, "button.clear");
        copyTraceBtn.addActionListener(e -> copyToClipboard(traceArea.fullText()));
        exportTraceBtn.addActionListener(e -> exportTrace(exportTraceBtn));
        clearTraceBtn.addActionListener(e -> traceArea.clear());

        JPanel traceButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        traceButtons.setOpaque(false);
        traceButtons.add(copyTraceBtn);
        traceButtons.add(exportTraceBtn);
        traceButtons.add(clearTraceBtn);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(heading("trace.title"), BorderLayout.CENTER);
        titleRow.add(traceButtons, BorderLayout.EAST);
        // The subtitle gets the full width so the buttons do not cut it in narrow windows
        JLabel subtitle = hint("trace.subtitle");
        subtitle.setBorder(new EmptyBorder(4, 0, 0, 0));
        JPanel traceHeader = new JPanel(new BorderLayout());
        traceHeader.setOpaque(false);
        traceHeader.add(titleRow, BorderLayout.NORTH);
        traceHeader.add(subtitle, BorderLayout.SOUTH);
        traceHeader.setBorder(new EmptyBorder(0, 0, 14, 0));
        return traceHeader;
    }

    // Saves the whole trace as a text file chosen by the user
    private void exportTrace(FlatButton button) {
        String trace = traceArea.fullText();
        if (trace.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, Messages.get("export.empty"), Messages.get("export.title"),
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser(exportDir) {
            @Override
            public void approveSelection() {
                // A name without extension is saved as .txt, so that is the file that may be overwritten
                File target = TraceExport.withExtension(getSelectedFile().toPath()).toFile();
                if (target.exists() && JOptionPane.showConfirmDialog(this,
                        Messages.format("export.overwrite", target.getName()), Messages.get("export.title"),
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                    return;
                }
                super.approveSelection();
            }
        };
        chooser.setDialogTitle(Messages.get("export.title"));
        chooser.setFileFilter(new FileNameExtensionFilter(Messages.get("export.filter"), "txt"));
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(),
                TraceExport.fileName(Messages.get("export.filePrefix"), LocalDateTime.now())));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path file = TraceExport.withExtension(chooser.getSelectedFile().toPath());
        try {
            TraceExport.write(file, TraceExport.document(Messages.get("title"), trace, LocalDateTime.now()));
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, Messages.format("export.failed", file, ex.getMessage()),
                    Messages.get("export.title"), JOptionPane.ERROR_MESSAGE);
            return;
        }
        Path dir = file.toAbsolutePath().getParent();
        if (dir != null && Files.isDirectory(dir)) exportDir = dir.toString();
        // Brief confirmation on the button itself
        button.setText(Messages.get("export.done"));
        Timer restore = new Timer(2000, e -> button.setText(Messages.get("button.export")));
        restore.setRepeats(false);
        restore.start();
    }

    // Color legend for the trace highlighting
    private JComponent buildLegend() {
        // Wraps to the width of this card, which is already up to date while the window resizes
        JPanel legend = new JPanel(new LegendLayout(() -> getWidth() - getInsets().left - getInsets().right));
        legend.setOpaque(false);
        legend.setBorder(new EmptyBorder(10, 0, 0, 0));
        legend.add(legendItem("legend.section", () -> ACCENT_TEXT));
        legend.add(legendItem("legend.digit", () -> DIGIT));
        legend.add(legendItem("legend.result", () -> SUCCESS));
        JLabel separator = fg(new JLabel("·"), () -> MUTED);
        separator.setFont(Fonts.ui(Font.PLAIN, 12));
        legend.add(separator);
        legend.add(hint("legend.click"));
        return legend;
    }

    // Step-through controls: reveal the trace one line at a time
    private JComponent buildStepBar() {
        Texts.bind(allBtn, "button.showAll");
        Texts.bindTip(allBtn, "tip.showAll");
        stepLabel.setFont(Fonts.ui(Font.PLAIN, 12));
        // Counter text depends on the language, so refresh it when the language changes
        Texts.bindRefresh(stepLabel, this::updateStepBar);
        traceArea.setOnStepChange(this::updateStepBar);

        playTimer.addActionListener(e -> {
            traceArea.next();
            if (traceArea.atEnd()) playTimer.stop();
            updateStepBar();
        });
        playBtn.addActionListener(e -> {
            if (playTimer.isRunning()) {
                playTimer.stop();
            } else {
                if (!traceArea.isStepping() || traceArea.atEnd()) traceArea.first();
                if (!traceArea.atEnd()) playTimer.start();
            }
            updateStepBar();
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
        JPanel speedSelector = buildSpeedSelector();
        stepBar.add(speedSelector, BorderLayout.EAST);
        // In a narrow window the speed selector moves to its own row so the counter stays readable
        stepBar.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int needed = stepButtons.getPreferredSize().width + speedSelector.getPreferredSize().width + MIN_COUNTER_WIDTH;
                boolean below = stepBar.getWidth() < needed;
                if (below == (speedSelector.getParent() == stepBar && isBelow(stepBar, speedSelector))) return;
                stepBar.remove(speedSelector);
                speedSelector.setBorder(new EmptyBorder(below ? 8 : 0, 0, 0, 0));
                ((FlowLayout) speedSelector.getLayout()).setAlignment(below ? FlowLayout.LEFT : FlowLayout.RIGHT);
                stepBar.add(speedSelector, below ? BorderLayout.SOUTH : BorderLayout.EAST);
                stepBar.revalidate();
            }
        });
        updateStepBar();
        return stepBar;
    }

    private static boolean isBelow(JPanel bar, JComponent c) {
        return BorderLayout.SOUTH.equals(((BorderLayout) bar.getLayout()).getConstraints(c));
    }

    // Segmented "0.5× 1× 2× 4×" selector for the playback speed
    private JPanel buildSpeedSelector() {
        // Small vertical gap so the segments line up with the taller step buttons
        JPanel selector = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        selector.setOpaque(false);
        JLabel label = hint("speed.label");
        label.setBorder(new EmptyBorder(0, 0, 0, 4));
        selector.add(label);
        ButtonGroup group = new ButtonGroup();
        for (String value : SPEEDS) {
            SegmentButton b = new SegmentButton(value + "×");
            b.setFont(Fonts.ui(Font.BOLD, 12));
            b.setBorder(new EmptyBorder(6, 9, 6, 9));
            Texts.bindTip(b, "tip.speed");
            b.addActionListener(e -> setSpeed(value));
            group.add(b);
            selector.add(b);
            speedButtons.put(value, b);
        }
        setSpeed(DEFAULT_SPEED);
        return selector;
    }

    private void updateStepBar() {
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
        String playTip = playing ? "tip.pause" : "tip.play";
        playIcon.setKind(playing ? StepIcon.Kind.PAUSE : StepIcon.Kind.PLAY);
        Texts.bindTip(playBtn, playTip);
        playBtn.setToolTipText(Messages.get(playTip));
        playBtn.repaint();
        if (n == 0) stepLabel.setText("");
        else if (stepping) stepLabel.setText(Messages.format("step.counter", traceArea.currentStep() + 1, n));
        else stepLabel.setText(Messages.format("step.total", n));
    }
}

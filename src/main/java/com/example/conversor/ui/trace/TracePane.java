package com.example.conversor.ui.trace;

import com.example.conversor.ui.support.Themeable;

import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.Element;
import javax.swing.text.Highlighter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static com.example.conversor.ui.support.Palette.*;

/**
 * Trace viewer that highlights each kind of line: stages, indented steps with the digit each
 * step produces, intermediate results and the final result. Clicking a line marks it.
 * The trace can also be revealed one step (non-blank line) at a time.
 */
public class TracePane extends JTextPane implements Themeable {
    // Builds the lines in the current language; called again when the language changes
    private Supplier<List<TraceLine>> source = Collections::emptyList;
    private List<TraceLine> lines = Collections.emptyList();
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

    /** Creates an empty, read-only viewer. */
    public TracePane() {
        setEditable(false);
        addCaretListener(e -> { if (!updating) markCaretLine(); });
    }

    /**
     * Shows a new trace in full. The source is called again whenever the language changes, see
     * {@link #relocalize()}.
     *
     * @param source builds the lines in the current language
     */
    public void show(Supplier<List<TraceLine>> source) {
        this.source = source;
        lines = source.get();
        error = lines.stream().anyMatch(l -> l.kind() == TraceLine.Kind.ERROR);
        stepLines.clear();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).kind() != TraceLine.Kind.BLANK) stepLines.add(i);
        }
        current = -1;
        refresh();
        onStepChange.run();
    }

    /** Shows an empty trace. */
    public void clear() { show(Collections::emptyList); }

    /** Shows the same trace in the current language, at the same step. */
    public void relocalize() {
        lines = source.get();
        refresh();
    }

    /** {@return the whole trace as plain text, even while only some steps are visible} */
    public String fullText() { return TraceLine.text(lines); }

    /**
     * Runs r whenever the visible step changes or a new trace is shown.
     *
     * @param r the listener; replaces the previous one
     */
    public void setOnStepChange(Runnable r) { onStepChange = r; }

    /** {@return the number of steps (non-blank lines), or 0 for an error, which cannot be stepped through} */
    public int stepCount() { return error ? 0 : stepLines.size(); }

    /** {@return the index of the last visible step, or -1 when the whole trace is shown} */
    public int currentStep() { return current; }

    /** {@return whether only some steps are visible} */
    public boolean isStepping() { return current >= 0; }

    /** {@return whether the last step is the one shown while stepping} */
    public boolean atEnd() { return isStepping() && current == stepCount() - 1; }

    /** Shows only the first step. */
    public void first() { if (stepCount() > 0) goTo(0); }

    /** Reveals one more step, starting at the first when the whole trace is shown. */
    public void next() {
        if (!isStepping()) first();
        else if (!atEnd()) goTo(current + 1);
    }

    /** Hides the last visible step, keeping at least the first one. */
    public void prev() { if (isStepping() && current > 0) goTo(current - 1); }

    /** Shows the whole trace and leaves step-through mode. */
    public void showAll() {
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
    public void themeChanged() { refresh(); }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        // No wrapping: long lines scroll horizontally
        return getParent() == null || getUI().getPreferredSize(this).width <= getParent().getWidth();
    }

    // Rebuilds the styled document with the current palette
    private void refresh() {
        StyledDocument doc = new DefaultStyledDocument();
        SimpleAttributeSet base = new SimpleAttributeSet();
        StyleConstants.setFontFamily(base, getFont().getFamily());
        StyleConstants.setFontSize(base, getFont().getSize());
        StyleConstants.setForeground(base, TEXT);
        // While stepping, only the lines up to the current step are shown
        int limit = isStepping() ? stepLines.get(current) : lines.size() - 1;
        try {
            for (int i = 0; i <= limit; i++) {
                String line = lines.get(i).text();
                int start = doc.getLength();
                SimpleAttributeSet chars = new SimpleAttributeSet(base);
                SimpleAttributeSet para = new SimpleAttributeSet();
                TraceLine.Kind kind = lines.get(i).kind();
                if (kind == TraceLine.Kind.ERROR) {
                    StyleConstants.setForeground(chars, ERROR_FG);
                } else if (kind == TraceLine.Kind.FINAL) {
                    StyleConstants.setBold(chars, true);
                    StyleConstants.setForeground(chars, SUCCESS);
                    StyleConstants.setBackground(chars, SUCCESS_SOFT);
                    StyleConstants.setFontSize(chars, getFont().getSize() + 2);
                } else if (kind == TraceLine.Kind.STAGE) {
                    StyleConstants.setBold(chars, true);
                    StyleConstants.setForeground(chars, ACCENT_TEXT);
                    if (i > 0) StyleConstants.setSpaceAbove(para, 10);
                } else if (kind == TraceLine.Kind.RESULT) {
                    StyleConstants.setBold(chars, true);
                    StyleConstants.setForeground(chars, SUCCESS);
                    StyleConstants.setLeftIndent(para, 18);
                } else if (kind == TraceLine.Kind.STEP) {
                    StyleConstants.setLeftIndent(para, 18);
                }
                doc.insertString(start, i < limit ? line + "\n" : line, chars);
                doc.setParagraphAttributes(start, line.length(), para, false);
                if (kind == TraceLine.Kind.STEP) highlightDigit(doc, start, lines.get(i).digitSpan(), chars);
                useFallbackFont(doc, start, line);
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

    private static void highlightDigit(StyledDocument doc, int start, int[] span, SimpleAttributeSet chars) {
        if (span == null) return;
        SimpleAttributeSet d = new SimpleAttributeSet(chars);
        StyleConstants.setBold(d, true);
        StyleConstants.setForeground(d, DIGIT);
        doc.setCharacterAttributes(start + span[0], span[1] - span[0], d, false);
    }

    /**
     * Shows the characters the code font lacks (e.g. the Chinese "最终") in the interface font. The code
     * font is a physical font without fallback, while the logical sans-serif font covers those scripts.
     */
    private void useFallbackFont(StyledDocument doc, int start, String line) {
        SimpleAttributeSet fallback = new SimpleAttributeSet();
        StyleConstants.setFontFamily(fallback, Font.SANS_SERIF);
        int i = 0;
        while (i < line.length()) {
            int from = getFont().canDisplayUpTo(line.substring(i));
            if (from < 0) return;
            from += i;
            int to = from;
            while (to < line.length() && !getFont().canDisplay(line.codePointAt(to))) {
                to += Character.charCount(line.codePointAt(to));
            }
            doc.setCharacterAttributes(start + from, to - from, fallback, false);
            i = to;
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
        if (!lines.isEmpty()) {
            Element line = getDocument().getDefaultRootElement().getElement(lineIndex);
            try {
                lineTag = h.addHighlight(line.getStartOffset(), line.getEndOffset(), linePainter);
            } catch (BadLocationException ignore) {}
        }
        repaint();
    }
}

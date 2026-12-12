package com.example.conversor.ui.trace;

import com.example.conversor.core.Trace;
import com.example.conversor.core.TraceKey;
import com.example.conversor.i18n.Messages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One line of the trace as shown: its text in the current language, its kind (for styling) and
 * where the digit produced by the step is.
 */
public final class TraceLine {
    /** How a line is styled. */
    public enum Kind {
        /** "Parsing ...", "Converting ...", "Operation: ..." */
        STAGE,
        /** One calculation step, shown indented */
        STEP,
        /** Intermediate "Result ..." line */
        RESULT,
        /** The final answer */
        FINAL,
        /** Empty line before the final answer */
        BLANK,
        /** Error message shown instead of a trace */
        ERROR
    }

    // Wrap the digit while formatting, to find it in the text whatever the language puts around it
    private static final char DIGIT_START = '\u0001';
    private static final char DIGIT_END = '\u0002';

    private final String text;
    private final Kind kind;
    private final int[] digitSpan;

    private TraceLine(String text, Kind kind, int[] digitSpan) {
        this.text = text;
        this.kind = kind;
        this.digitSpan = digitSpan;
    }

    /** {@return the text of the line, in the language it was rendered in} */
    public String text() { return text; }

    /** {@return how the line is styled} */
    public Kind kind() { return kind; }

    /** {@return the start (inclusive) and end (exclusive) of the digit this step produces in the text, or null when it has none} */
    public int[] digitSpan() { return digitSpan; }

    /**
     * The trace steps in the current language, a blank line and the final line.
     *
     * @param trace     the steps of the calculation
     * @param finalLine the final answer, already translated
     * @return the lines to show
     */
    public static List<TraceLine> render(Trace trace, String finalLine) {
        List<TraceLine> lines = new ArrayList<>();
        for (Trace.Step step : trace.entries()) lines.add(of(step, template(step.key())));
        lines.add(new TraceLine("", Kind.BLANK, null));
        lines.add(new TraceLine(finalLine, Kind.FINAL, null));
        return lines;
    }

    /**
     * {@return a single error line, shown instead of a trace}
     *
     * @param message the message, already translated
     */
    public static List<TraceLine> error(String message) {
        return Collections.singletonList(new TraceLine(message, Kind.ERROR, null));
    }

    /**
     * {@return the plain text of the lines, one per row}
     *
     * @param lines the lines
     */
    public static String text(List<TraceLine> lines) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(lines.get(i).text);
        }
        return sb.toString();
    }

    /**
     * {@return the template for a kind of line in the current language, falling back to English}
     *
     * @param key the kind of line
     */
    static String template(TraceKey key) {
        String name = "trace." + key.name();
        String t = Messages.get(name);
        return t.equals(name) ? key.english() : t;
    }

    /**
     * Fills a step into a template and finds the digit the step produces. The digit is wrapped in
     * control characters while formatting, so it is found wherever the template puts it.
     *
     * @param step     the step
     * @param template a {@link String#format} template taking the step's values
     * @return the line
     */
    static TraceLine of(Trace.Step step, String template) {
        Kind kind;
        switch (step.key().role()) {
            case STAGE: kind = Kind.STAGE; break;
            case RESULT: kind = Kind.RESULT; break;
            default: kind = Kind.STEP;
        }
        int d = step.key().digitArg();
        if (d < 0) return new TraceLine(step.format(template), kind, null);
        Object[] args = step.args().toArray();
        args[d] = DIGIT_START + step.args().get(d) + DIGIT_END;
        String marked = String.format(template, args);
        int start = marked.indexOf(DIGIT_START);
        int end = marked.indexOf(DIGIT_END);
        String text = marked.replace(String.valueOf(DIGIT_START), "").replace(String.valueOf(DIGIT_END), "");
        // A template that leaves out the digit just gets no highlight
        int[] span = start >= 0 && end > start ? new int[] {start, end - 1} : null;
        return new TraceLine(text, kind, span);
    }
}

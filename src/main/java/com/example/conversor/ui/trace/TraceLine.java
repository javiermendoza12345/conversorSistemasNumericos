package com.example.conversor.ui.trace;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recognizes the kinds of lines written by the Converter trace, so the viewer can style them.
 */
public final class TraceLine {
    public enum Kind {
        /** "Parsing ...", "Converting ...", "Operation: ..." */
        STAGE,
        /** One calculation step, shown indented */
        STEP,
        /** Intermediate "Result ..." line */
        RESULT,
        /** Last non-blank line: the final answer */
        FINAL,
        BLANK
    }

    // Group 1 is the digit (or value) produced by the step
    private static final Pattern[] DIGIT_PATTERNS = {
            Pattern.compile("rem (\\S+)$"),
            Pattern.compile("-> digit (\\S+)$"),
            Pattern.compile("^(?:Int )?[Ss]tep: acc=\\S+ \\* \\d+ \\+ (\\S+)$"),
            Pattern.compile("^Frac step: add (\\S+)/"),
            Pattern.compile("division: .* = (\\S+)$"),
    };

    private TraceLine() {}

    /** Index of the last non-blank line (0 when there is none). */
    public static int lastNonBlank(String[] lines) {
        int last = lines.length - 1;
        while (last > 0 && lines[last].trim().isEmpty()) last--;
        return last;
    }

    public static Kind kind(String line, int index, int lastNonBlank) {
        if (index == lastNonBlank && index > 0) return Kind.FINAL;
        if (line.startsWith("Parsing") || line.startsWith("Converting") || line.startsWith("Operation:")) return Kind.STAGE;
        if (line.startsWith("Result")) return Kind.RESULT;
        if (line.trim().isEmpty()) return Kind.BLANK;
        return Kind.STEP;
    }

    /** Start and end of the digit a step line produces, or null when the line has none. */
    public static int[] digitSpan(String line) {
        for (Pattern p : DIGIT_PATTERNS) {
            Matcher m = p.matcher(line);
            if (m.find()) return new int[] {m.start(1), m.end(1)};
        }
        return null;
    }
}

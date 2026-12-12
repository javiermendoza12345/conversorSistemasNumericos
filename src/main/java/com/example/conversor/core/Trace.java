package com.example.conversor.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Step-by-step log of a conversion or operation. Each step is a {@link TraceKey} and its values,
 * so it can be shown in any language; {@link #steps()} gives the English text.
 */
public class Trace {
    /** One line of the trace. */
    public static final class Step {
        private final TraceKey key;
        private final List<String> args;

        /**
         * Creates a line; see {@link Trace#add}.
         *
         * @param key  the kind of line
         * @param args its values, read-only
         */
        Step(TraceKey key, List<String> args) {
            this.key = key;
            this.args = args;
        }

        /** {@return the kind of line} */
        public TraceKey key() { return key; }

        /** {@return the values of the line, in the order its template uses them} */
        public List<String> args() { return args; }

        /**
         * The line with its values filled into the given template.
         *
         * @param template a {@link String#format} template taking the values in order, such as
         *                 {@link TraceKey#english()} or a translation using %1$s, %2$s...
         * @return the text of the line
         */
        public String format(String template) { return String.format(template, args.toArray()); }

        /** {@return the line in English} */
        @Override
        public String toString() { return format(key.english()); }
    }

    private final List<Step> entries = new ArrayList<>();

    /** Creates an empty trace. */
    public Trace() {}

    /**
     * Appends a line.
     *
     * @param key  the kind of line
     * @param args its values, kept as text
     */
    public void add(TraceKey key, Object... args) {
        String[] values = new String[args.length];
        for (int i = 0; i < args.length; i++) values[i] = String.valueOf(args[i]);
        entries.add(new Step(key, Collections.unmodifiableList(Arrays.asList(values))));
    }

    /** {@return the lines so far, read-only} */
    public List<Step> entries() { return Collections.unmodifiableList(entries); }

    /** {@return the lines in English} */
    public List<String> steps() {
        List<String> res = new ArrayList<>();
        for (Step s : entries) res.add(s.toString());
        return res;
    }

    /** {@return the lines in English, one per row} */
    @Override
    public String toString() { return String.join("\n", steps()); }
}

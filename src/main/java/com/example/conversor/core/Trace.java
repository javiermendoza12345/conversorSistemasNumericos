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

        Step(TraceKey key, List<String> args) {
            this.key = key;
            this.args = args;
        }

        public TraceKey key() { return key; }

        public List<String> args() { return args; }

        /** The line with its values filled into the given template. */
        public String format(String template) { return String.format(template, args.toArray()); }

        @Override
        public String toString() { return format(key.english()); }
    }

    private final List<Step> entries = new ArrayList<>();

    public void add(TraceKey key, Object... args) {
        String[] values = new String[args.length];
        for (int i = 0; i < args.length; i++) values[i] = String.valueOf(args[i]);
        entries.add(new Step(key, Collections.unmodifiableList(Arrays.asList(values))));
    }

    public List<Step> entries() { return Collections.unmodifiableList(entries); }

    /** The steps in English. */
    public List<String> steps() {
        List<String> res = new ArrayList<>();
        for (Step s : entries) res.add(s.toString());
        return res;
    }

    @Override
    public String toString() { return String.join("\n", steps()); }
}

package com.example.conversor.core;

import java.util.List;

/**
 * Error raised by the core, identified by an {@link ErrorKey} and its values so it can be shown in
 * any language. Its exception message is the English text.
 */
public interface CoreError {
    /** {@return which error this is} */
    ErrorKey key();

    /** {@return the values of the message, in the order its template uses them} */
    List<String> args();

    /**
     * The message with its values filled into the given template.
     *
     * @param template a {@link String#format} template taking the values in order
     * @return the text of the message
     */
    default String format(String template) { return String.format(template, args().toArray()); }

    /** Invalid input: a base, digit or argument the core cannot work with. */
    final class InvalidInput extends IllegalArgumentException implements CoreError {
        /** Which error this is. */
        private final ErrorKey key;
        /** Values of the message. */
        private final List<String> args;

        /**
         * Creates the error, with its English text as the message.
         *
         * @param key  which error this is
         * @param args its values, kept as text
         */
        public InvalidInput(ErrorKey key, Object... args) {
            this(key, values(args));
        }

        private InvalidInput(ErrorKey key, List<String> args) {
            super(String.format(key.english(), args.toArray()));
            this.key = key;
            this.args = args;
        }

        @Override public ErrorKey key() { return key; }

        @Override public List<String> args() { return args; }
    }

    /** Arithmetic that has no result, such as a division by zero. */
    final class Arithmetic extends ArithmeticException implements CoreError {
        /** Which error this is. */
        private final ErrorKey key;
        /** Values of the message. */
        private final List<String> args;

        /**
         * Creates the error, with its English text as the message.
         *
         * @param key  which error this is
         * @param args its values, kept as text
         */
        public Arithmetic(ErrorKey key, Object... args) {
            this(key, values(args));
        }

        private Arithmetic(ErrorKey key, List<String> args) {
            super(String.format(key.english(), args.toArray()));
            this.key = key;
            this.args = args;
        }

        @Override public ErrorKey key() { return key; }

        @Override public List<String> args() { return args; }
    }

    private static List<String> values(Object[] args) {
        String[] v = new String[args.length];
        for (int i = 0; i < args.length; i++) v[i] = String.valueOf(args[i]);
        return List.of(v);
    }
}

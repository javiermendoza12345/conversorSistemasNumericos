package com.example.conversor.core;

import java.util.List;

/**
 * Error raised by the core, identified by an {@link ErrorKey} and its values so it can be shown in
 * any language. Its exception message is the English text.
 */
public interface CoreError {
    ErrorKey key();

    List<String> args();

    /** The message with its values filled into the given template. */
    default String format(String template) { return String.format(template, args().toArray()); }

    /** Invalid input: a base, digit or argument the core cannot work with. */
    final class InvalidInput extends IllegalArgumentException implements CoreError {
        private final ErrorKey key;
        private final List<String> args;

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
        private final ErrorKey key;
        private final List<String> args;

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

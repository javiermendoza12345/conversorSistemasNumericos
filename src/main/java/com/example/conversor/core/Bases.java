package com.example.conversor.core;

/**
 * Digits, validation and descriptions for bases 2..36 (letters A..Z stand for digits above 9).
 */
public final class Bases {
    public static final int MIN = 2;
    public static final int MAX = 36;

    private Bases() {}

    public static void check(int base) {
        if (base < MIN || base > MAX) throw new CoreError.InvalidInput(ErrorKey.BASE_OUT_OF_RANGE, MIN, MAX);
    }

    public static int charToDigit(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'A' && c <= 'Z') return 10 + (c - 'A');
        if (c >= 'a' && c <= 'z') return 10 + (c - 'a');
        throw new CoreError.InvalidInput(ErrorKey.INVALID_DIGIT, c);
    }

    public static char digitToChar(int d) {
        if (d >= 0 && d <= 9) return (char) ('0' + d);
        return (char) ('A' + (d - 10));
    }

    /**
     * Complete number for a base: optional leading '-', at most one '.', and valid digits. The
     * fraction may end with a repeating block in parentheses, e.g. "0.1(6)".
     */
    public static boolean isValid(String s, int base) {
        if (s == null || s.isEmpty()) return false;
        String t = s.trim();
        if (!isValidPartial(t, base)) return false;
        // An opened repeating block must be closed
        return t.indexOf('(') < 0 || t.endsWith(")");
    }

    /**
     * Text that is still being typed: like {@link #isValid} but empty text, a lone '-' or '.' and an
     * unclosed repeating block are accepted, and surrounding spaces are not.
     */
    public static boolean isValidPartial(String s, int base) {
        if (s == null) return true;
        String t = s.startsWith("-") ? s.substring(1) : s;
        boolean dot = false;
        int open = -1;
        boolean closed = false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (closed) return false;
            if (c == '.') {
                if (dot || open >= 0) return false;
                dot = true;
                continue;
            }
            if (c == '(') {
                if (!dot || open >= 0) return false;
                open = i;
                continue;
            }
            if (c == ')') {
                // The block needs at least one digit
                if (open < 0 || i == open + 1) return false;
                closed = true;
                continue;
            }
            try {
                if (charToDigit(c) >= base) return false;
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return true;
    }

    /** Base with its highest digit when it uses letters, e.g. "10" or "16 (F)". */
    public static String displayName(int base) {
        if (base <= 10) return String.valueOf(base);
        return base + " (" + digitToChar(base - 1) + ")";
    }

    /** Compact description of the valid digits, e.g. "0–7" or "0–9, A–F". */
    public static String allowedRange(Integer base) {
        if (base == null) return "";
        String digits = "0–" + Math.min(base - 1, 9);
        if (base <= 10) return digits;
        char last = digitToChar(base - 1);
        return digits + ", " + (last == 'A' ? "A" : "A–" + last);
    }
}

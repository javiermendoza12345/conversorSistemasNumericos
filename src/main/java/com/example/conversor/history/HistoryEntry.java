package com.example.conversor.history;

/**
 * One successful conversion or operation, with what is needed to repeat it.
 */
public final class HistoryEntry {
    /** What was calculated. */
    public enum Kind {
        /** A number converted from one base to another */
        CONVERSION,
        /** An operation between two numbers */
        OPERATION
    }

    private static final String SEP = "\t";

    private final Kind kind;
    private final long time;
    // Conversion: value, from, to. Operation: a, baseA, op, b, baseB, resultBase
    private final String a;
    private final int baseA;
    private final char op;
    private final String b;
    private final int baseB;
    private final int resultBase;
    private final String result;

    private HistoryEntry(Kind kind, long time, String a, int baseA, char op, String b, int baseB, int resultBase, String result) {
        this.kind = kind;
        this.time = time;
        this.a = a;
        this.baseA = baseA;
        this.op = op;
        this.b = b;
        this.baseB = baseB;
        this.resultBase = resultBase;
        this.result = result;
    }

    /**
     * A conversion.
     *
     * @param time   when it was done, in milliseconds since the epoch
     * @param value  the number converted
     * @param from   its base
     * @param to     the target base
     * @param result the number in the target base
     * @return the entry
     */
    public static HistoryEntry conversion(long time, String value, int from, int to, String result) {
        return new HistoryEntry(Kind.CONVERSION, time, value, from, ' ', "", 0, to, result);
    }

    /**
     * An operation.
     *
     * @param time       when it was done, in milliseconds since the epoch
     * @param a          the first operand
     * @param baseA      its base
     * @param op         one of '+', '-', '*' and '/'
     * @param b          the second operand
     * @param baseB      its base
     * @param resultBase the base of the result
     * @param result     the result
     * @return the entry
     */
    public static HistoryEntry operation(long time, String a, int baseA, char op, String b, int baseB, int resultBase, String result) {
        return new HistoryEntry(Kind.OPERATION, time, a, baseA, op, b, baseB, resultBase, result);
    }

    /** {@return what was calculated} */
    public Kind kind() { return kind; }
    /** {@return when it was done, in milliseconds since the epoch} */
    public long time() { return time; }
    /** {@return the number converted, or operand A} */
    public String a() { return a; }
    /** {@return the origin base, or the base of A} */
    public int baseA() { return baseA; }
    /** {@return the operator, or ' ' for a conversion} */
    public char op() { return op; }
    /** {@return operand B, or "" for a conversion} */
    public String b() { return b; }
    /** {@return the base of B, or 0 for a conversion} */
    public int baseB() { return baseB; }
    /** {@return the target base of the conversion or of the operation result} */
    public int resultBase() { return resultBase; }
    /** {@return the result, in resultBase} */
    public String result() { return result; }

    /**
     * Same calculation, ignoring when it was done.
     *
     * @param o the other entry
     * @return whether both have the same inputs
     */
    public boolean sameAs(HistoryEntry o) {
        return kind == o.kind && a.equals(o.a) && baseA == o.baseA && op == o.op && b.equals(o.b)
                && baseB == o.baseB && resultBase == o.resultBase;
    }

    /** {@return a readable form, e.g. "101101.1 (2) → 2D.8 (16)" or "FF (16) + 17 (10) = 272 (10)"} */
    public String describe() {
        if (kind == Kind.CONVERSION) {
            return a + " (" + baseA + ") → " + result + " (" + resultBase + ")";
        }
        return a + " (" + baseA + ") " + opSymbol(op) + " " + b + " (" + baseB + ") = " + result + " (" + resultBase + ")";
    }

    /**
     * {@return the symbol shown for an operator: + − × ÷}
     *
     * @param op one of '+', '-', '*' and '/'
     */
    public static String opSymbol(char op) {
        switch (op) {
            case '-': return "−";
            case '*': return "×";
            case '/': return "÷";
            default: return String.valueOf(op);
        }
    }

    /** {@return one line for the config file: the fields separated by tabs} */
    public String encode() {
        if (kind == Kind.CONVERSION) {
            return String.join(SEP, "C", String.valueOf(time), a, String.valueOf(baseA), String.valueOf(resultBase), result);
        }
        return String.join(SEP, "O", String.valueOf(time), a, String.valueOf(baseA), String.valueOf(op), b,
                String.valueOf(baseB), String.valueOf(resultBase), result);
    }

    /**
     * The entry written by {@link #encode}, or null when the text is not a valid entry.
     *
     * @param s a line from the config file
     * @return the entry, or null
     */
    public static HistoryEntry decode(String s) {
        if (s == null) return null;
        String[] f = s.split(SEP, -1);
        try {
            if (f.length == 6 && f[0].equals("C")) {
                return conversion(Long.parseLong(f[1]), f[2], Integer.parseInt(f[3]), Integer.parseInt(f[4]), f[5]);
            }
            if (f.length == 9 && f[0].equals("O") && f[4].length() == 1) {
                return operation(Long.parseLong(f[1]), f[2], Integer.parseInt(f[3]), f[4].charAt(0), f[5],
                        Integer.parseInt(f[6]), Integer.parseInt(f[7]), f[8]);
            }
        } catch (NumberFormatException ignore) {}
        return null;
    }
}

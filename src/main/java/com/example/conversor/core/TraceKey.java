package com.example.conversor.core;

/**
 * Kinds of trace line, with their English text. The interface can show them in other languages
 * through templates that take the same arguments.
 */
public enum TraceKey {
    PARSE("Parsing '%s' from base %s", Role.STAGE),
    DIGIT_STEP("Step: acc=%s * %s + %s", Role.STEP, 2),
    RESULT_DECIMAL("Result (decimal): %s", Role.RESULT),
    PARSE_FRACTION("Parsing decimal-ish '%s' from base %s", Role.STAGE),
    INT_STEP("Int step: acc=%s * %s + %s", Role.STEP, 2),
    FRAC_STEP("Frac step: add %s/(%s^%s) = %s", Role.STEP, 0),
    // Arguments: block, its value, base, fraction length, base, block length, amount added
    REPEAT_STEP("Repeat step: period (%s) adds %s/(%s^%s * (%s^%s - 1)) = %s", Role.STEP),
    CONVERT("Converting decimal %s to base %s", Role.STAGE),
    CONVERT_FRACTION("Converting decimal %s (= %s) to base %s", Role.STAGE),
    RESULT("Result: %s", Role.RESULT),
    DIVIDE_STEP("%s / %s = %s rem %s", Role.STEP, 3),
    FRAC_DIGIT_STEP("Frac step: frac*%s = %s -> digit %s", Role.STEP, 2),
    REPEATS("Remainder repeats: digits from position %s repeat forever (period %s)", Role.STEP),
    TRUNCATED("Fraction truncated to %s digits", Role.STEP),
    OPERATION("Operation: '%s' (base %s) %s '%s' (base %s) -> base %s", Role.STAGE),
    FRACTION_DIVISION("Floating division: %s / %s = %s", Role.STEP, 2),
    INTEGER_DIVISION("Integer division: %s / %s = %s", Role.STEP, 2);

    /** What a line does in the calculation. */
    public enum Role {
        /** Start of a part of the calculation */
        STAGE,
        /** One calculation step */
        STEP,
        /** Value a stage arrives at */
        RESULT
    }

    private final String english;
    private final Role role;
    private final int digitArg;

    TraceKey(String english, Role role) { this(english, role, -1); }

    TraceKey(String english, Role role, int digitArg) {
        this.english = english;
        this.role = role;
        this.digitArg = digitArg;
    }

    /** String.format template with the English text. */
    public String english() { return english; }

    public Role role() { return role; }

    /** Index of the argument holding the digit (or value) the step produces, or -1. */
    public int digitArg() { return digitArg; }
}

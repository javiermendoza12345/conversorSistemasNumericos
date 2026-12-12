package com.example.conversor.core;

/**
 * Kinds of trace line, with their English text. The interface can show them in other languages
 * through templates that take the same arguments.
 */
public enum TraceKey {
    /** Start of reading an integer. Arguments: number, base. */
    PARSE("Parsing '%s' from base %s", Role.STAGE),
    /** One digit of an integer. Arguments: value so far, base, digit. */
    DIGIT_STEP("Step: acc=%s * %s + %s", Role.STEP, 2),
    /** Value of the number read. Arguments: value. */
    RESULT_DECIMAL("Result (decimal): %s", Role.RESULT),
    /** Start of reading a number with a fractional part. Arguments: number, base. */
    PARSE_FRACTION("Parsing decimal-ish '%s' from base %s", Role.STAGE),
    /** One digit of the integer part. Arguments: value so far, base, digit. */
    INT_STEP("Int step: acc=%s * %s + %s", Role.STEP, 2),
    /** One digit after the point. Arguments: digit, base, position, amount added. */
    FRAC_STEP("Frac step: add %s/(%s^%s) = %s", Role.STEP, 0),
    /**
     * The repeating block. Arguments: block, its value, base, fraction length, base, block length,
     * amount added.
     */
    REPEAT_STEP("Repeat step: period (%s) adds %s/(%s^%s * (%s^%s - 1)) = %s", Role.STEP),
    /** Start of writing an integer in the target base. Arguments: value, base. */
    CONVERT("Converting decimal %s to base %s", Role.STAGE),
    /** Start of writing a fraction in the target base. Arguments: decimal value, exact fraction, base. */
    CONVERT_FRACTION("Converting decimal %s (= %s) to base %s", Role.STAGE),
    /** The number in the target base. Arguments: result. */
    RESULT("Result: %s", Role.RESULT),
    /** One division by the base. Arguments: dividend, base, quotient, remainder (the digit). */
    DIVIDE_STEP("%s / %s = %s rem %s", Role.STEP, 3),
    /** One fractional digit in the target base. Arguments: base, remainder times base, digit. */
    FRAC_DIGIT_STEP("Frac step: frac*%s = %s -> digit %s", Role.STEP, 2),
    /** A remainder was seen before, so the digits repeat. Arguments: position, period length. */
    REPEATS("Remainder repeats: digits from position %s repeat forever (period %s)", Role.STEP),
    /** The fraction reached the digit limit. Arguments: limit. */
    TRUNCATED("Fraction truncated to %s digits", Role.STEP),
    /** Start of an operation. Arguments: a, base of a, operator, b, base of b, result base. */
    OPERATION("Operation: '%s' (base %s) %s '%s' (base %s) -> base %s", Role.STAGE),
    /** Exact division. Arguments: a, b, quotient. */
    FRACTION_DIVISION("Floating division: %s / %s = %s", Role.STEP, 2),
    /** Division of integers, rounded toward zero. Arguments: a, b, quotient. */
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

    /** {@return a String.format template with the English text} */
    public String english() { return english; }

    /** {@return what the line does in the calculation} */
    public Role role() { return role; }

    /** {@return the index of the argument holding the digit (or value) the step produces, or -1} */
    public int digitArg() { return digitArg; }
}

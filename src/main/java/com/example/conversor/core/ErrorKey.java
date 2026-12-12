package com.example.conversor.core;

/**
 * Errors the core can report, with their English text. The interface can show them in other
 * languages through templates that take the same arguments.
 */
public enum ErrorKey {
    /** A base outside 2..36. Arguments: lowest base, highest base. */
    BASE_OUT_OF_RANGE("Base must be between %s and %s"),
    /** A character that is not a digit or letter. Arguments: the character. */
    INVALID_DIGIT("Invalid digit: %s"),
    /** A digit too large for its base. Arguments: the digit, the base. */
    DIGIT_NOT_IN_BASE("Digit '%s' not valid for base %s"),
    /** A fractional number given where only integers are read. */
    FRACTION_NOT_EXPECTED("Input contains fractional part; use parseRational instead"),
    /** A repeating block that is not "(digits)" at the end. */
    BAD_REPEATING_PART("Repeating part must be written as (digits) at the end"),
    /** A negative limit of fractional digits. */
    NEGATIVE_FRACTION_DIGITS("Fraction digits must not be negative"),
    /** An operator other than + - * /. Arguments: the operator. */
    UNSUPPORTED_OPERATOR("Unsupported op: %s"),
    /** A division by zero. */
    DIVISION_BY_ZERO("Division by zero");

    private final String english;

    ErrorKey(String english) { this.english = english; }

    /** {@return a String.format template with the English text} */
    public String english() { return english; }
}

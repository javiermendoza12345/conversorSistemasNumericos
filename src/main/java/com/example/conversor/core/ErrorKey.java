package com.example.conversor.core;

/**
 * Errors the core can report, with their English text. The interface can show them in other
 * languages through templates that take the same arguments.
 */
public enum ErrorKey {
    BASE_OUT_OF_RANGE("Base must be between %s and %s"),
    INVALID_DIGIT("Invalid digit: %s"),
    DIGIT_NOT_IN_BASE("Digit '%s' not valid for base %s"),
    FRACTION_NOT_EXPECTED("Input contains fractional part; use parseRational instead"),
    BAD_REPEATING_PART("Repeating part must be written as (digits) at the end"),
    NEGATIVE_FRACTION_DIGITS("Fraction digits must not be negative"),
    UNSUPPORTED_OPERATOR("Unsupported op: %s"),
    DIVISION_BY_ZERO("Division by zero");

    private final String english;

    ErrorKey(String english) { this.english = english; }

    /** String.format template with the English text. */
    public String english() { return english; }
}

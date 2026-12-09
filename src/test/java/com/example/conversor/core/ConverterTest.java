package com.example.conversor.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConverterTest {

    private static String convert(String value, int from, int to) {
        return Converter.convert(value, from, to, new Trace());
    }

    @Test
    void convertsIntegers() {
        assertEquals("FF", convert("255", 10, 16));
        assertEquals("11111111", convert("FF", 16, 2));
        assertEquals("Z", convert("35", 10, 36));
        assertEquals("-1010", convert("-10", 10, 2));
        assertEquals("0", convert("0", 2, 16));
    }

    @Test
    void convertsFractions() {
        assertEquals("2D.8", convert("101101.1", 2, 16));
        assertEquals("0.1", convert("0.5", 10, 2));
        assertEquals("-A.4", convert("-10.25", 10, 16));
    }

    @Test
    void limitsRepeatingFractionsTo20Digits() {
        String res = convert("0.1", 10, 2);
        assertEquals(20, res.substring(res.indexOf('.') + 1).length());
    }

    @Test
    void usesTheGivenFractionDigitLimit() {
        assertEquals("0.0001", Converter.convert("0.1", 10, 2, new Trace(), 4));
        assertEquals("0.00011001100110011001100110011001", Converter.convert("0.1", 10, 2, new Trace(), 32));
        assertEquals("0.333", Converter.operate("1", 10, "3", 10, '/', 10, new Trace(), 3));
        // A fraction that ends within the limit is not padded
        assertEquals("2D.8", Converter.convert("101101.1", 2, 16, new Trace(), 5));
    }

    @Test
    void tracesWhenTheFractionIsCut() {
        Trace cut = new Trace();
        Converter.convert("0.1", 10, 2, cut, 4);
        assertTrue(cut.steps().contains("Fraction truncated to 4 digits"));
        Trace exact = new Trace();
        Converter.convert("0.5", 10, 2, exact, 4);
        assertTrue(exact.steps().stream().noneMatch(s -> s.startsWith("Fraction truncated")));
    }

    @Test
    void zeroFractionDigitsKeepsTheIntegerPart() {
        assertEquals("1", Converter.convert("1.5", 10, 2, new Trace(), 0));
        assertThrows(IllegalArgumentException.class, () -> Converter.convert("1.5", 10, 2, new Trace(), -1));
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> convert("102", 2, 10));
        assertThrows(IllegalArgumentException.class, () -> convert("1", 1, 10));
        assertThrows(IllegalArgumentException.class, () -> convert("1", 10, 37));
    }

    @Test
    void recordsEachStepOfTheConversion() {
        Trace trace = new Trace();
        Converter.convert("13", 10, 2, trace);
        List<String> steps = trace.steps();
        assertEquals("Parsing '13' from base 10", steps.get(0));
        assertTrue(steps.contains("Step: acc=1 * 10 + 3"));
        assertTrue(steps.contains("Converting decimal 13 to base 2"));
        assertTrue(steps.contains("13 / 2 = 6 rem 1"));
        assertEquals("Result: 1101", steps.get(steps.size() - 1));
        assertEquals(String.join("\n", steps), trace.toString());
    }

    @Test
    void operatesAcrossBases() {
        Trace trace = new Trace();
        assertEquals("272", Converter.operate("FF", 16, "17", 10, '+', 10, trace));
        assertEquals("Operation: 'FF' (base 16) + '17' (base 10) -> base 10", trace.steps().get(0));
        assertEquals("-1", Converter.operate("1", 2, "2", 10, '-', 10, new Trace()));
        assertEquals("1100", Converter.operate("3", 10, "4", 10, '*', 2, new Trace()));
        assertEquals("1.8", Converter.operate("3", 10, "2", 10, '/', 16, new Trace()));
        assertEquals("1.5", Converter.operate("1.1", 2, "0", 10, '+', 10, new Trace()));
    }

    @Test
    void failsOnDivisionByZero() {
        assertThrows(ArithmeticException.class, () -> Converter.operate("1", 10, "0", 10, '/', 10, new Trace()));
        assertThrows(ArithmeticException.class, () -> Converter.operate("1.5", 10, "0", 10, '/', 10, new Trace()));
    }

    @Test
    void rejectsUnknownOperator() {
        assertThrows(IllegalArgumentException.class, () -> Converter.operate("1", 10, "2", 10, '%', 10, new Trace()));
    }
}

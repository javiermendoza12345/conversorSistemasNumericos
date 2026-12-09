package com.example.conversor.core;

import org.junit.jupiter.api.Test;

import java.math.MathContext;

import static org.junit.jupiter.api.Assertions.*;

class RationalTest {

    @Test
    void keepsLowestTermsWithAPositiveDenominator() {
        assertEquals(Rational.of(1, 2), Rational.of(-3, -6));
        assertEquals("-1/2", Rational.of(3, -6).toString());
        assertEquals("4", Rational.of(8, 2).toString());
        assertThrows(ArithmeticException.class, () -> Rational.of(1, 0));
    }

    @Test
    void doesExactArithmetic() {
        Rational third = Rational.of(1, 3);
        assertEquals(Rational.of(1, 1), third.add(third).add(third));
        assertEquals(Rational.of(1, 6), Rational.of(1, 2).subtract(third));
        assertEquals(Rational.of(1, 9), third.multiply(third));
        assertEquals(Rational.of(3, 2), Rational.of(1, 2).divide(third));
        assertThrows(ArithmeticException.class, () -> third.divide(Rational.ZERO));
    }

    @Test
    void showsDecimals() {
        MathContext mc = new MathContext(5);
        assertEquals("0.25", Rational.of(1, 4).toDecimalString(mc));
        assertEquals("0.33333…", Rational.of(1, 3).toDecimalString(mc));
        assertEquals(-2, Rational.of(-7, 3).integerPart().intValue());
    }
}

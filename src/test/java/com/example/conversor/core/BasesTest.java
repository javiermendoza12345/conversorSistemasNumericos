package com.example.conversor.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BasesTest {

    @Test
    void mapsDigitsBothWays() {
        assertEquals(0, Bases.charToDigit('0'));
        assertEquals(10, Bases.charToDigit('A'));
        assertEquals(10, Bases.charToDigit('a'));
        assertEquals(35, Bases.charToDigit('Z'));
        assertEquals('7', Bases.digitToChar(7));
        assertEquals('F', Bases.digitToChar(15));
        assertThrows(IllegalArgumentException.class, () -> Bases.charToDigit('#'));
    }

    @Test
    void validatesCompleteNumbers() {
        assertTrue(Bases.isValid("101101.1", 2));
        assertTrue(Bases.isValid("-ff", 16));
        assertTrue(Bases.isValid(" 42 ", 10));
        assertFalse(Bases.isValid("102", 2));
        assertFalse(Bases.isValid("1.2.3", 10));
        assertFalse(Bases.isValid("G", 16));
        assertFalse(Bases.isValid("", 10));
        assertFalse(Bases.isValid(null, 10));
    }

    @Test
    void acceptsARepeatingBlockAtTheEnd() {
        assertTrue(Bases.isValid("0.(3)", 10));
        assertTrue(Bases.isValid("-1.0(0011)", 2));
        assertFalse(Bases.isValid("0.(3", 10));
        assertFalse(Bases.isValid("0.()", 10));
        assertFalse(Bases.isValid("(3)", 10));
        assertFalse(Bases.isValid("0.(3)1", 10));
        assertFalse(Bases.isValid("0.(2)", 2));
        assertTrue(Bases.isValidPartial("0.(", 10));
        assertTrue(Bases.isValidPartial("0.1(6", 10));
        assertFalse(Bases.isValidPartial("1(", 10));
        assertFalse(Bases.isValidPartial("0.((", 10));
    }

    @Test
    void acceptsTextBeingTyped() {
        assertTrue(Bases.isValidPartial("", 2));
        assertTrue(Bases.isValidPartial("-", 2));
        assertTrue(Bases.isValidPartial("1.", 2));
        assertFalse(Bases.isValidPartial(" 1", 2));
        assertFalse(Bases.isValidPartial("1-", 2));
        assertFalse(Bases.isValidPartial("2", 2));
    }

    @Test
    void checksBaseRange() {
        Bases.check(2);
        Bases.check(36);
        assertThrows(IllegalArgumentException.class, () -> Bases.check(1));
        assertThrows(IllegalArgumentException.class, () -> Bases.check(37));
    }

    @Test
    void describesBases() {
        assertEquals("10", Bases.displayName(10));
        assertEquals("11 (A)", Bases.displayName(11));
        assertEquals("16 (F)", Bases.displayName(16));
        assertEquals("0–1", Bases.allowedRange(2));
        assertEquals("0–9, A", Bases.allowedRange(11));
        assertEquals("0–9, A–F", Bases.allowedRange(16));
        assertEquals("", Bases.allowedRange(null));
    }
}

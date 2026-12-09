package com.example.conversor.ui.trace;

import org.junit.jupiter.api.Test;

import static com.example.conversor.ui.trace.TraceLine.Kind.*;
import static org.junit.jupiter.api.Assertions.*;

class TraceLineTest {

    private static String digit(String line) {
        int[] span = TraceLine.digitSpan(line);
        return span == null ? null : line.substring(span[0], span[1]);
    }

    @Test
    void classifiesLines() {
        String[] lines = {"Parsing '13' from base 10", "Step: acc=0 * 10 + 1", "Result (decimal): 13", "", "Final: 1101", ""};
        int last = TraceLine.lastNonBlank(lines);
        assertEquals(4, last);
        assertEquals(STAGE, TraceLine.kind(lines[0], 0, last));
        assertEquals(STEP, TraceLine.kind(lines[1], 1, last));
        assertEquals(RESULT, TraceLine.kind(lines[2], 2, last));
        assertEquals(BLANK, TraceLine.kind(lines[3], 3, last));
        assertEquals(FINAL, TraceLine.kind(lines[4], 4, last));
        assertEquals(STAGE, TraceLine.kind("Converting decimal 13 to base 2", 1, last));
        assertEquals(STAGE, TraceLine.kind("Operation: '1' (base 2) + '1' (base 2) -> base 2", 1, last));
    }

    @Test
    void singleLineIsNotTheFinalResult() {
        assertEquals(STAGE, TraceLine.kind("Parsing '1' from base 2", 0, 0));
    }

    @Test
    void findsTheDigitEachStepProduces() {
        assertEquals("13", digit("45 / 16 = 2 rem 13"));
        assertEquals("8", digit("Frac step: frac*16 = 8.0 -> digit 8"));
        assertEquals("1", digit("Step: acc=0 * 2 + 1"));
        assertEquals("0", digit("Int step: acc=1 * 2 + 0"));
        assertEquals("1", digit("Frac step: add 1/(2^1) = 0.5"));
        assertEquals("2", digit("Integer division: 5 / 2 = 2"));
        assertNull(digit("Something else"));
    }
}

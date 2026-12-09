package com.example.conversor.history;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoryTest {

    private static HistoryEntry conv(long time, String value) {
        return HistoryEntry.conversion(time, value, 10, 2, "R" + value);
    }

    @Test
    void describesEntries() {
        assertEquals("101101.1 (2) → 2D.8 (16)", HistoryEntry.conversion(0, "101101.1", 2, 16, "2D.8").describe());
        assertEquals("FF (16) × 2 (10) = 510 (10)",
                HistoryEntry.operation(0, "FF", 16, '*', "2", 10, 10, "510").describe());
    }

    @Test
    void encodesAndDecodesEntries() {
        HistoryEntry c = HistoryEntry.conversion(123, "-1.5", 10, 16, "-1.8");
        HistoryEntry o = HistoryEntry.operation(456, "FF", 16, '/', "3", 10, 2, "1010101");
        for (HistoryEntry e : Arrays.asList(c, o)) {
            HistoryEntry back = HistoryEntry.decode(e.encode());
            assertNotNull(back);
            assertTrue(back.sameAs(e));
            assertEquals(e.time(), back.time());
            assertEquals(e.result(), back.result());
        }
    }

    @Test
    void ignoresInvalidSavedLines() {
        assertNull(HistoryEntry.decode(null));
        assertNull(HistoryEntry.decode("garbage"));
        assertNull(HistoryEntry.decode("C\tnot-a-number\t1\t10\t2\t1"));
        History h = History.decode(Arrays.asList("bad", conv(1, "5").encode()));
        assertEquals(1, h.entries().size());
    }

    @Test
    void keepsNewestFirstWithoutDuplicates() {
        History h = new History();
        h.add(conv(1, "1"));
        h.add(conv(2, "2"));
        h.add(conv(3, "1"));
        List<HistoryEntry> e = h.entries();
        assertEquals(2, e.size());
        assertEquals("1", e.get(0).a());
        assertEquals(3, e.get(0).time());
        assertEquals("2", e.get(1).a());
    }

    @Test
    void keepsAtMostTheLatestEntries() {
        History h = new History();
        for (int i = 0; i < History.MAX_ENTRIES + 5; i++) h.add(conv(i, String.valueOf(i)));
        assertEquals(History.MAX_ENTRIES, h.entries().size());
        assertEquals(String.valueOf(History.MAX_ENTRIES + 4), h.entries().get(0).a());
    }

    @Test
    void notifiesListenersOnChange() {
        History h = new History();
        int[] calls = {0};
        h.addListener(() -> calls[0]++);
        h.add(conv(1, "1"));
        h.clear();
        assertEquals(2, calls[0]);
        assertTrue(h.entries().isEmpty());
    }

    @Test
    void roundTripsThroughEncodedLines() {
        History h = new History();
        h.add(conv(1, "1"));
        h.add(HistoryEntry.operation(2, "A", 16, '+', "1", 2, 10, "11"));
        History back = History.decode(h.encode());
        assertEquals(2, back.entries().size());
        assertEquals(HistoryEntry.Kind.OPERATION, back.entries().get(0).kind());
    }
}

package com.example.conversor.ui.trace;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TraceExportTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 11, 15, 38);

    @Test
    void suggestsANameWithTheDate() {
        assertEquals("traza-20261211-1538.txt", TraceExport.fileName("traza", TIME));
    }

    @Test
    void addsTheExtensionOnlyWhenMissing(@TempDir Path dir) {
        assertEquals(dir.resolve("pasos.txt"), TraceExport.withExtension(dir.resolve("pasos")));
        assertEquals(dir.resolve("pasos.log"), TraceExport.withExtension(dir.resolve("pasos.log")));
    }

    @Test
    void writesTitleTimeAndTraceAsUtf8(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("t.txt");
        TraceExport.write(file, TraceExport.document("进制转换器", "Result: 0.(3)\n\nFinal: 0.(3)\n", TIME));
        String nl = System.lineSeparator();
        assertEquals("进制转换器" + nl + "2026-12-11 15:38" + nl + nl + "Result: 0.(3)" + nl + nl + "Final: 0.(3)" + nl,
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }
}

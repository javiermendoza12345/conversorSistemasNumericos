package com.example.conversor.ui.trace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Builds and writes the plain-text file a trace is exported to. */
final class TraceExport {
    static final String EXTENSION = ".txt";

    private TraceExport() {}

    /** Suggested file name, e.g. "traza-20261211-1538.txt". */
    static String fileName(String prefix, LocalDateTime time) {
        return prefix + "-" + time.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + EXTENSION;
    }

    /** Adds ".txt" when the chosen name has no extension. */
    static Path withExtension(Path file) {
        String name = file.getFileName().toString();
        return name.contains(".") ? file : file.resolveSibling(name + EXTENSION);
    }

    /** File contents: a title line, the export time and the trace, with the system's line endings. */
    static String document(String title, String trace, LocalDateTime time) {
        String text = title + "\n" + time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n\n"
                + trace.strip() + "\n";
        return text.replace("\n", System.lineSeparator());
    }

    static void write(Path file, String contents) throws IOException {
        Files.write(file, contents.getBytes(StandardCharsets.UTF_8));
    }
}

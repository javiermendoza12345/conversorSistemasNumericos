package com.example.conversor.ui.trace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Builds and writes the plain-text file a trace is exported to. */
final class TraceExport {
    /** Extension of the exported files. */
    static final String EXTENSION = ".txt";

    private TraceExport() {}

    /**
     * Suggested file name, e.g. "traza-20261211-1538.txt".
     *
     * @param prefix translated start of the name, e.g. "traza"
     * @param time   when the export happens
     * @return the name, with the extension
     */
    static String fileName(String prefix, LocalDateTime time) {
        return prefix + "-" + time.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + EXTENSION;
    }

    /**
     * Adds ".txt" when the chosen name has no extension.
     *
     * @param file the file chosen by the user
     * @return the file to write
     */
    static Path withExtension(Path file) {
        String name = file.getFileName().toString();
        return name.contains(".") ? file : file.resolveSibling(name + EXTENSION);
    }

    /**
     * File contents: a title line, the export time and the trace, with the system's line endings.
     *
     * @param title the application title in the current language
     * @param trace the whole trace, one line per row
     * @param time  when the export happens
     * @return the text to write
     */
    static String document(String title, String trace, LocalDateTime time) {
        String text = title + "\n" + time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n\n"
                + trace.strip() + "\n";
        return text.replace("\n", System.lineSeparator());
    }

    /**
     * Writes the contents in UTF-8, replacing the file if it exists.
     *
     * @param file     where to write
     * @param contents text built by {@link #document}
     * @throws IOException if the file cannot be written
     */
    static void write(Path file, String contents) throws IOException {
        Files.write(file, contents.getBytes(StandardCharsets.UTF_8));
    }
}

package com.example.conversor.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * User preferences and session state (language, theme, last inputs, history) stored in
 * ~/.conversor.properties.
 */
public final class Config {
    private static Path file = Paths.get(System.getProperty("user.home"), ".conversor.properties");

    private Config() {}

    /** Uses another file, for tests. */
    static void useFile(Path path) { file = path; }

    public static String loadLanguage() {
        return get("language");
    }

    public static void saveLanguage(String code) {
        put("language", code);
    }

    public static String loadTheme() {
        return get("theme");
    }

    public static void saveTheme(String theme) {
        put("theme", theme);
    }

    /** All saved values. */
    public static Map<String, String> getAll() {
        Properties p = read();
        Map<String, String> all = new HashMap<>();
        for (String k : p.stringPropertyNames()) all.put(k, p.getProperty(k));
        return all;
    }

    public static String get(String key) {
        return read().getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return read().getProperty(key, defaultValue);
    }

    public static void put(String key, String value) {
        Properties p = read();
        p.setProperty(key, value);
        write(p);
    }

    /** Saves several values with a single write, keeping the other saved settings. */
    public static void putAll(Map<String, String> values) {
        Properties p = read();
        p.putAll(values);
        write(p);
    }

    /** Values saved with {@link #putList}, in order. */
    public static List<String> getList(String prefix) {
        Properties p = read();
        List<String> list = new ArrayList<>();
        for (int i = 0; p.containsKey(prefix + "." + i); i++) list.add(p.getProperty(prefix + "." + i));
        return list;
    }

    /** Replaces a list saved as prefix.0, prefix.1, ... */
    public static void putList(String prefix, List<String> values) {
        Properties p = read();
        p.stringPropertyNames().stream()
                .filter(k -> k.startsWith(prefix + ".") && k.substring(prefix.length() + 1).matches("\\d+"))
                .forEach(p::remove);
        for (int i = 0; i < values.size(); i++) p.setProperty(prefix + "." + i, values.get(i));
        write(p);
    }

    private static Properties read() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException e) {
            // missing or unreadable file: use defaults
        }
        return p;
    }

    private static void write(Properties p) {
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(out, "Conversor config");
        } catch (IOException e) {
            // ignore write errors
        }
    }
}

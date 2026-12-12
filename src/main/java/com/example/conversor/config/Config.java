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
 *
 * <p>Every call reads the file again, and every change writes it at once, so the file is the only
 * copy of the settings. A missing or unreadable file reads as empty and write errors are ignored:
 * losing the settings must never stop the application.
 */
public final class Config {
    private static Path file = Paths.get(System.getProperty("user.home"), ".conversor.properties");

    private Config() {}

    /**
     * Uses another file, for tests.
     *
     * @param path the file to read and write from now on
     */
    static void useFile(Path path) { file = path; }

    /** {@return the saved language code, or null} */
    public static String loadLanguage() {
        return get("language");
    }

    /**
     * Saves the language.
     *
     * @param code a {@link com.example.conversor.i18n.Language} code
     */
    public static void saveLanguage(String code) {
        put("language", code);
    }

    /** {@return the saved theme, "light" or "dark", or null} */
    public static String loadTheme() {
        return get("theme");
    }

    /**
     * Saves the theme.
     *
     * @param theme "light" or "dark"
     */
    public static void saveTheme(String theme) {
        put("theme", theme);
    }

    /** {@return all saved values, as a copy} */
    public static Map<String, String> getAll() {
        Properties p = read();
        Map<String, String> all = new HashMap<>();
        for (String k : p.stringPropertyNames()) all.put(k, p.getProperty(k));
        return all;
    }

    /**
     * {@return the saved value, or null}
     *
     * @param key the setting
     */
    public static String get(String key) {
        return read().getProperty(key);
    }

    /**
     * {@return the saved value, or defaultValue when there is none}
     *
     * @param key          the setting
     * @param defaultValue value for a setting never saved
     */
    public static String get(String key, String defaultValue) {
        return read().getProperty(key, defaultValue);
    }

    /**
     * Saves one value, keeping the other saved settings.
     *
     * @param key   the setting
     * @param value its new value
     */
    public static void put(String key, String value) {
        Properties p = read();
        p.setProperty(key, value);
        write(p);
    }

    /**
     * Saves several values with a single write, keeping the other saved settings.
     *
     * @param values the settings and their new values
     */
    public static void putAll(Map<String, String> values) {
        Properties p = read();
        p.putAll(values);
        write(p);
    }

    /**
     * {@return the values saved with {@link #putList}, in order; empty when there are none}
     *
     * @param prefix the name of the list
     */
    public static List<String> getList(String prefix) {
        Properties p = read();
        List<String> list = new ArrayList<>();
        for (int i = 0; p.containsKey(prefix + "." + i); i++) list.add(p.getProperty(prefix + "." + i));
        return list;
    }

    /**
     * Replaces a list saved as prefix.0, prefix.1, ...
     *
     * @param prefix the name of the list
     * @param values the new items, which replace all the old ones
     */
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

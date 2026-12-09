package com.example.conversor.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * User preferences (language and theme) stored in ~/.conversor.properties.
 */
public final class Config {
    private static final String FILENAME = System.getProperty("user.home") + File.separator + ".conversor.properties";

    private Config() {}

    public static String loadLanguage() {
        return load("language");
    }

    public static void saveLanguage(String code) {
        save("language", code);
    }

    public static String loadTheme() {
        return load("theme");
    }

    public static void saveTheme(String theme) {
        save("theme", theme);
    }

    private static Properties read() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(FILENAME)) {
            p.load(in);
        } catch (IOException e) {
            // missing or unreadable file: use defaults
        }
        return p;
    }

    private static String load(String key) {
        return read().getProperty(key);
    }

    // Keeps the other saved settings when updating one key
    private static void save(String key, String value) {
        Properties p = read();
        p.setProperty(key, value);
        try (FileOutputStream out = new FileOutputStream(FILENAME)) {
            p.store(out, "Conversor config");
        } catch (IOException e) {
            // ignore write errors
        }
    }
}

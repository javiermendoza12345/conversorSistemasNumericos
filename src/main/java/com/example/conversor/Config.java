package main.java.com.example.conversor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {
    private static final String FILENAME = System.getProperty("user.home") + File.separator + ".conversor.properties";

    public static String loadLanguage() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(FILENAME)) {
            p.load(in);
            return p.getProperty("language");
        } catch (IOException e) {
            return null;
        }
    }

    public static void saveLanguage(String code) {
        Properties p = new Properties();
        p.setProperty("language", code);
        try (FileOutputStream out = new FileOutputStream(FILENAME)) {
            p.store(out, "Conversor config");
        } catch (IOException e) {
            // ignore write errors
        }
    }
}

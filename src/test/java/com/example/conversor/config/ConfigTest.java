package com.example.conversor.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @TempDir
    Path dir;

    @BeforeEach
    void useTempFile() {
        Config.useFile(dir.resolve("conversor.properties"));
    }

    @AfterEach
    void restoreFile() {
        Config.useFile(Paths.get(System.getProperty("user.home"), ".conversor.properties"));
    }

    @Test
    void missingFileGivesDefaults() {
        assertNull(Config.get("tab"));
        assertEquals("conv", Config.get("tab", "conv"));
        assertTrue(Config.getList("history").isEmpty());
    }

    @Test
    void savingKeepsTheOtherKeys() {
        Config.saveLanguage("en");
        Map<String, String> state = new HashMap<>();
        state.put("tab", "op");
        state.put("conv.value", "FF");
        Config.putAll(state);
        Config.saveTheme("dark");
        assertEquals("en", Config.loadLanguage());
        assertEquals("dark", Config.loadTheme());
        assertEquals("op", Config.get("tab"));
        assertEquals("FF", Config.getAll().get("conv.value"));
    }

    @Test
    void replacesSavedLists() {
        Config.put("history.size", "keep me");
        Config.putList("history", Arrays.asList("a", "b\tc", "d"));
        assertEquals(Arrays.asList("a", "b\tc", "d"), Config.getList("history"));
        Config.putList("history", Collections.singletonList("x"));
        assertEquals(Collections.singletonList("x"), Config.getList("history"));
        assertNull(Config.get("history.1"));
        assertEquals("keep me", Config.get("history.size"));
    }
}

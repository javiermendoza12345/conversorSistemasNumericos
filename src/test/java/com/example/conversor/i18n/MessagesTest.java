package com.example.conversor.i18n;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

class MessagesTest {

    @AfterEach
    void restoreLanguage() {
        Messages.setLanguage(Language.ES);
    }

    @Test
    void everyLanguageFileHasTheSameKeys() throws Exception {
        // Each file must define every key itself, not inherit the Spanish text
        Set<String> spanish = keysInFile("messages.properties");
        assertFalse(spanish.isEmpty());
        assertEquals(spanish, keysInFile("messages_en.properties"));
        assertEquals(spanish, keysInFile("messages_pt.properties"));
        assertEquals(spanish, keysInFile("messages_zh.properties"));
    }

    @Test
    void loadsTheBundleOfEachLanguage() {
        for (Language l : Language.values()) {
            String expected = l == Language.ES ? "" : l.code();
            assertEquals(expected, Messages.load(l).getLocale().getLanguage(), "bundle for " + l);
        }
    }

    private static Set<String> keysInFile(String name) throws Exception {
        Properties p = new Properties();
        try (Reader r = new InputStreamReader(MessagesTest.class.getResourceAsStream("/i18n/" + name), StandardCharsets.UTF_8)) {
            p.load(r);
        }
        return new TreeSet<>(p.stringPropertyNames());
    }

    @Test
    void returnsTextsInTheSelectedLanguage() {
        Messages.setLanguage(Language.ES);
        assertEquals("Convertir", Messages.get("button.convert"));
        Messages.setLanguage(Language.EN);
        assertEquals("Convert", Messages.get("button.convert"));
        assertEquals("Step 3 of 18", Messages.format("step.counter", 3, 18));
        Messages.setLanguage(Language.ZH);
        assertEquals("中文", Messages.language().displayName());
    }

    @Test
    void keepsTrailingSpacesAndLineBreaks() {
        Messages.setLanguage(Language.EN);
        assertTrue(Messages.get("allowed.a").endsWith(": "));
        assertTrue(Messages.get("help.text").contains("\n"));
    }

    @Test
    void fallsBackToTheKeyWhenUntranslated() {
        assertEquals("base.7", Messages.get("base.7"));
    }

    @Test
    void unknownLanguageCodeMeansSpanish() {
        assertEquals(Language.ES, Language.fromCode(null));
        assertEquals(Language.ES, Language.fromCode("fr"));
        assertEquals(Language.PT, Language.fromCode("pt"));
    }
}

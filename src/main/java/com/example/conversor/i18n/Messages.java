package com.example.conversor.i18n;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Interface texts in the current language, read from i18n/messages*.properties
 * (messages.properties holds the Spanish texts).
 */
public final class Messages {
    private static final String BUNDLE = "i18n.messages";

    private static Language language = Language.ES;
    private static ResourceBundle bundle = load(language);

    private Messages() {}

    public static Language language() { return language; }

    public static void setLanguage(Language l) {
        language = l;
        bundle = load(l);
    }

    /** Text for the key, or the key itself when it has no translation. */
    public static String get(String key) {
        return bundle.containsKey(key) ? bundle.getString(key) : key;
    }

    public static String format(String key, Object... args) {
        return String.format(get(key), args);
    }

    static ResourceBundle load(Language l) {
        // No fallback to the system locale: Spanish must not turn into English on an English system
        Locale locale = l == Language.ES ? Locale.ROOT : Locale.forLanguageTag(l.code());
        return ResourceBundle.getBundle(BUNDLE, locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }
}

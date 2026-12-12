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

    /** {@return the current language} */
    public static Language language() { return language; }

    /**
     * Changes the language of every text read from now on. Visible texts are updated by
     * {@code ui.support.Texts}.
     *
     * @param l the new language
     */
    public static void setLanguage(Language l) {
        language = l;
        bundle = load(l);
    }

    /**
     * Text for the key, or the key itself when it has no translation.
     *
     * @param key a key of messages.properties
     * @return the text in the current language
     */
    public static String get(String key) {
        return bundle.containsKey(key) ? bundle.getString(key) : key;
    }

    /**
     * {@return the text for the key with its values filled in by {@link String#format}}
     *
     * @param key  a key of messages.properties
     * @param args the values of the text
     */
    public static String format(String key, Object... args) {
        return String.format(get(key), args);
    }

    /**
     * {@return the texts of one language, without falling back to the system locale}
     *
     * @param l the language
     */
    static ResourceBundle load(Language l) {
        // No fallback to the system locale: Spanish must not turn into English on an English system
        Locale locale = l == Language.ES ? Locale.ROOT : Locale.forLanguageTag(l.code());
        return ResourceBundle.getBundle(BUNDLE, locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }
}

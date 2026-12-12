package com.example.conversor.i18n;

/**
 * Interface languages, with the code stored in the config and the name shown in the selector.
 */
public enum Language {
    /** Spanish, the default (messages.properties) */
    ES("es", "Español"),
    /** English */
    EN("en", "English"),
    /** Portuguese */
    PT("pt", "Português"),
    /** Simplified Chinese */
    ZH("zh", "中文");

    private final String code;
    private final String displayName;

    Language(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    /** {@return the code stored in the config and used as the bundle locale, e.g. "pt"} */
    public String code() { return code; }

    /** {@return the name of the language in itself, as shown in the selector} */
    public String displayName() { return displayName; }

    /**
     * The language with the given code, or Spanish when the code is missing or unknown.
     *
     * @param code a code saved in the config, or null
     * @return the language
     */
    public static Language fromCode(String code) {
        for (Language l : values()) if (l.code.equals(code)) return l;
        return ES;
    }
}

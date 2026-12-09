package com.example.conversor.i18n;

/**
 * Interface languages, with the code stored in the config and the name shown in the selector.
 */
public enum Language {
    ES("es", "Español"),
    EN("en", "English"),
    PT("pt", "Português"),
    ZH("zh", "中文");

    private final String code;
    private final String displayName;

    Language(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String code() { return code; }

    public String displayName() { return displayName; }

    /** The language with the given code, or Spanish when the code is missing or unknown. */
    public static Language fromCode(String code) {
        for (Language l : values()) if (l.code.equals(code)) return l;
        return ES;
    }
}

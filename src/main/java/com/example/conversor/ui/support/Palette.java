package com.example.conversor.ui.support;

import java.awt.Color;

/**
 * Colors of the current theme. The values are swapped by {@link Themes#apply(boolean)}, so
 * components read them when painting (or register a role with {@link Themes#fg}/{@link Themes#bg}).
 */
public final class Palette {
    /** Window background behind the cards. */
    public static Color BG;
    /** Cards, dialogs and popups. */
    public static Color CARD;
    /** Text fields and combo boxes. */
    public static Color FIELD_BG;
    /** Card and field outlines. */
    public static Color BORDER;
    /** Main buttons, selected segments, focus and caret. */
    public static Color PRIMARY;
    /** Main buttons under the mouse. */
    public static Color PRIMARY_HOVER;
    /** Accent text: results, captions and trace stages. */
    public static Color ACCENT_TEXT;
    /** Background of the result box. */
    public static Color PRIMARY_SOFT;
    /** Outline of the result box and text selection. */
    public static Color PRIMARY_LINE;
    /** Secondary buttons and rows under the mouse, and disabled buttons. */
    public static Color HOVER_SOFT;
    /** Normal text. */
    public static Color TEXT;
    /** Hints, captions and disabled icons. */
    public static Color MUTED;
    /** Error text. */
    public static Color ERROR_FG;
    /** Background of the result box showing an error. */
    public static Color ERROR_SOFT;
    /** Outline of the result box showing an error. */
    public static Color ERROR_LINE;
    /** Background of the trace. */
    public static Color TRACE_BG;
    /** Scroll bar thumbs. */
    public static Color SCROLL_THUMB;
    /** Left end of the header gradient. */
    public static Color HEADER_FROM;
    /** Right end of the header gradient. */
    public static Color HEADER_TO;
    /** Header subtitle. */
    public static Color HEADER_SUB;
    /** Trace results. */
    public static Color SUCCESS;
    /** Background of the final result in the trace. */
    public static Color SUCCESS_SOFT;
    /** Digit produced by each trace step. */
    public static Color DIGIT;
    /** Text on the primary color and the header, in both themes. */
    public static final Color ON_PRIMARY = Color.WHITE;

    private static boolean dark;

    static {
        load(false);
    }

    private Palette() {}

    /** {@return whether the dark theme is loaded} */
    public static boolean isDark() { return dark; }

    /**
     * Sets every color for a theme; components pick them up when repainted or restyled.
     *
     * @param darkMode true for the dark theme, false for the light one
     */
    static void load(boolean darkMode) {
        dark = darkMode;
        if (dark) {
            BG = new Color(0x0F1520);
            CARD = new Color(0x182030);
            FIELD_BG = new Color(0x111827);
            BORDER = new Color(0x2D3748);
            PRIMARY = new Color(0x4C6EF5);
            PRIMARY_HOVER = new Color(0x3B5BDB);
            ACCENT_TEXT = new Color(0x91A7FF);
            PRIMARY_SOFT = new Color(0x1B2440);
            PRIMARY_LINE = new Color(0x2F3E73);
            HOVER_SOFT = new Color(0x232D40);
            TEXT = new Color(0xE5E7EB);
            MUTED = new Color(0x9AA3B2);
            ERROR_FG = new Color(0xFF8787);
            ERROR_SOFT = new Color(0x2F1A20);
            ERROR_LINE = new Color(0x6B2C35);
            TRACE_BG = new Color(0x121926);
            SCROLL_THUMB = new Color(0x3A4558);
            HEADER_FROM = new Color(0x1F2D6E);
            HEADER_TO = new Color(0x34489E);
            HEADER_SUB = new Color(0xB8C4F0);
            SUCCESS = new Color(0x69DB7C);
            SUCCESS_SOFT = new Color(0x1A2E22);
            DIGIT = new Color(0xFFA94D);
        } else {
            BG = new Color(0xF1F4F9);
            CARD = Color.WHITE;
            FIELD_BG = Color.WHITE;
            BORDER = new Color(0xDCE1EA);
            PRIMARY = new Color(0x3B5BDB);
            PRIMARY_HOVER = new Color(0x2B45B0);
            ACCENT_TEXT = new Color(0x2B45B0);
            PRIMARY_SOFT = new Color(0xEDF2FF);
            PRIMARY_LINE = new Color(0xC5D0F5);
            HOVER_SOFT = new Color(0xF3F4F6);
            TEXT = new Color(0x1F2937);
            MUTED = new Color(0x6B7280);
            ERROR_FG = new Color(0xC92A2A);
            ERROR_SOFT = new Color(0xFFF0F0);
            ERROR_LINE = new Color(0xF5C2C2);
            TRACE_BG = new Color(0xFAFBFD);
            SCROLL_THUMB = new Color(0xC9CFDA);
            HEADER_FROM = new Color(0x364FC7);
            HEADER_TO = new Color(0x5C7CFA);
            HEADER_SUB = new Color(0xDBE4FF);
            SUCCESS = new Color(0x2B8A3E);
            SUCCESS_SOFT = new Color(0xEBFBEE);
            DIGIT = new Color(0xD9480F);
        }
    }
}

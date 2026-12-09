package com.example.conversor.ui.support;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;

/** Fonts used by the interface: a sans-serif for text and a monospaced one for numbers and the trace. */
public final class Fonts {
    private static Boolean hasConsolas;

    private Fonts() {}

    public static Font ui(int style, float size) {
        return new Font(Font.SANS_SERIF, style, Math.round(size));
    }

    public static Font code(int style, float size) {
        if (hasConsolas == null) {
            hasConsolas = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains("Consolas");
        }
        return new Font(hasConsolas ? "Consolas" : Font.MONOSPACED, style, Math.round(size));
    }
}

package com.example.conversor.ui.trace;

import com.example.conversor.core.Converter;
import com.example.conversor.core.Trace;
import com.example.conversor.core.TraceKey;
import com.example.conversor.i18n.Language;
import com.example.conversor.i18n.Messages;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.conversor.ui.trace.TraceLine.Kind.*;
import static org.junit.jupiter.api.Assertions.*;

class TraceLineTest {

    @AfterEach
    void restoreLanguage() {
        Messages.setLanguage(Language.ES);
    }

    private static List<TraceLine> render(String value, int from, int to) {
        Trace trace = new Trace();
        String res = Converter.convert(value, from, to, trace);
        return TraceLine.render(trace, "Final: " + res);
    }

    private static String digit(TraceLine line) {
        int[] span = line.digitSpan();
        return span == null ? null : line.text().substring(span[0], span[1]);
    }

    @Test
    void classifiesLines() {
        Messages.setLanguage(Language.EN);
        List<TraceLine> lines = render("13", 10, 2);
        assertEquals("Parsing '13' from base 10", lines.get(0).text());
        assertEquals(STAGE, lines.get(0).kind());
        assertEquals(STEP, lines.get(1).kind());
        assertEquals(RESULT, lines.get(3).kind());
        assertEquals(STAGE, lines.get(4).kind());
        assertEquals(BLANK, lines.get(lines.size() - 2).kind());
        assertEquals("Final: 1101", lines.get(lines.size() - 1).text());
        assertEquals(FINAL, lines.get(lines.size() - 1).kind());
    }

    @Test
    void writesTheLinesInTheCurrentLanguage() {
        Messages.setLanguage(Language.ES);
        List<TraceLine> lines = render("45", 10, 16);
        assertEquals("Lectura de '45' en base 10", lines.get(0).text());
        assertEquals("Conversión de 45 (decimal) a base 16", lines.get(4).text());
        assertEquals("45 / 16 = 2 resto 13", lines.get(5).text());
        Messages.setLanguage(Language.ZH);
        assertEquals("读取 10 进制数 '45'", render("45", 10, 16).get(0).text());
    }

    @Test
    void findsTheDigitEachStepProducesInAnyLanguage() {
        for (Language l : Language.values()) {
            Messages.setLanguage(l);
            List<TraceLine> lines = render("45", 10, 16);
            assertEquals("4", digit(lines.get(1)), l + ": " + lines.get(1).text());
            assertEquals("13", digit(lines.get(5)), l + ": " + lines.get(5).text());
            List<TraceLine> frac = render("101101.1", 2, 16);
            TraceLine fracDigit = frac.stream().filter(t -> t.text().contains("16 = 8")).findFirst().orElseThrow();
            assertEquals("8", digit(fracDigit), l + ": " + fracDigit.text());
        }
    }

    @Test
    void everyLanguageHasEveryLineWithAllItsValues() {
        for (Language l : Language.values()) {
            Messages.setLanguage(l);
            for (TraceKey key : TraceKey.values()) {
                String template = TraceLine.template(key);
                // The files use numbered arguments, so the core's English text means the key is missing
                assertNotEquals(key.english(), template, l + " has no text for " + key);
                int count = key.english().split("%s", -1).length - 1;
                Object[] args = new Object[count];
                for (int i = 0; i < count; i++) args[i] = "<" + i + ">";
                String text = String.format(template, args);
                for (int i = 0; i < count; i++) assertTrue(text.contains("<" + i + ">"), l + " " + key + " lacks value " + i);
            }
        }
    }

    @Test
    void englishTextsMatchTheCoreTexts() {
        Messages.setLanguage(Language.EN);
        for (TraceKey key : TraceKey.values()) {
            int count = key.english().split("%s", -1).length - 1;
            Object[] args = new Object[count];
            for (int i = 0; i < count; i++) args[i] = "v" + i;
            assertEquals(String.format(key.english(), args), String.format(TraceLine.template(key), args), key.name());
        }
    }

    @Test
    void showsErrorsAsASingleLine() {
        List<TraceLine> lines = TraceLine.error("Error: x");
        assertEquals(1, lines.size());
        assertEquals(ERROR, lines.get(0).kind());
        assertEquals("Error: x", TraceLine.text(lines));
    }
}

package com.example.conversor.ui;

import com.example.conversor.core.Converter;
import com.example.conversor.core.CoreError;
import com.example.conversor.core.ErrorKey;
import com.example.conversor.core.Trace;
import com.example.conversor.i18n.Language;
import com.example.conversor.i18n.Messages;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class UserErrorTest {

    @AfterEach
    void restoreLanguage() {
        Messages.setLanguage(Language.ES);
    }

    @Test
    void coreErrorsFollowTheLanguage() {
        Exception ex = assertThrows(ArithmeticException.class,
                () -> Converter.operate("1", 10, "0", 10, '/', 10, new Trace()));
        Supplier<String> message = UserError.messageOf(ex);
        Messages.setLanguage(Language.ES);
        assertEquals("División por cero", message.get());
        Messages.setLanguage(Language.ZH);
        assertEquals("除数为零", message.get());

        Exception digit = assertThrows(IllegalArgumentException.class, () -> Converter.convert("102", 2, 10, new Trace()));
        Messages.setLanguage(Language.PT);
        assertEquals("O dígito '2' não é válido na base 2", UserError.messageOf(digit).get());
    }

    @Test
    void inputErrorsFollowTheLanguage() {
        Supplier<String> message = UserError.messageOf(new UserError("error.invalidAForBase", 2));
        Messages.setLanguage(Language.EN);
        assertEquals(Messages.get("error.invalidAForBase") + "2", message.get());
        Messages.setLanguage(Language.ES);
        assertEquals("A no es válido para la base 2", message.get());
    }

    @Test
    void everyLanguageHasEveryCoreErrorWithAllItsValues() {
        for (Language l : Language.values()) {
            Messages.setLanguage(l);
            for (ErrorKey key : ErrorKey.values()) {
                int count = key.english().split("%s", -1).length - 1;
                Object[] args = new Object[count];
                for (int i = 0; i < count; i++) args[i] = "<" + i + ">";
                CoreError error = new CoreError.InvalidInput(key, args);
                String name = "error.core." + key.name();
                assertNotEquals(name, Messages.get(name), l + " has no text for " + key);
                String text = UserError.messageOf((Exception) error).get();
                for (int i = 0; i < count; i++) assertTrue(text.contains("<" + i + ">"), l + " " + key + " lacks value " + i);
            }
        }
    }

    @Test
    void otherErrorsKeepTheirMessage() {
        assertEquals("boom", UserError.messageOf(new IllegalStateException("boom")).get());
    }
}

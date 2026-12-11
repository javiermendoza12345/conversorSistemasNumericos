package com.example.conversor.ui;

import com.example.conversor.i18n.Messages;

import java.util.function.Supplier;

/** Problem with the user's input, whose message is looked up again when the language changes. */
class UserError extends IllegalArgumentException {
    private final String key;
    private final String suffix;

    UserError(String key) { this(key, ""); }

    UserError(String key, Object suffix) {
        super(Messages.get(key) + suffix);
        this.key = key;
        this.suffix = String.valueOf(suffix);
    }

    /** Message of a failed calculation in the current language, as far as it is known. */
    static Supplier<String> messageOf(Exception ex) {
        if (ex instanceof UserError) {
            UserError e = (UserError) ex;
            return () -> Messages.get(e.key) + e.suffix;
        }
        if (ex instanceof ArithmeticException && "Division by zero".equals(ex.getMessage())) {
            return () -> Messages.get("error.divisionByZero");
        }
        String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        return () -> msg;
    }
}

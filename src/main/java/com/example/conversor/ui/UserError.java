package com.example.conversor.ui;

import com.example.conversor.core.CoreError;
import com.example.conversor.i18n.Messages;

import java.util.function.Supplier;

/** Problem with the user's input, whose message is looked up again when the language changes. */
class UserError extends IllegalArgumentException {
    private final String key;
    private final String suffix;

    /**
     * An error whose whole message is one text.
     *
     * @param key a key of messages.properties
     */
    UserError(String key) { this(key, ""); }

    /**
     * An error whose message is a text followed by a value, such as the base in "... base 2".
     *
     * @param key    a key of messages.properties
     * @param suffix the value, appended as is
     */
    UserError(String key, Object suffix) {
        super(Messages.get(key) + suffix);
        this.key = key;
        this.suffix = String.valueOf(suffix);
    }

    /**
     * Message of a failed calculation in the current language, as far as it is known: user and core
     * errors are translated, and any other exception keeps its own message.
     *
     * @param ex the exception that stopped the calculation
     * @return the message, looked up again each time it is called
     */
    static Supplier<String> messageOf(Exception ex) {
        if (ex instanceof UserError) {
            UserError e = (UserError) ex;
            return () -> Messages.get(e.key) + e.suffix;
        }
        if (ex instanceof CoreError) {
            CoreError e = (CoreError) ex;
            return () -> e.format(template(e));
        }
        String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        return () -> msg;
    }

    /**
     * Template for a core error in the current language, falling back to English.
     *
     * @param e the error
     * @return its error.core.* text, or {@link com.example.conversor.core.ErrorKey#english()}
     */
    static String template(CoreError e) {
        String name = "error.core." + e.key().name();
        String t = Messages.get(name);
        return t.equals(name) ? e.key().english() : t;
    }
}

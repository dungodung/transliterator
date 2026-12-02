package io.github.dungodung.transliterator.cli;

import java.text.MessageFormat;
import java.util.ResourceBundle;

/** User-facing messages from {@code messages.properties}. */
final class CliMessages {

    static final String BUNDLE = "io.github.dungodung.transliterator.cli.messages";

    private CliMessages() {
    }

    static String format(String key, Object... args) {
        return MessageFormat.format(ResourceBundle.getBundle(BUNDLE).getString(key), args);
    }
}

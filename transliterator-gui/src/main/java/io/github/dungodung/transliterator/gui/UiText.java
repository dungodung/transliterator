package io.github.dungodung.transliterator.gui;

import java.awt.event.KeyEvent;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

/** The user interface texts in one script, from {@code ui_latin/ui_cyrillic.properties}. */
final class UiText {

    private static final String MNEMONIC_SUFFIX = ".mnemonic";

    private final ResourceBundle bundle;

    UiText(InterfaceScript script) {
        this.bundle = ResourceBundle.getBundle(script.bundle(), Locale.ROOT);
    }

    /** The text for {@code key}, used verbatim (no {@link MessageFormat} processing). */
    String get(String key) {
        return bundle.getString(key);
    }

    /** The text for {@code key}, if the bundle defines it. */
    Optional<String> optional(String key) {
        return bundle.containsKey(key) ? Optional.of(bundle.getString(key)) : Optional.empty();
    }

    /** The text for {@code key} with {@link MessageFormat} arguments filled in. */
    String format(String key, Object... args) {
        return MessageFormat.format(bundle.getString(key), args);
    }

    /** The mnemonic key code defined as {@code key.mnemonic}, or 0 if there is none. */
    int mnemonic(String key) {
        return optional(key + MNEMONIC_SUFFIX)
                .filter(value -> !value.isEmpty())
                .map(value -> KeyEvent.getExtendedKeyCodeForChar(value.charAt(0)))
                .orElse(0);
    }
}

package io.github.dungodung.transliterator.gui;

import javax.swing.KeyStroke;
import java.awt.Color;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/** Non-localised settings ({@code gui.properties}) and application information ({@code application.properties}). */
final class GuiConfig {

    private final Properties gui;
    private final Properties application;

    private GuiConfig(Properties gui, Properties application) {
        this.gui = gui;
        this.application = application;
    }

    static GuiConfig load() {
        return new GuiConfig(load("gui.properties"), load("application.properties"));
    }

    int windowWidth() {
        return integer("window.width");
    }

    int windowHeight() {
        return integer("window.height");
    }

    URL icon() {
        return GuiConfig.class.getResource(gui.getProperty("window.icon"));
    }

    int gap() {
        return integer("layout.gap");
    }

    Color caretColor() {
        return Color.decode(required(gui, "input.caret-color"));
    }

    Color versionColor() {
        return Color.decode(required(gui, "version.color"));
    }

    int paragraphWidth() {
        return integer("dialog.text-width");
    }

    List<String> fileExtensions() {
        return Arrays.stream(required(gui, "file.extensions").split(","))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** The shortcut for the action {@code id}, combined with the platform's menu modifier. */
    Optional<KeyStroke> accelerator(String id) {
        String key = gui.getProperty("accelerator." + id, "").strip();
        if (key.isEmpty()) {
            return Optional.empty();
        }
        int keyCode = KeyEvent.getExtendedKeyCodeForChar(key.charAt(0));
        return Optional.of(KeyStroke.getKeyStroke(keyCode, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
    }

    String version() {
        return required(application, "version");
    }

    String contactEmail() {
        return required(application, "contact.email");
    }

    String contactWebsite() {
        return required(application, "contact.website");
    }

    private int integer(String key) {
        return Integer.parseInt(required(gui, key).strip());
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Missing setting '" + key + "'");
        }
        return value;
    }

    private static Properties load(String name) {
        try (InputStream in = GuiConfig.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + name);
            }
            var properties = new Properties();
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + name, e);
        }
    }
}

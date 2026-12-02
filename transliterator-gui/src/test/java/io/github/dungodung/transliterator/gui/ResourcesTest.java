package io.github.dungodung.transliterator.gui;

import io.github.dungodung.transliterator.RomanNumeralMode;
import io.github.dungodung.transliterator.SiUnitMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourcesTest {

    /** String literals in the sources that look like bundle keys. */
    private static final Pattern KEY_LITERAL = Pattern.compile(
            "\"((?:app|main|menu|action|file|error|options|dialog|version|contact|about|help)\\.[a-z.-]+[a-z])\"");

    private static Set<String> keys(InterfaceScript script) {
        return new TreeSet<>(ResourceBundle.getBundle(script.bundle(), Locale.ROOT).keySet());
    }

    @Test
    void bothScriptsDefineTheSameKeys() {
        assertEquals(keys(InterfaceScript.LATIN), keys(InterfaceScript.CYRILLIC));
    }

    @Test
    void everyKeyUsedInTheCodeIsDefined() throws IOException {
        Set<String> defined = keys(InterfaceScript.LATIN);
        Set<String> used = new TreeSet<>();
        try (Stream<Path> sources = Files.walk(Path.of("src/main/java"))) {
            // GuiConfig reads gui.properties/application.properties, not the UI bundles.
            for (Path source : sources.filter(p -> p.toString().endsWith(".java") && !p.endsWith("GuiConfig.java")).toList()) {
                KEY_LITERAL.matcher(Files.readString(source)).results().forEach(m -> used.add(m.group(1)));
            }
        }
        assertFalse(used.isEmpty());
        used.removeAll(defined);
        assertTrue(used.isEmpty(), "Keys missing from the bundles: " + used);
    }

    @ParameterizedTest
    @EnumSource(RomanNumeralMode.class)
    void everyRomanNumeralModeHasALabel(RomanNumeralMode mode) {
        assertTrue(keys(InterfaceScript.LATIN).contains("options.roman." + mode.name().toLowerCase(Locale.ROOT)));
    }

    @ParameterizedTest
    @EnumSource(SiUnitMode.class)
    void everySiUnitModeHasALabel(SiUnitMode mode) {
        String key = "options.si." + mode.name().toLowerCase(Locale.ROOT).replace('_', '-');
        assertTrue(keys(InterfaceScript.LATIN).contains(key), key);
    }

    @Test
    void configurationLoads() {
        var config = GuiConfig.load();
        assertTrue(config.windowWidth() > 0);
        assertNotNull(config.icon());
        assertNotNull(config.caretColor());
        assertFalse(config.fileExtensions().isEmpty());
        assertFalse(config.version().contains("${"), "version.properties was not filtered");
        assertEquals("https://github.com/dungodung/transliterator", config.contactWebsite());
    }

    @Test
    void mnemonicsResolveToKeyCodes() {
        var text = new UiText(InterfaceScript.CYRILLIC);
        assertTrue(text.mnemonic("menu.program") != 0);
        assertEquals(0, text.mnemonic("app.title"));
    }
}

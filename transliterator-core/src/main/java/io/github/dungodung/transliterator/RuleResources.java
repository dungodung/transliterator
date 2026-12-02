package io.github.dungodung.transliterator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Loads the rule files under {@code rules/} (next to this class on the classpath). */
final class RuleResources {

    private static final String BASE = "rules/";

    private final Properties classification;

    private RuleResources(Properties classification) {
        this.classification = classification;
    }

    static RuleResources load() {
        return new RuleResources(properties("classification.properties"));
    }

    /** A required value from {@code classification.properties}. */
    String value(String key) {
        String value = classification.getProperty(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Missing rule '" + key + "' in " + BASE + "classification.properties");
        }
        return value;
    }

    /** A required comma-separated list from {@code classification.properties}. */
    List<String> list(String key) {
        return Arrays.stream(value(key).split(","))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** A required single character from {@code classification.properties}. */
    char character(String key) {
        String value = value(key);
        if (value.length() != 1) {
            throw new IllegalStateException("Rule '" + key + "' must be a single character but is '" + value + "'");
        }
        return value.charAt(0);
    }

    /**
     * A regex character class containing the characters of the given rules, plus
     * {@code extra} (raw regex, e.g. {@code "\\s"}).
     */
    String charClass(String extra, String... keys) {
        var chars = new StringBuilder();
        for (String key : keys) {
            chars.append(value(key));
        }
        return charClassOf(chars.toString(), extra);
    }

    /** Builds a regex character class from literal characters plus raw regex {@code extra}. */
    static String charClassOf(String literalChars, String extra) {
        var sb = new StringBuilder("[");
        literalChars.codePoints().distinct().forEach(cp -> {
            if ("\\[]^-&".indexOf(cp) >= 0) {
                sb.append('\\');
            }
            sb.appendCodePoint(cp);
        });
        return sb.append(extra).append(']').toString();
    }

    /** A regex alternation group matching any of the given literal words. */
    static String alternation(List<String> words) {
        return words.stream().map(Pattern::quote).collect(Collectors.joining("|", "(?:", ")"));
    }

    /** Loads a mapping table such as {@code latin-to-cyrillic.properties}. */
    static Map<String, String> table(String name) {
        Properties properties = properties(name);
        return properties.stringPropertyNames().stream()
                .collect(Collectors.toUnmodifiableMap(k -> k, properties::getProperty));
    }

    /** Non-blank, non-comment lines of a text file. */
    static List<String> lines(String name) {
        try (var reader = new BufferedReader(reader(name))) {
            return reader.lines()
                    .map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read rule file " + BASE + name, e);
        }
    }

    private static Properties properties(String name) {
        try (Reader reader = reader(name)) {
            var properties = new Properties();
            properties.load(reader);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read rule file " + BASE + name, e);
        }
    }

    private static Reader reader(String name) {
        InputStream in = RuleResources.class.getResourceAsStream(BASE + name);
        if (in == null) {
            throw new IllegalStateException("Missing rule file " + BASE + name);
        }
        return new InputStreamReader(in, StandardCharsets.UTF_8);
    }
}

package io.github.dungodung.transliterator;

import java.util.Optional;

/**
 * Doubled brackets that mark a part of the text that must not be transliterated,
 * for example {@code {{Ne diraj ovo}}}. The markers themselves are removed from
 * the result.
 */
public enum ProtectionMarkers {
    /** {@code {{ ... }}} */
    BRACES('{', '}'),
    /** {@code [[ ... ]]} */
    BRACKETS('[', ']'),
    /** {@code (( ... ))} */
    PARENTHESES('(', ')'),
    /** {@code << ... >>} */
    ANGLE_BRACKETS('<', '>'),
    /** Protected sections are not recognised; the whole text is transliterated. */
    NONE;

    private final String opening;
    private final String closing;

    ProtectionMarkers(char open, char close) {
        this.opening = String.valueOf(open).repeat(2);
        this.closing = String.valueOf(close).repeat(2);
    }

    ProtectionMarkers() {
        this.opening = null;
        this.closing = null;
    }

    /** The doubled opening marker, e.g. {@code "{{"}, or empty for {@link #NONE}. */
    public Optional<String> opening() {
        return Optional.ofNullable(opening);
    }

    /** The doubled closing marker, e.g. {@code "}}"}, or empty for {@link #NONE}. */
    public Optional<String> closing() {
        return Optional.ofNullable(closing);
    }
}

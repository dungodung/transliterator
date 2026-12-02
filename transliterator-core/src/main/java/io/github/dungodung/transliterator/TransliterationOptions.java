package io.github.dungodung.transliterator;

import java.util.Objects;

/**
 * Settings for a transliteration. Immutable; use the {@code with...} methods to
 * derive a modified copy.
 *
 * @param djAsDje             Latin to Cyrillic: write the digraph "dj" as ђ instead of дј
 *                            (useful for texts typed without diacritics).
 * @param asciiLatin          Cyrillic to Latin: produce plain ASCII (č, ć → c; đ → dj; ...).
 * @param convertForeignWords also transliterate words that contain letters foreign to
 *                            Serbian (x, q, w, y, ä, Russian й, ...), which are otherwise left as is
 * @param romanNumerals       Latin to Cyrillic: how Roman numerals are recognised
 * @param siUnits             Latin to Cyrillic: how SI unit symbols are recognised
 * @param protectionMarkers   which doubled brackets mark text that must not be transliterated
 */
public record TransliterationOptions(
        boolean djAsDje,
        boolean asciiLatin,
        boolean convertForeignWords,
        RomanNumeralMode romanNumerals,
        SiUnitMode siUnits,
        ProtectionMarkers protectionMarkers) {

    /** The defaults, matching the original program. */
    public static final TransliterationOptions DEFAULTS = new TransliterationOptions(
            false, false, false, RomanNumeralMode.ON, SiUnitMode.ON, ProtectionMarkers.BRACES);

    public TransliterationOptions {
        Objects.requireNonNull(romanNumerals, "romanNumerals");
        Objects.requireNonNull(siUnits, "siUnits");
        Objects.requireNonNull(protectionMarkers, "protectionMarkers");
    }

    public TransliterationOptions withDjAsDje(boolean value) {
        return new TransliterationOptions(value, asciiLatin, convertForeignWords, romanNumerals, siUnits, protectionMarkers);
    }

    public TransliterationOptions withAsciiLatin(boolean value) {
        return new TransliterationOptions(djAsDje, value, convertForeignWords, romanNumerals, siUnits, protectionMarkers);
    }

    public TransliterationOptions withConvertForeignWords(boolean value) {
        return new TransliterationOptions(djAsDje, asciiLatin, value, romanNumerals, siUnits, protectionMarkers);
    }

    public TransliterationOptions withRomanNumerals(RomanNumeralMode value) {
        return new TransliterationOptions(djAsDje, asciiLatin, convertForeignWords, value, siUnits, protectionMarkers);
    }

    public TransliterationOptions withSiUnits(SiUnitMode value) {
        return new TransliterationOptions(djAsDje, asciiLatin, convertForeignWords, romanNumerals, value, protectionMarkers);
    }

    public TransliterationOptions withProtectionMarkers(ProtectionMarkers value) {
        return new TransliterationOptions(djAsDje, asciiLatin, convertForeignWords, romanNumerals, siUnits, value);
    }
}

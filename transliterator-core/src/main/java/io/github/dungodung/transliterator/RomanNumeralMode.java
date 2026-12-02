package io.github.dungodung.transliterator;

/** How Roman numerals are recognised when transliterating Latin to Cyrillic. */
public enum RomanNumeralMode {
    /**
     * Words made only of Roman numeral digits (XII, IV, ...) and dates such as
     * {@code 12.XII.2006} are kept in Latin. A lone "I" at the start of a sentence is
     * treated as the conjunction "и".
     */
    ON,
    /**
     * Everything is transliterated first; afterwards, runs of Cyrillic letters that
     * look like Roman numerals are turned back into Latin when their surroundings
     * suggest a numeral. Slower, but it also handles numerals inside punctuation.
     */
    PROFESSIONAL,
    /** No special treatment: XII becomes ХИИ. */
    OFF
}

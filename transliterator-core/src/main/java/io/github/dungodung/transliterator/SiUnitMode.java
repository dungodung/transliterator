package io.github.dungodung.transliterator;

/** How SI unit symbols (kg, km, Pa, °C, ...) are treated when transliterating Latin to Cyrillic. */
public enum SiUnitMode {
    /** Unit symbols are kept in Latin wherever they appear. */
    ON,
    /** Unit symbols are kept in Latin only directly after a number ("5 kg", "5kg"). */
    AFTER_NUMBERS,
    /** No special treatment: kg becomes кг. */
    OFF
}

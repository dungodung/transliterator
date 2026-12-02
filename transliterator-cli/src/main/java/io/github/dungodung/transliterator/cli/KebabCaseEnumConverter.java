package io.github.dungodung.transliterator.cli;

import io.github.dungodung.transliterator.ProtectionMarkers;
import io.github.dungodung.transliterator.RomanNumeralMode;
import io.github.dungodung.transliterator.SiUnitMode;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.TypeConversionException;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;

/**
 * Lets enum options be written in kebab case on the command line
 * ({@code AFTER_NUMBERS} ↔ {@code after-numbers}) and lists the accepted values.
 */
abstract class KebabCaseEnumConverter<E extends Enum<E>> implements ITypeConverter<E>, Iterable<String> {

    private final Class<E> type;

    KebabCaseEnumConverter(Class<E> type) {
        this.type = type;
    }

    static String toKebabCase(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    @Override
    public E convert(String value) {
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> toKebabCase(constant).equalsIgnoreCase(value.strip()))
                .findFirst()
                .orElseThrow(() -> new TypeConversionException(
                        CliMessages.format("error.invalid-value", value, String.join(", ", this))));
    }

    @Override
    public Iterator<String> iterator() {
        return Arrays.stream(type.getEnumConstants()).map(KebabCaseEnumConverter::toKebabCase).iterator();
    }

    static final class RomanNumeralModeConverter extends KebabCaseEnumConverter<RomanNumeralMode> {
        RomanNumeralModeConverter() {
            super(RomanNumeralMode.class);
        }
    }

    static final class SiUnitModeConverter extends KebabCaseEnumConverter<SiUnitMode> {
        SiUnitModeConverter() {
            super(SiUnitMode.class);
        }
    }

    static final class ProtectionMarkersConverter extends KebabCaseEnumConverter<ProtectionMarkers> {
        ProtectionMarkersConverter() {
            super(ProtectionMarkers.class);
        }
    }
}

package io.github.dungodung.transliterator;

import java.util.List;
import java.util.regex.Pattern;

/** Regular expressions that classify single words (whitespace-delimited tokens). */
final class WordRules {

    /** The character that ends a sentence (a following "I" is the conjunction). */
    final String sentenceEnd;
    /** A number such as 5, 2.5 or 2,5. */
    final Pattern number;
    /** "I" or "I," — the Roman numeral that doubles as the conjunction "i". */
    final Pattern conjunctionI;
    /** A date with a Roman month, e.g. 12.XII.2006. */
    final Pattern romanDate;
    /** Splits a Roman date into its parts, keeping the separators. */
    final Pattern romanDateSeparator;
    /** Only Roman digits, e.g. XII. */
    final Pattern romanNumeral;
    /** A Roman numeral surrounded by punctuation, e.g. (XII). */
    final Pattern standaloneRomanNumeral;
    /** A URL such as http://example.org. */
    final Pattern url;
    /** A word containing letters that are foreign to Serbian Latin. */
    final Pattern foreignLatinWord;
    /** A word containing letters that are foreign to Serbian Cyrillic. */
    final Pattern foreignCyrillicWord;
    /** A unit symbol on its own, e.g. kg. */
    final Pattern unit;
    /** A number immediately followed by a unit symbol, e.g. 5kg. */
    final Pattern numberWithUnit;

    WordRules(RuleResources rules) {
        // Every character a "word" may consist of, for the checks that look at whole words.
        String anyChar = rules.charClass("\\s",
                "letters.serbian-cyrillic", "letters.serbian-latin", "letters.foreign-latin",
                "letters.foreign-cyrillic", "letters.digits", "punctuation.word") + "*";
        String digit = rules.charClass("", "letters.digits");
        String decimalSeparator = rules.charClass("", "si.decimal-separators");
        String romanDigits = rules.charClass("", "roman.digits") + "+";
        String dateSeparator = rules.charClass("", "roman.date-separators");
        String romanPunctuation = rules.charClass("\\s", "punctuation.roman-numeral") + "*";
        String numberRegex = digit + "+" + decimalSeparator + "?" + digit + "*";

        sentenceEnd = String.valueOf(rules.character("roman.sentence-end"));
        number = Pattern.compile(numberRegex);
        conjunctionI = Pattern.compile(Pattern.quote(rules.value("roman.conjunction")) + ",?");
        romanNumeral = Pattern.compile(romanDigits);
        romanDate = Pattern.compile(anyChar + digit + "{1,4}" + dateSeparator + romanDigits + dateSeparator + anyChar);
        romanDateSeparator = Pattern.compile("(?<=" + dateSeparator + ")|(?=" + dateSeparator + ")");
        standaloneRomanNumeral = Pattern.compile(romanPunctuation + romanDigits + romanPunctuation);

        url = Pattern.compile(rules.charClass("", "url.opening") + "?"
                + "(?i:" + RuleResources.alternation(rules.list("url.schemes")) + ")://"
                + anyChar + rules.charClass("", "url.closing") + "?");
        foreignLatinWord = Pattern.compile(anyChar + rules.charClass("", "letters.foreign-latin") + anyChar);
        foreignCyrillicWord = Pattern.compile(anyChar + rules.charClass("", "letters.foreign-cyrillic") + anyChar);

        String prefixedUnits = rules.charClass("", "si.prefixes") + "?"
                + RuleResources.alternation(rules.list("si.prefixable-units"));
        String unprefixedUnits = RuleResources.alternation(rules.list("si.unprefixed-units"));
        String standaloneUnits = RuleResources.alternation(rules.list("si.standalone-units"));
        unit = Pattern.compile(alternatives(prefixedUnits, unprefixedUnits, standaloneUnits));
        numberWithUnit = Pattern.compile(numberRegex + alternatives(prefixedUnits, unprefixedUnits));
    }

    private static String alternatives(String... regexes) {
        return "(?:" + String.join("|", List.of(regexes)) + ")";
    }

    static boolean matches(Pattern pattern, String word) {
        return pattern.matcher(word).matches();
    }
}

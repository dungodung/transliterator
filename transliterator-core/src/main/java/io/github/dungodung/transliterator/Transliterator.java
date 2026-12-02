package io.github.dungodung.transliterator;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.github.dungodung.transliterator.WordRules.matches;

/**
 * Transliterates Serbian text between the Latin and Cyrillic scripts.
 *
 * <p>Text is processed word by word (a word being any run of non-whitespace);
 * whitespace is preserved exactly. Besides converting letters, the transliterator
 * recognises words that should stay as they are: URLs, words with foreign letters,
 * Roman numerals and SI unit symbols, as well as text between protection markers
 * such as {@code {{...}}}. See {@link TransliterationOptions}.
 *
 * <p>Instances are immutable and thread-safe; create one and reuse it, since loading
 * the rules is comparatively expensive.
 *
 * <pre>{@code
 * Transliterator transliterator = Transliterator.create();
 * transliterator.transliterate("Ljubičasta džungla", Direction.TO_CYRILLIC); // "Љубичаста џунгла"
 * }</pre>
 */
public final class Transliterator {

    private static final Pattern WORD = Pattern.compile("\\S+");

    private final WordRules words;
    private final LatinToCyrillic latinToCyrillic;
    private final CyrillicToLatin cyrillicToLatin;
    private final DigraphExceptions exceptions;
    private final RomanNumeralRestorer romanNumeralRestorer;

    private Transliterator(RuleResources rules) {
        this.words = new WordRules(rules);
        this.latinToCyrillic = new LatinToCyrillic(rules);
        this.cyrillicToLatin = new CyrillicToLatin(rules);
        this.exceptions = new DigraphExceptions(rules);
        this.romanNumeralRestorer = new RomanNumeralRestorer(rules);
    }

    /** Creates a transliterator using the bundled rules. */
    public static Transliterator create() {
        return new Transliterator(RuleResources.load());
    }

    /** Transliterates {@code text} with {@link TransliterationOptions#DEFAULTS default options}. */
    public String transliterate(String text, Direction direction) {
        return transliterate(text, direction, TransliterationOptions.DEFAULTS);
    }

    /** Transliterates {@code text} in the given direction. */
    public String transliterate(String text, Direction direction, TransliterationOptions options) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(options, "options");

        var pass = new Pass(direction, options);
        String result = pass.run(text);
        if (direction == Direction.TO_CYRILLIC && options.romanNumerals() == RomanNumeralMode.PROFESSIONAL) {
            result = romanNumeralRestorer.restore(result);
        }
        return result;
    }

    /** The state of one {@link #transliterate} call; words are influenced by the words before them. */
    private final class Pass {
        private final Direction direction;
        private final TransliterationOptions options;

        private boolean atStart = true;
        private boolean previousEndsSentence;
        private boolean previousIsNumber;

        Pass(Direction direction, TransliterationOptions options) {
            this.direction = direction;
            this.options = options;
        }

        /**
         * Converts the parts of {@code text} outside protected sections. The markers
         * are dropped; an unclosed section extends to the end of the text.
         */
        String run(String text) {
            ProtectionMarkers markers = options.protectionMarkers();
            if (markers.opening().isEmpty() || markers.closing().isEmpty()) {
                return convertWords(text);
            }
            String opening = markers.opening().get();
            String closing = markers.closing().get();
            var out = new StringBuilder(text.length());
            int position = 0;
            while (true) {
                int start = text.indexOf(opening, position);
                if (start < 0) {
                    return out.append(convertWords(text.substring(position))).toString();
                }
                out.append(convertWords(text.substring(position, start)));
                int contentStart = start + opening.length();
                int end = text.indexOf(closing, contentStart);
                if (end < 0) {
                    return out.append(keepProtected(text.substring(contentStart))).toString();
                }
                out.append(keepProtected(text.substring(contentStart, end)));
                position = end + closing.length();
            }
        }

        /** A protected section counts as a word: it separates the words around it. */
        private String keepProtected(String section) {
            atStart = false;
            previousIsNumber = false;
            return section;
        }

        private String convertWords(String text) {
            Matcher word = WORD.matcher(text);
            var out = new StringBuilder(text.length() + 16);
            int last = 0;
            while (word.find()) {
                out.append(text, last, word.start());
                out.append(direction == Direction.TO_CYRILLIC ? toCyrillic(word.group()) : toLatin(word.group()));
                atStart = false;
                last = word.end();
            }
            return out.append(text, last, text.length()).toString();
        }

        private String toLatin(String word) {
            if (!options.convertForeignWords() && matches(words.foreignCyrillicWord, word)) {
                return word;
            }
            return cyrillicToLatin.convert(word, options.asciiLatin());
        }

        private String toCyrillic(String word) {
            String result = classifyAndConvert(word);
            boolean romanNumerals = options.romanNumerals() == RomanNumeralMode.ON;
            if (romanNumerals && (word.length() > 1 || word.equals(words.sentenceEnd))) {
                previousEndsSentence = word.endsWith(words.sentenceEnd);
            }
            previousIsNumber = options.siUnits() == SiUnitMode.AFTER_NUMBERS && matches(words.number, word);
            return result;
        }

        private String classifyAndConvert(String word) {
            boolean romanNumerals = options.romanNumerals() == RomanNumeralMode.ON;
            if (romanNumerals && matches(words.conjunctionI, word) && (atStart || previousEndsSentence)) {
                return latinToCyrillic.convert(word, options.djAsDje(), null);
            }
            if (romanNumerals && matches(words.romanDate, word)) {
                return convertRomanDate(word);
            }
            if (matches(words.url, word)
                    || (!options.convertForeignWords() && matches(words.foreignLatinWord, word))
                    || (romanNumerals && matches(words.standaloneRomanNumeral, word))) {
                return word;
            }
            if (options.siUnits() != SiUnitMode.OFF && matches(words.numberWithUnit, word)) {
                return word;
            }
            if ((options.siUnits() == SiUnitMode.ON || previousIsNumber) && matches(words.unit, word)) {
                return word;
            }
            String split = exceptions.digraphToSplit(word).orElse(null);
            return latinToCyrillic.convert(word, options.djAsDje(), split);
        }

        /** Converts a date like 12.XII.2006 part by part, keeping the Roman month. */
        private String convertRomanDate(String word) {
            var out = new StringBuilder(word.length());
            for (String part : words.romanDateSeparator.split(word)) {
                out.append(matches(words.romanNumeral, part) ? part : latinToCyrillic.convert(part, options.djAsDje(), null));
            }
            return out.toString();
        }
    }
}

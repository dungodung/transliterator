package io.github.dungodung.transliterator;

import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The "professional" Roman numeral mode: after a text has been transliterated to
 * Cyrillic, finds runs of letters that look like Roman numerals (ХИИ, (ИВ), ...)
 * and turns them back into Latin (XII, (IV), ...) when their surroundings suggest
 * a numeral rather than a word.
 *
 * <p>The text is scanned left to right. At each position the rules below are tried
 * in order; the first one that matches either converts a window of characters or
 * skips over it, and scanning continues after that window. Longer windows win over
 * shorter ones. The conversion is character-for-character, so the length of the
 * text never changes.
 */
final class RomanNumeralRestorer {

    /** The longest window (numeral plus surrounding characters) that is examined. */
    private static final int MAX_WINDOW = 12;

    private final Map<Character, Character> lookalikes;
    private final char conjunction;
    private final char sentenceEnd;

    // Patterns indexed by window length.
    private final Pattern[] runAtEnd = new Pattern[MAX_WINDOW + 1];      // " ХИИ" at the end of the text
    private final Pattern[] wholeRun = new Pattern[MAX_WINDOW + 1];      // "ХИИ" as the entire text
    private final Pattern[] enclosedRun = new Pattern[MAX_WINDOW + 1];   // "(ХИИ)"
    private final Pattern[] runThenPunct = new Pattern[MAX_WINDOW + 1];  // " ХИИ."
    private final Pattern[] leadingRunThenPunct = new Pattern[MAX_WINDOW + 1]; // "ХИИ." at the start

    private final Pattern spacedConjunction;     // " И "
    private final Pattern sentenceStartConjunction; // ". И" at the very start
    private final Pattern sentenceConjunction;   // ". И " / ". И,"
    private final Pattern leadingNonConjunction; // "Х." at the start
    private final Pattern leadingConjunctionWord; // "И " / "И," at the start
    private final Pattern leadingConjunctionNumeral; // "И." / "И)" at the start

    RomanNumeralRestorer(RuleResources rules) {
        this.lookalikes = RuleResources.table("roman-numeral-lookalikes.properties").entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(e -> single(e.getKey()), e -> single(e.getValue())));
        this.conjunction = rules.character("roman-restorer.conjunction");
        this.sentenceEnd = rules.character("roman.sentence-end");

        String lookalikeChars = lookalikes.keySet().stream().map(String::valueOf).sorted().collect(Collectors.joining());
        String numeral = RuleResources.charClassOf(lookalikeChars, "");
        String nonConjunction = RuleResources.charClassOf(lookalikeChars.replace(String.valueOf(conjunction), ""), "");
        String leading = rules.charClass("\\s", "roman-restorer.leading");
        String opening = rules.charClass("", "roman-restorer.opening");
        String closing = rules.charClass("\\s", "roman-restorer.closing");
        String punct = rules.charClass("\\s", "punctuation.roman-numeral");
        String conj = Pattern.quote(String.valueOf(conjunction));
        String dot = Pattern.quote(String.valueOf(sentenceEnd));

        for (int k = 2; k <= MAX_WINDOW; k++) {
            runAtEnd[k] = Pattern.compile(leading + numeral + "{" + (k - 1) + "}");
            wholeRun[k] = Pattern.compile(numeral + "{" + k + "}");
            if (k >= 3) {
                enclosedRun[k] = Pattern.compile(opening + numeral + "{" + (k - 2) + "}" + closing);
                runThenPunct[k] = Pattern.compile(leading + numeral + "{" + (k - 2) + "}" + punct);
                leadingRunThenPunct[k] = Pattern.compile(numeral + "{" + (k - 1) + "}" + punct);
            }
        }
        spacedConjunction = Pattern.compile(" " + conj + " ");
        sentenceStartConjunction = Pattern.compile(dot + "\\s" + conj);
        sentenceConjunction = Pattern.compile(dot + "\\s" + conj + rules.charClass("\\s", "roman-restorer.after-conjunction-keep"));
        leadingNonConjunction = Pattern.compile(nonConjunction + punct);
        leadingConjunctionWord = Pattern.compile(conj + rules.charClass("\\s", "roman-restorer.after-conjunction-keep"));
        leadingConjunctionNumeral = Pattern.compile(conj + rules.charClass("", "roman-restorer.after-conjunction-convert"));
    }

    String restore(String text) {
        int length = text.length();
        if (length <= 1) {
            return text;
        }
        // Pad so that every window fits; padding is never part of the result.
        var scan = new Scan(text + " ".repeat(MAX_WINDOW), length);
        char[] result = text.toCharArray();
        int i = 0;
        while (i < length) {
            Step step = scan.mayStartNumeral(i) ? step(scan, i) : Step.NEXT;
            if (step.convert()) {
                for (int p = i; p < Math.min(i + step.length(), length); p++) {
                    result[p] = lookalikes.getOrDefault(result[p], result[p]);
                }
            }
            i += step.length();
        }
        return new String(result);
    }

    /** What to do with the window starting at the current position. */
    private record Step(int length, boolean convert) {
        static final Step NEXT = new Step(1, false);

        static Step convert(int length) {
            return new Step(length, true);
        }

        static Step keep(int length) {
            return new Step(length, false);
        }
    }

    /** The rules, in order of precedence. */
    private Step step(Scan s, int i) {
        // " И " between spaces.
        if (s.matches(spacedConjunction, i, 3)) {
            return Step.convert(3);
        }
        // A run ending the text, making up the whole text, or enclosed in brackets.
        for (int k = MAX_WINDOW; k >= 3; k--) {
            if ((s.endsText(i, k) && s.matches(runAtEnd[k], i, k))
                    || (s.isWholeText(k) && s.matches(wholeRun[k], i, k))
                    || s.matches(enclosedRun[k], i, k)) {
                return Step.convert(k);
            }
        }
        if ((s.endsText(i, 2) && s.matches(runAtEnd[2], i, 2))
                || (s.isWholeText(2) && s.matches(wholeRun[2], i, 2))) {
            return Step.convert(2);
        }
        // A run followed by punctuation, after a separator or at the start of the text.
        for (int k = MAX_WINDOW; k >= 3; k--) {
            if (s.matches(runThenPunct[k], i, k)
                    || (i == 0 && k < MAX_WINDOW && s.matches(leadingRunThenPunct[k], i, k))) {
                return Step.convert(k);
            }
        }
        // "И" starting a sentence is the conjunction.
        if (i == 0 && s.matches(sentenceStartConjunction, i, 3)) {
            return Step.keep(3);
        }
        if (s.matches(sentenceConjunction, i, 4)) {
            return Step.keep(4);
        }
        // A single letter at the very start of the text.
        if (i == 0) {
            if (s.matches(leadingNonConjunction, i, 2)) {
                return Step.convert(2);
            }
            if (s.matches(leadingConjunctionWord, i, 2)) {
                return Step.keep(2);
            }
            if (s.matches(leadingConjunctionNumeral, i, 2)) {
                return Step.convert(2);
            }
        }
        return Step.NEXT;
    }

    private static char single(String s) {
        if (s.length() != 1) {
            throw new IllegalStateException("Roman numeral look-alikes must be single characters: '" + s + "'");
        }
        return s.charAt(0);
    }

    /** The padded text being scanned. */
    private final class Scan {
        private final String padded;
        private final int length;

        Scan(String padded, int length) {
            this.padded = padded;
            this.length = length;
        }

        boolean matches(Pattern pattern, int start, int windowLength) {
            return pattern.matcher(padded).region(start, start + windowLength).matches();
        }

        boolean endsText(int start, int windowLength) {
            return start + windowLength == length;
        }

        boolean isWholeText(int windowLength) {
            return windowLength == length;
        }

        /** Cheap pre-check: every rule needs a look-alike at i or i+1, or a sentence end at i. */
        boolean mayStartNumeral(int i) {
            char first = padded.charAt(i);
            return first == sentenceEnd || lookalikes.containsKey(first) || lookalikes.containsKey(padded.charAt(i + 1));
        }
    }
}

package io.github.dungodung.transliterator;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Words in which a Latin digraph (nj, dž, dj) must stay two separate Cyrillic
 * letters, e.g. "injekcija" → "инјекција". Loaded from {@code rules/exceptions/*.txt}.
 */
final class DigraphExceptions {

    private static final String WHOLE_WORD_MARKER = "$";

    private record Group(String digraph, Pattern words) {
    }

    private final List<Group> groups;

    DigraphExceptions(RuleResources rules) {
        String continuation = rules.charClass("", "letters.serbian-latin", "punctuation.word-suffix") + "*";
        String trailingPunctuation = rules.charClass("", "punctuation.word-suffix") + "*";
        this.groups = rules.list("exceptions.order").stream()
                .map(digraph -> new Group(digraph, compile(
                        rules.value("exceptions." + digraph), continuation, trailingPunctuation)))
                .toList();
    }

    /** The digraph that must not be merged in {@code word}, if the word is an exception. */
    Optional<String> digraphToSplit(String word) {
        return groups.stream()
                .filter(group -> group.words().matcher(word).matches())
                .map(Group::digraph)
                .findFirst();
    }

    private static Pattern compile(String file, String continuation, String trailingPunctuation) {
        var alternatives = RuleResources.lines(file).stream()
                .map(entry -> entry.endsWith(WHOLE_WORD_MARKER)
                        ? "(?:" + entry.substring(0, entry.length() - WHOLE_WORD_MARKER.length()) + ")" + trailingPunctuation
                        : "(?:" + entry + ")" + continuation)
                .toList();
        return Pattern.compile(String.join("|", alternatives));
    }
}

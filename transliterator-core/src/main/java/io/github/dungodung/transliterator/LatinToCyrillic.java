package io.github.dungodung.transliterator;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Letter-by-letter Latin to Cyrillic conversion, with digraph handling. */
final class LatinToCyrillic {

    private final Map<String, String> table;
    private final Set<String> optionalDigraphs;

    LatinToCyrillic(RuleResources rules) {
        this.table = RuleResources.table("latin-to-cyrillic.properties");
        this.optionalDigraphs = Set.copyOf(rules.list("latin.optional-digraphs"));
    }

    /**
     * Converts a single word.
     *
     * @param word          the Latin text
     * @param djAsDje       whether the optional digraphs (dj) are merged into one letter
     * @param splitDigraph  a digraph (lower case, e.g. {@code "nj"}) that must not be merged
     *                      in this word, in any capitalisation; {@code null} for none
     */
    String convert(String word, boolean djAsDje, String splitDigraph) {
        var out = new StringBuilder(word.length());
        int i = 0;
        while (i < word.length()) {
            if (i + 1 < word.length()) {
                String pair = word.substring(i, i + 2);
                String mapped = table.get(pair);
                if (mapped != null && mergesDigraph(pair, djAsDje, splitDigraph)) {
                    out.append(mapped);
                    i += 2;
                    continue;
                }
            }
            String letter = word.substring(i, i + 1);
            out.append(table.getOrDefault(letter, letter));
            i++;
        }
        return out.toString();
    }

    private boolean mergesDigraph(String pair, boolean djAsDje, String splitDigraph) {
        if (!djAsDje && optionalDigraphs.contains(pair)) {
            return false;
        }
        return splitDigraph == null || !pair.toLowerCase(Locale.ROOT).equals(splitDigraph);
    }
}

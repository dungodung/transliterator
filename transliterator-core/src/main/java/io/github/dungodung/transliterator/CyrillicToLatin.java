package io.github.dungodung.transliterator;

import java.util.Map;

/** Letter-by-letter Cyrillic to Latin conversion. */
final class CyrillicToLatin {

    private final Map<String, String> standard;
    private final Map<String, String> ascii;
    private final Map<String, String> uppercase;
    private final Map<String, String> asciiUppercase;
    private final Map<String, String> foldToAscii;
    private final String uppercaseContext;

    CyrillicToLatin(RuleResources rules) {
        this.standard = RuleResources.table("cyrillic-to-latin.properties");
        this.ascii = RuleResources.table("cyrillic-to-latin-ascii.properties");
        this.uppercase = RuleResources.table("cyrillic-to-latin-uppercase.properties");
        this.asciiUppercase = RuleResources.table("cyrillic-to-latin-ascii-uppercase.properties");
        this.foldToAscii = RuleResources.table("latin-to-ascii.properties");
        this.uppercaseContext = rules.value("cyrillic-to-latin.uppercase-context");
    }

    /**
     * Converts a single word.
     *
     * @param word       the Cyrillic text, without whitespace
     * @param asciiOnly  whether to produce plain ASCII; Latin letters with
     *                   diacritics already present in the word are folded as well
     */
    String convert(String word, boolean asciiOnly) {
        var out = new StringBuilder(word.length() + 4);
        for (int i = 0; i < word.length(); i++) {
            String letter = word.substring(i, i + 1);
            String mapped = null;
            if (isUppercaseContext(word, i + 1)) {
                mapped = (asciiOnly ? asciiUppercase : uppercase).get(letter);
            }
            if (mapped == null && asciiOnly) {
                mapped = ascii.get(letter);
            }
            if (mapped == null) {
                mapped = standard.get(letter);
            }
            if (mapped == null && asciiOnly) {
                mapped = foldToAscii.get(letter);
            }
            out.append(mapped != null ? mapped : letter);
        }
        return out.toString();
    }

    /**
     * Whether the character at {@code index} calls for all capitals. The end of the
     * word counts as such a character (words never contain whitespace).
     */
    private boolean isUppercaseContext(String word, int index) {
        return index >= word.length() || uppercaseContext.indexOf(word.charAt(index)) >= 0;
    }
}

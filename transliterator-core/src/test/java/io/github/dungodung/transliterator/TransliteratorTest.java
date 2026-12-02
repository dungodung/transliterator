package io.github.dungodung.transliterator;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.github.dungodung.transliterator.Direction.TO_CYRILLIC;
import static io.github.dungodung.transliterator.Direction.TO_LATIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Expected values were cross-checked against the original 2006 implementation
 * (org.filip.core.Parser); tests marked "fixed" document deliberate deviations
 * from it.
 */
class TransliteratorTest {

    private static final Transliterator TRANSLITERATOR = Transliterator.create();
    private static final TransliterationOptions DEFAULTS = TransliterationOptions.DEFAULTS;

    private static String toCyrillic(String text) {
        return TRANSLITERATOR.transliterate(text, TO_CYRILLIC);
    }

    private static String toCyrillic(String text, TransliterationOptions options) {
        return TRANSLITERATOR.transliterate(text, TO_CYRILLIC, options);
    }

    private static String toLatin(String text) {
        return TRANSLITERATOR.transliterate(text, TO_LATIN);
    }

    private static String toLatin(String text, TransliterationOptions options) {
        return TRANSLITERATOR.transliterate(text, TO_LATIN, options);
    }

    @Nested
    class LatinToCyrillicLetters {

        @ParameterizedTest
        @CsvSource({
                "Ljubičasta džungla, Љубичаста џунгла",
                "LJILJANA NJEGOŠ DŽEP, ЉИЉАНА ЊЕГОШ ЏЕП",
                "Đorđe Ćirić Šuma Žaba Čačak, Ђорђе Ћирић Шума Жаба Чачак",
                "abcčćddžđefghijklljmnnjoprsštuvzž, абцчћдџђефгхијклљмнњопрсштувзж",
        })
        void convertsLettersAndDigraphs(String latin, String cyrillic) {
            assertEquals(cyrillic, toCyrillic(latin));
        }

        @Test
        void lettersWithoutCyrillicCounterpartAreKeptInMixedWords() {
            assertEquals("123абц", toCyrillic("123abc"));
        }

        @Test
        void djIsTwoLettersByDefault() {
            assertEquals("дјевојка Дјордје ДЈОРДЈЕ", toCyrillic("djevojka Djordje DJORDJE"));
        }

        @Test
        void djCanBeMergedIntoDje() {
            assertEquals("ђевојка Ђорђе ЂОРЂЕ", toCyrillic("djevojka Djordje DJORDJE", DEFAULTS.withDjAsDje(true)));
        }
    }

    @Nested
    class DigraphExceptions {

        @ParameterizedTest
        @CsvSource({
                "injekcija, инјекција",
                "Konjugacija, Конјугација",
                "vanjezički, ванјезички",
                "TANJUG, ТАНЈУГ",
                "Tanjuga, Танјуга",
                "nadživeti, надживети",
                "podžupan, поджупан",
                "odživjeti, одживјети",
        })
        void keepsDigraphSplitInExceptionWords(String latin, String cyrillic) {
            assertEquals(cyrillic, toCyrillic(latin));
        }

        @Test
        void exceptionsForDjApplyEvenWhenDjIsMerged() {
            var options = DEFAULTS.withDjAsDje(true);
            assertEquals("подједнако одједном надјачати ђак", toCyrillic("podjednako odjednom nadjačati djak", options));
        }

        @Test
        void wholeWordExceptionsDoNotMatchLongerWords() {
            // "tanjug[au]?" is a whole-word entry: "tanjugovski" is not an exception.
            assertEquals("тањуговски", toCyrillic("tanjugovski"));
        }

        @Test
        void exceptionWordsMayCarryTrailingPunctuation() {
            assertEquals("инјекција, инјекција!", toCyrillic("injekcija, injekcija!"));
        }

        @Test
        void exceptionWordsMustStartTheToken() {
            // Known limitation, as in the original: a leading bracket defeats the exception list.
            assertEquals("(ињекција)", toCyrillic("(injekcija)"));
        }

        @Test
        void fixedSplitNjKeepsLowerCaseJ() {
            // The original produced "КонјугацијаНЈ" here (capital Ј after a split "Nj").
            assertEquals("КонјугацијаНј", toCyrillic("KonjugacijaNj"));
        }

        @Test
        void fixedExceptionWordsDoNotForceDjMerging() {
            // The original merged "dj" into ђ in nj/dž exception words even with the option off.
            assertEquals("инјекцијародјен", toCyrillic("injekcijarodjen"));
        }
    }

    @Nested
    class KeptWords {

        @ParameterizedTest
        @CsvSource({
                "http://example.org/ljubav",
                "(https://x.com)",
                "FTP://a.b",
                "irc://chat",
        })
        void urlsAreKept(String url) {
            assertEquals(url, toCyrillic(url));
        }

        @Test
        void wordsWithForeignLettersAreKept() {
            assertEquals("Washington Müller Łódź xerox ћао", toCyrillic("Washington Müller Łódź xerox ćao"));
        }

        @Test
        void wordsWithForeignLettersCanBeConverted() {
            // Letters without a Cyrillic counterpart stay as they are.
            assertEquals("Wасхингтон xероx", toCyrillic("Washington xerox", DEFAULTS.withConvertForeignWords(true)));
        }

        @Test
        void wordsWithNonSerbianCyrillicAreKept() {
            assertEquals("Юрий Ѓорѓе Lenjingrad", toLatin("Юрий Ѓорѓе Лењинград"));
        }

        @Test
        void wordsWithNonSerbianCyrillicCanBeConverted() {
            assertEquals("Юriй", toLatin("Юрий", DEFAULTS.withConvertForeignWords(true)));
        }
    }

    @Nested
    class RomanNumerals {

        @Test
        void romanNumeralsAreKept() {
            assertEquals("Глава XII, том IV (MCMXC) и XX. век", toCyrillic("Glava XII, tom IV (MCMXC) i XX. vek"));
        }

        @Test
        void capitalIAtSentenceStartIsTheConjunction() {
            assertEquals("И тада. И онда, глава I.", toCyrillic("I tada. I onda, glava I."));
        }

        @Test
        void datesWithRomanMonthsKeepTheMonth() {
            assertEquals("12.XII.2006 1.IV.99", toCyrillic("12.XII.2006 1.IV.99"));
        }

        @Test
        void fixedTrailingPeriodOfDateIsKept() {
            // The original dropped the final period: "12.XII.2006".
            assertEquals("Рођен 12.XII.2006. године", toCyrillic("Rođen 12.XII.2006. godine"));
        }

        @Test
        void fixedDatesWithSlashes() {
            // The original produced "12/XИИ/2006".
            assertEquals("12/XII/2006", toCyrillic("12/XII/2006"));
        }

        @Test
        void romanNumeralsCanBeTurnedOff() {
            assertEquals("Глава ВИИ", toCyrillic("Glava VII", DEFAULTS.withRomanNumerals(RomanNumeralMode.OFF)));
            // X is a foreign letter, so words containing it are kept regardless.
            assertEquals("XII", toCyrillic("XII", DEFAULTS.withRomanNumerals(RomanNumeralMode.OFF)));
        }

        @Test
        void professionalModeRestoresNumeralsAfterTransliteration() {
            var options = DEFAULTS.withRomanNumerals(RomanNumeralMode.PROFESSIONAL);
            assertEquals("Глава XII", toCyrillic("Glava XII", options));
            assertEquals("Луј (XIV) и Петар", toCyrillic("Luj (XIV) i Petar", options));
            // Words made of look-alike letters are indistinguishable from numerals.
            assertEquals("Ово је DIM.", toCyrillic("Ovo je DIM.", options));
            assertEquals("Ово је дим.", toCyrillic("Ovo je dim.", options));
        }

        @Test
        void romanNumeralsOnlyMatterForLatinToCyrillic() {
            assertEquals("XII Glava", toLatin("XII Глава"));
        }
    }

    @Nested
    class SiUnits {

        @Test
        void unitsAreKeptEverywhereByDefault() {
            assertEquals("5 kg 10°C 3t 2,5 km и kPa", toCyrillic("5 kg 10°C 3t 2,5 km i kPa"));
        }

        @Test
        void unitsFollowedByPunctuationAreConverted() {
            // Known limitation, as in the original: the unit must be the whole word.
            assertEquals("5 кг, 10°Ц.", toCyrillic("5 kg, 10°C."));
        }

        @Test
        void standaloneOnlyUnitsAreConvertedWhenGluedToNumbers() {
            assertEquals("5мол mol", toCyrillic("5mol mol"));
        }

        @Test
        void unitsCanBeKeptOnlyAfterNumbers() {
            var options = DEFAULTS.withSiUnits(SiUnitMode.AFTER_NUMBERS);
            assertEquals("5 kg и кг, 5kg рад 2 rad", toCyrillic("5 kg i kg, 5kg rad 2 rad", options));
        }

        @Test
        void unitsCanBeTurnedOff() {
            assertEquals("5 кг 5кг", toCyrillic("5 kg 5kg", DEFAULTS.withSiUnits(SiUnitMode.OFF)));
        }
    }

    @Nested
    class CyrillicToLatin {

        @ParameterizedTest
        @CsvSource({
                "Љубичаста џунгла, Ljubičasta džungla",
                "ЊЕГОШ Његош ЏЕП, NJEGOŠ Njegoš DŽEP",
                "Ђорђе Ћирић, Đorđe Ćirić",
                "Љ Њ Џ, LJ NJ DŽ",
                "ЊЉ, NJLJ",
        })
        void convertsLettersAndDigraphs(String cyrillic, String latin) {
            assertEquals(latin, toLatin(cyrillic));
        }

        @Test
        void asciiMode() {
            assertEquals("Ljubicasta dzungla, Djordje DJURA DZEP NJEGOS",
                    toLatin("Љубичаста џунгла, Ђорђе ЂУРА ЏЕП ЊЕГОШ", DEFAULTS.withAsciiLatin(true)));
        }

        @Test
        void asciiModeAlsoFoldsLatinAlreadyInTheText() {
            assertEquals("cao Djordje", toLatin("ćao Đorđe", DEFAULTS.withAsciiLatin(true)));
        }

        @Test
        void fixedAsciiModeFoldsExistingDzOnce() {
            // The original produced "dzzep" and "DZZEP".
            assertEquals("dzep DZEP", toLatin("džep DŽEP", DEFAULTS.withAsciiLatin(true)));
        }
    }

    @Nested
    class ProtectedSections {

        @Test
        void textBetweenMarkersIsNotTransliteratedAndMarkersAreRemoved() {
            assertEquals("Ово је Washington, ne diraj ово", toCyrillic("Ovo je {{Washington, ne diraj}} ovo"));
        }

        @Test
        void otherMarkersCanBeChosen() {
            var options = DEFAULTS.withProtectionMarkers(ProtectionMarkers.BRACKETS);
            assertEquals("ово {{ово}} ne ово", toCyrillic("ovo {{ovo}} [[ne]] ovo", options));
        }

        @Test
        void markersCanBeDisabled() {
            var options = DEFAULTS.withProtectionMarkers(ProtectionMarkers.NONE);
            assertEquals("{{не}}", toCyrillic("{{ne}}", options));
        }

        @Test
        void unclosedSectionExtendsToTheEnd() {
            assertEquals("ово ne diraj", toCyrillic("ovo {{ne diraj"));
        }

        @Test
        void markersWorkForCyrillicToLatin() {
            assertEquals("ovo Ово ovo", toLatin("ово {{Ово}} ово"));
        }

        @Test
        void fixedTextEndingWithMarkerIsNotLost() {
            // The original returned an empty string here.
            assertEquals("ово ", toCyrillic("ovo {{"));
        }

        @Test
        void fixedLoneMarkerDoesNotCrash() {
            // The original threw ArrayIndexOutOfBoundsException.
            assertEquals("", toCyrillic("{{"));
            assertEquals("}}}}", toCyrillic("}}}}"));
        }

        @Test
        void protectedSectionSeparatesNumberFromUnit() {
            var options = DEFAULTS.withSiUnits(SiUnitMode.AFTER_NUMBERS);
            assertEquals("5 x рад", toCyrillic("5 {{x}} rad", options));
        }
    }

    @Nested
    class Whitespace {

        @Test
        void fixedWhitespaceIsPreservedExactly() {
            // The original dropped trailing whitespace, converted tabs to spaces and lost \r.
            String text = "  prvi\tred  \r\ndrugi red\n\n";
            assertEquals("  први\tред  \r\nдруги ред\n\n", toCyrillic(text));
        }

        @Test
        void emptyText() {
            assertEquals("", toCyrillic(""));
            assertEquals("", toLatin(""));
        }
    }

    @Test
    void roundTrip() {
        String latin = "Ljubičasta džungla, Đorđe i Njegoš.";
        assertEquals(latin, toLatin(toCyrillic(latin)));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> TRANSLITERATOR.transliterate(null, TO_LATIN));
        assertThrows(NullPointerException.class, () -> TRANSLITERATOR.transliterate("", null));
        assertThrows(NullPointerException.class, () -> TRANSLITERATOR.transliterate("", TO_LATIN, null));
    }
}

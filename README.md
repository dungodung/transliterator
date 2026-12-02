# Transliterator

Transliterates Serbian text between the Latin (*latinica*) and Cyrillic (*ćirilica*) scripts.

```
Ljubičasta džungla, 12.XII.2006. godine, 5 kg i http://example.org
Љубичаста џунгла, 12.XII.2006. године, 5 kg и http://example.org
```

It does more than swap letters. It also recognizes words that should stay as they are:

- **URLs** (`http://`, `https://`, `ftp://`, `irc://`)
- **words with foreign letters** (`Washington`, `Müller`, `Юрий`)
- **Roman numerals and dates** (`XII`, `(IV)`, `12.XII.2006`). A capital `I` at the start of a sentence is treated as the conjunction *и*.
- **SI unit symbols** (`kg`, `km`, `kPa`, `°C`), either everywhere or only after a number
- **protected sections** written between doubled brackets: `{{Ne diraj ovo}}`

It also handles digraphs: `lj → љ`, `nj → њ`, `dž → џ`, and optionally `dj → ђ` for text typed without diacritics. A dictionary of exceptions covers words where a digraph stays two letters, such as *injekcija → инјекција* and *nadživeti → надживети*.

## History

Transliterator was written around 2006 by Filip Maljković. It started as a simple Latin-to-Cyrillic converter for the Serbian Wikipedia and grew from there. The original Java 1.4 / Swing / Ant source is preserved unchanged in the first commit and under the tag [`v1.3.7alpha`](../../tree/v1.3.7alpha).

Version 2.0 is a modernization of that code for Java 21. The transliteration rules are the same, but every word list, alphabet and UI text now lives in a resource file instead of the code, and the project has a command-line tool.

## Modules

| Module | What it is |
|---|---|
| `transliterator-core` | The engine. Plain Java library with no dependencies. |
| `transliterator-cli` | Command-line tool (uses [picocli](https://picocli.info)). |
| `transliterator-gui` | The Swing desktop application, with a Latin or Cyrillic interface. |
| `transliterator-app` | Packages everything into one executable jar. |

## Building

Requires JDK 21 or later. Maven is provided by the wrapper.

```sh
./mvnw verify
```

This produces a single executable jar, `dist/transliterator.jar`. Run it without arguments to open the desktop application; run it with arguments to use it as a command-line tool. Without a display it always works as a command-line tool.

## Command line

```sh
java -jar transliterator.jar -c article.txt                 # Latin → Cyrillic
echo "Ђорђе" | java -jar transliterator.jar --to-latin       # Cyrillic → Latin: Đorđe
java -jar transliterator.jar -l --ascii -o out.txt in.txt   # Cyrillic → ASCII Latin: Djordje
```

| Option | Meaning |
|---|---|
| `-c`, `--to-cyrillic` / `-l`, `--to-latin` | Direction (one is required). |
| `--dj` | Latin → Cyrillic: write `dj` as `ђ`. |
| `--ascii` | Cyrillic → Latin: plain ASCII output (`č` → `c`, `đ` → `dj`, ...). |
| `--foreign` | Also transliterate words with foreign letters. |
| `--roman=on\|professional\|off` | Roman numeral handling (default `on`). `professional` converts everything first and then restores numerals by context. It is slower, but it also finds numerals inside punctuation. |
| `--si=on\|after-numbers\|off` | SI unit handling (default `on`). |
| `--protect=braces\|brackets\|parentheses\|angle-brackets\|none` | Markers of protected sections (default `braces`, i.e. `{{ }}`). |
| `-o`, `--output=FILE` | Write to a file instead of standard output. |
| `--charset=CHARSET` | Input/output encoding (default `UTF-8`). |

Input comes from the files given as arguments (concatenated), or from standard input when there are none or when the argument is `-`. Run with `--help` for the full help.

## Desktop application

```sh
java -jar dist/transliterator.jar
```

(or double-click the jar).

Type or open a text, then press **Latinica → Ćirilica** or **Ćirilica → Latinica**. All options, including the interface script, are in *Program → Podešavanja*.

## Library

```java
Transliterator transliterator = Transliterator.create();   // thread-safe, reuse it
transliterator.transliterate("Ljubičasta džungla", Direction.TO_CYRILLIC);   // "Љубичаста џунгла"

var options = TransliterationOptions.DEFAULTS
        .withAsciiLatin(true)
        .withProtectionMarkers(ProtectionMarkers.NONE);
transliterator.transliterate("Ђорђе", Direction.TO_LATIN, options);          // "Djordje"
```

## Where things live

None of the language data is in the Java code. It's in resource files, so you can change it without touching the code:

| File | Contents |
|---|---|
| `transliterator-core/.../rules/latin-to-cyrillic.properties` | Letter and digraph mapping. |
| `.../rules/cyrillic-to-latin*.properties` | Reverse mapping, ASCII variant, all-capitals variants (`ЊЕГОШ → NJEGOŠ`). |
| `.../rules/latin-to-ascii.properties` | Diacritic folding for ASCII mode. |
| `.../rules/classification.properties` | Alphabets, foreign letters, punctuation classes, URL schemes, SI units, Roman numeral settings. |
| `.../rules/exceptions/split-{nj,dz,dj}.txt` | Words in which a digraph stays two letters. One regular expression per line. |
| `.../rules/roman-numeral-lookalikes.properties` | Cyrillic letters that look like Roman digits (professional mode). |
| `transliterator-cli/.../messages.properties` | CLI help and messages. |
| `transliterator-gui/.../ui_latin.properties`, `ui_cyrillic.properties` | GUI texts in both scripts. |
| `transliterator-gui/.../gui.properties` | Window size, keyboard shortcuts, colours, file extensions. |
| `transliterator-gui/.../application.properties` | Version and contact details. |

## Changes in behaviour from the original

The engine was checked against the original `Parser` class by differential testing: 200,000 random texts, covering every combination of options. Outputs are identical except for these deliberate fixes:

- **Text is no longer lost or crashed on.** The original returned an empty result when the text ended with an opening marker (`ovo {{`). It threw exceptions on inputs such as `{{` or `}}}}`.
- **Whitespace is preserved exactly.** The original dropped trailing spaces and blank lines, turned tabs into spaces and lost `\r`.
- **Dates with Roman months** keep their final period (`12.XII.2006.`). Slash-separated dates (`12/XII/2006`) now work too.
- **ASCII mode** no longer turns a Latin `dž` that was already in the text into `dzz`.
- **Exception words** split their digraph in any capitalization. They no longer force `dj → ђ` when that option is off, and a split `Nj` gives `Нј` instead of `НЈ`.
- **Encoding damage repaired.** Eight `č` characters in the exception patterns had been corrupted to `?` in the original source file (for example, `nadjačati` never matched).
- **Professional Roman mode:** fixed a typo that kept 7-digit numerals in brackets from being found. Fixed edge cases where the text's end could be truncated or padded with spaces.
- **Stray closing markers:** text after a `}}` that has no matching `{{` is now transliterated, and the marker is kept. The original dropped the marker and left the rest of the text untouched.
- The "previous word was a number" state (used by SI units) is reset for each conversion. In the original it leaked from one conversion to the next.

A few original quirks were kept on purpose, because changing them would change how ordinary text comes out:

- Standalone unit symbols are kept in Latin by default, including some that are also Serbian words: `rad`, `kat`, `Pa`, `A`, `T`. Use `--si=after-numbers` to avoid this.
- A unit followed by punctuation (`5 kg,`) is transliterated.
- An exception word preceded by a bracket (`(injekcija)`) is not recognized.

## Contributors

Filip Maljković (author). Thanks to Jomo (RzBrzotrz), SpeedyGonsales, Kašter, Đorđe Stakić, Goran Obradović, Elephantus, Saša Stefanović, Brane Jovanović, Jovan Vuković and others.

## License

Copyright © 2006–2026 Filip Maljković

This program is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, either version 3 of the
License, or (at your option) any later version. See [LICENSE](LICENSE).

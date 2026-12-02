package io.github.dungodung.transliterator.cli;

import io.github.dungodung.transliterator.Direction;
import io.github.dungodung.transliterator.ProtectionMarkers;
import io.github.dungodung.transliterator.RomanNumeralMode;
import io.github.dungodung.transliterator.SiUnitMode;
import io.github.dungodung.transliterator.TransliterationOptions;
import io.github.dungodung.transliterator.Transliterator;
import io.github.dungodung.transliterator.cli.KebabCaseEnumConverter.ProtectionMarkersConverter;
import io.github.dungodung.transliterator.cli.KebabCaseEnumConverter.RomanNumeralModeConverter;
import io.github.dungodung.transliterator.cli.KebabCaseEnumConverter.SiUnitModeConverter;
import picocli.CommandLine;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/** Command-line entry point: transliterates files or standard input. */
@Command(
        name = "transliterator",
        resourceBundle = CliMessages.BUNDLE,
        mixinStandardHelpOptions = true,
        versionProvider = VersionProvider.class,
        sortOptions = false,
        usageHelpAutoWidth = true)
public final class TransliteratorCommand implements Callable<Integer> {

    static final int EXIT_OK = 0;
    static final int EXIT_IO_ERROR = 1;

    /** The path that stands for standard input. */
    private static final String STDIN = "-";

    @Spec
    private CommandSpec spec;

    @ArgGroup(exclusive = true, multiplicity = "1")
    private Target target;

    static final class Target {
        @Option(names = {"-c", "--to-cyrillic"}, descriptionKey = "to-cyrillic", required = true)
        boolean toCyrillic;

        @Option(names = {"-l", "--to-latin"}, descriptionKey = "to-latin", required = true)
        boolean toLatin;

        Direction direction() {
            return toCyrillic ? Direction.TO_CYRILLIC : Direction.TO_LATIN;
        }
    }

    @Option(names = "--dj", descriptionKey = "dj")
    private boolean djAsDje;

    @Option(names = "--ascii", descriptionKey = "ascii")
    private boolean asciiLatin;

    @Option(names = "--foreign", descriptionKey = "foreign")
    private boolean convertForeignWords;

    @Option(names = "--roman", descriptionKey = "roman", paramLabel = "MODE", defaultValue = "on",
            converter = RomanNumeralModeConverter.class, completionCandidates = RomanNumeralModeConverter.class)
    private RomanNumeralMode romanNumerals;

    @Option(names = "--si", descriptionKey = "si", paramLabel = "MODE", defaultValue = "on",
            converter = SiUnitModeConverter.class, completionCandidates = SiUnitModeConverter.class)
    private SiUnitMode siUnits;

    @Option(names = "--protect", descriptionKey = "protect", paramLabel = "MARKERS", defaultValue = "braces",
            converter = ProtectionMarkersConverter.class, completionCandidates = ProtectionMarkersConverter.class)
    private ProtectionMarkers protectionMarkers;

    @Option(names = {"-o", "--output"}, descriptionKey = "output", paramLabel = "FILE")
    private Path output;

    @Option(names = "--charset", descriptionKey = "charset", paramLabel = "CHARSET", defaultValue = "UTF-8")
    private Charset charset;

    @Parameters(descriptionKey = "files", paramLabel = "FILE", arity = "0..*")
    private List<String> files = new ArrayList<>();

    private final InputStream stdin;
    private final OutputStream stdout;

    TransliteratorCommand(InputStream stdin, OutputStream stdout) {
        this.stdin = stdin;
        this.stdout = stdout;
    }

    public static void main(String[] args) {
        System.exit(commandLine(System.in, System.out).execute(args));
    }

    static CommandLine commandLine(InputStream stdin, OutputStream stdout) {
        return new CommandLine(new TransliteratorCommand(stdin, stdout));
    }

    @Override
    public Integer call() {
        var options = new TransliterationOptions(
                djAsDje, asciiLatin, convertForeignWords, romanNumerals, siUnits, protectionMarkers);
        var transliterator = Transliterator.create();

        var result = new StringBuilder();
        for (String file : files.isEmpty() ? List.of(STDIN) : files) {
            try {
                result.append(transliterator.transliterate(read(file), target.direction(), options));
            } catch (IOException e) {
                return fail("error.read", file.equals(STDIN) ? CliMessages.format("stdin") : file, describe(e));
            }
        }
        try {
            write(result.toString());
        } catch (IOException e) {
            return fail("error.write", output, describe(e));
        }
        return EXIT_OK;
    }

    private String read(String file) throws IOException {
        if (file.equals(STDIN)) {
            return new String(stdin.readAllBytes(), charset);
        }
        return Files.readString(Path.of(file), charset);
    }

    private void write(String text) throws IOException {
        if (output != null) {
            Files.writeString(output, text, charset);
        } else {
            stdout.write(text.getBytes(charset));
            stdout.flush();
        }
    }

    private int fail(String key, Object... args) {
        spec.commandLine().getErr().println(CliMessages.format(key, args));
        return EXIT_IO_ERROR;
    }

    private static String describe(IOException e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }
}

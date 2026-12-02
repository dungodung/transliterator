package io.github.dungodung.transliterator.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransliteratorCommandTest {

    private record Result(int exitCode, String out, String err) {
    }

    private static Result run(String stdin, String... args) {
        var out = new ByteArrayOutputStream();
        var err = new StringWriter();
        var commandLine = TransliteratorCommand.commandLine(
                new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8)), out);
        commandLine.setErr(new PrintWriter(err));
        commandLine.setOut(new PrintWriter(err)); // help/version text
        int exitCode = commandLine.execute(args);
        return new Result(exitCode, out.toString(StandardCharsets.UTF_8), err.toString());
    }

    @Test
    void transliteratesStandardInput() {
        var result = run("Ljubičasta džungla\n", "-c");
        assertEquals(0, result.exitCode());
        assertEquals("Љубичаста џунгла\n", result.out());
    }

    @Test
    void transliteratesToLatinWithOptions() {
        assertEquals("Djordje DZEP", run("Ђорђе ЏЕП", "--to-latin", "--ascii").out());
    }

    @Test
    void acceptsKebabCaseEnumValues() {
        assertEquals("5 kg и кг", run("5 kg i kg", "-c", "--si=after-numbers").out());
        assertEquals("{{не}}", run("{{ne}}", "-c", "--protect", "none").out());
    }

    @Test
    void rejectsUnknownEnumValues() {
        var result = run("", "-c", "--roman=maybe");
        assertEquals(2, result.exitCode());
        assertTrue(result.err().contains("on, professional, off"), result.err());
    }

    @Test
    void requiresADirection() {
        var result = run("x");
        assertEquals(2, result.exitCode());
        assertTrue(result.err().contains("--to-cyrillic"), result.err());
    }

    @Test
    void directionsAreMutuallyExclusive() {
        assertEquals(2, run("x", "-c", "-l").exitCode());
    }

    @Test
    void readsFilesAndWritesOutputFile(@TempDir Path dir) throws IOException {
        Path first = Files.writeString(dir.resolve("a.txt"), "prvi ");
        Path second = Files.writeString(dir.resolve("b.txt"), "drugi");
        Path output = dir.resolve("out.txt");

        var result = run("", "-c", "-o", output.toString(), first.toString(), second.toString());

        assertEquals(0, result.exitCode());
        assertEquals("", result.out());
        assertEquals("први други", Files.readString(output));
    }

    @Test
    void supportsOtherCharsets(@TempDir Path dir) throws IOException {
        Charset windows1251 = Charset.forName("windows-1251");
        Path input = Files.writeString(dir.resolve("in.txt"), "Чаша", windows1251);
        Path output = dir.resolve("out.txt");

        var result = run("", "-l", "--ascii", "--charset=windows-1251", "-o", output.toString(), input.toString());

        assertEquals(0, result.exitCode());
        assertEquals("Casa", Files.readString(output, windows1251));
    }

    @Test
    void reportsMissingFiles(@TempDir Path dir) {
        var result = run("", "-c", dir.resolve("missing.txt").toString());
        assertEquals(1, result.exitCode());
        assertTrue(result.err().startsWith("Cannot read "), result.err());
    }

    @Test
    void printsHelpAndVersion() {
        var help = run("", "--help");
        assertEquals(0, help.exitCode());
        assertTrue(help.err().contains("Transliterates Serbian text"), help.err());
        assertTrue(help.err().contains("--to-cyrillic"), help.err());

        var version = run("", "--version");
        assertEquals(0, version.exitCode());
        assertTrue(version.err().startsWith("transliterator "), version.err());
    }
}

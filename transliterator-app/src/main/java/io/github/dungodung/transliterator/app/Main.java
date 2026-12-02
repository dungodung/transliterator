package io.github.dungodung.transliterator.app;

import io.github.dungodung.transliterator.cli.TransliteratorCommand;
import io.github.dungodung.transliterator.gui.TransliteratorApp;

import java.awt.GraphicsEnvironment;

/**
 * Entry point of the all-in-one jar: without arguments it opens the desktop
 * application; with arguments (or without a display) it acts as the command-line tool.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0 && !GraphicsEnvironment.isHeadless()) {
            TransliteratorApp.main(args);
        } else {
            TransliteratorCommand.main(args);
        }
    }
}

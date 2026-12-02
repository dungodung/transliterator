package io.github.dungodung.transliterator.gui;

import io.github.dungodung.transliterator.TransliterationOptions;

/** What the user can change in the options dialog. */
record GuiSettings(TransliterationOptions options, InterfaceScript interfaceScript) {

    static final GuiSettings DEFAULTS = new GuiSettings(TransliterationOptions.DEFAULTS, InterfaceScript.LATIN);
}

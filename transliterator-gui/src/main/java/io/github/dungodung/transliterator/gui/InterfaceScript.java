package io.github.dungodung.transliterator.gui;

/** The script the user interface is shown in. */
enum InterfaceScript {
    LATIN("io.github.dungodung.transliterator.gui.ui_latin"),
    CYRILLIC("io.github.dungodung.transliterator.gui.ui_cyrillic");

    private final String bundle;

    InterfaceScript(String bundle) {
        this.bundle = bundle;
    }

    String bundle() {
        return bundle;
    }
}

package io.github.dungodung.transliterator.gui;

import javax.swing.AbstractAction;
import java.awt.event.ActionEvent;
import java.io.Serial;

/** A Swing action whose name, tooltip and mnemonic come from {@link UiText}. */
final class LocalizedAction extends AbstractAction {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String TOOLTIP_SUFFIX = ".tooltip";

    private final String textKey;
    private final transient Runnable handler;

    LocalizedAction(String textKey, Runnable handler) {
        this.textKey = textKey;
        this.handler = handler;
    }

    /** Sets the texts in the current interface script. */
    void applyTexts(UiText text) {
        putValue(NAME, text.get(textKey));
        putValue(SHORT_DESCRIPTION, text.optional(textKey + TOOLTIP_SUFFIX).orElse(null));
        putValue(MNEMONIC_KEY, text.mnemonic(textKey));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        handler.run();
    }
}

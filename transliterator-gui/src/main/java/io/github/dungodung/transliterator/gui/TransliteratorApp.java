package io.github.dungodung.transliterator.gui;

import io.github.dungodung.transliterator.Transliterator;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.GraphicsEnvironment;

/** Starts the desktop application. */
public final class TransliteratorApp {

    private TransliteratorApp() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println(new UiText(GuiSettings.DEFAULTS.interfaceScript()).get("app.headless"));
            System.exit(1);
        }
        var transliterator = Transliterator.create();
        var config = GuiConfig.load();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                // Keep the default look and feel.
            }
            new MainWindow(transliterator, config).setVisible(true);
        });
    }
}

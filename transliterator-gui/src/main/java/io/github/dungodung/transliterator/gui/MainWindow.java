package io.github.dungodung.transliterator.gui;

import io.github.dungodung.transliterator.Direction;
import io.github.dungodung.transliterator.TransliterationOptions;
import io.github.dungodung.transliterator.Transliterator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.io.Serial;

import static java.awt.GridBagConstraints.BOTH;
import static java.awt.GridBagConstraints.CENTER;
import static java.awt.GridBagConstraints.NONE;
import static java.awt.GridBagConstraints.NORTHEAST;

/** The main window: an input and an output text area with two conversion buttons. */
final class MainWindow extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient Transliterator transliterator;
    private final transient GuiConfig config;
    private transient GuiSettings settings = GuiSettings.DEFAULTS;
    private transient UiText text = new UiText(settings.interfaceScript());

    private final JTextArea input = new JTextArea();
    private final JTextArea output = new JTextArea();
    /** The text area that cut/copy/paste/select all apply to. */
    private JTextArea editTarget = input;

    private final JLabel inputLabel = new JLabel();
    private final JLabel outputLabel = new JLabel();
    private final JPanel content = new JPanel(new GridBagLayout());
    private final JMenu programMenu = new JMenu();
    private final JMenu editMenu = new JMenu();
    private final JMenu helpMenu = new JMenu();
    private final JFileChooser fileChooser = new JFileChooser();
    private transient FileNameExtensionFilter textFileFilter;

    private final transient List<LocalizedAction> actions = new ArrayList<>();
    private final LocalizedAction toCyrillic;
    private final LocalizedAction toLatin;

    MainWindow(Transliterator transliterator, GuiConfig config) {
        this.transliterator = transliterator;
        this.config = config;

        toCyrillic = action("main.to-cyrillic", null, () -> convert(Direction.TO_CYRILLIC));
        toLatin = action("main.to-latin", null, () -> convert(Direction.TO_LATIN));
        var open = action("action.open", "open", this::openFile);
        var save = action("action.save", "save", this::saveFile);
        var options = action("action.options", "options", this::showOptions);
        var exit = action("action.exit", "exit", this::dispose);
        var clear = action("action.clear", "clear", this::clear);
        var cut = action("action.cut", "cut", () -> editTarget.cut());
        var copy = action("action.copy", "copy", () -> editTarget.copy());
        var paste = action("action.paste", "paste", () -> editTarget.paste());
        var selectAll = action("action.select-all", "select-all", () -> editTarget.selectAll());
        var version = action("action.version", "version", () -> InfoDialogs.showVersion(this, text, config));
        var contact = action("action.contact", "contact", () -> InfoDialogs.showContact(this, text, config));
        var about = action("action.about", "about", () -> InfoDialogs.showAbout(this, text, config));
        var help = action("action.help", "help", () -> InfoDialogs.showHelp(this, text, config));

        var menuBar = new JMenuBar();
        menuBar.add(programMenu);
        programMenu.add(open);
        programMenu.add(save);
        programMenu.addSeparator();
        programMenu.add(options);
        programMenu.add(exit);
        menuBar.add(editMenu);
        editMenu.add(clear);
        editMenu.addSeparator();
        editMenu.add(cut);
        editMenu.add(copy);
        editMenu.add(paste);
        editMenu.add(selectAll);
        menuBar.add(helpMenu);
        helpMenu.add(version);
        helpMenu.addSeparator();
        helpMenu.add(contact);
        helpMenu.add(about);
        helpMenu.add(help);
        setJMenuBar(menuBar);

        var inputPopup = new JPopupMenu();
        inputPopup.add(cut);
        inputPopup.add(copy);
        inputPopup.add(paste);
        inputPopup.add(selectAll);
        var outputPopup = new JPopupMenu();
        outputPopup.add(copy);
        outputPopup.add(selectAll);

        configureTextArea(input, inputPopup);
        input.setCaretColor(config.caretColor());
        configureTextArea(output, outputPopup);
        output.setEditable(false);

        layOut();
        applyTexts();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(config.windowWidth(), config.windowHeight());
        setLocationRelativeTo(null);
        if (config.icon() != null) {
            setIconImage(getToolkit().getImage(config.icon()));
        }
    }

    private LocalizedAction action(String textKey, String acceleratorId, Runnable handler) {
        var action = new LocalizedAction(textKey, handler);
        if (acceleratorId != null) {
            config.accelerator(acceleratorId).ifPresent(key -> action.putValue(LocalizedAction.ACCELERATOR_KEY, key));
        }
        actions.add(action);
        return action;
    }

    private void configureTextArea(JTextArea area, JPopupMenu popup) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setComponentPopupMenu(popup);
        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                editTarget = area;
            }
        });
    }

    private void layOut() {
        int gap = config.gap();
        var labelInsets = new Insets(gap, 0, 0, gap);
        var areaInsets = new Insets(gap, gap, gap, gap);
        content.add(inputLabel, constraints(0, 0, 1, 0, 0, NORTHEAST, NONE, labelInsets));
        content.add(new JScrollPane(input), constraints(1, 0, 2, 1, 1, CENTER, BOTH, areaInsets));
        var buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 2 * gap, 0));
        buttons.add(new JButton(toCyrillic));
        buttons.add(new JButton(toLatin));
        content.add(buttons, constraints(1, 1, 2, 1, 0, CENTER, NONE, labelInsets));
        content.add(outputLabel, constraints(0, 2, 1, 0, 0, NORTHEAST, NONE, labelInsets));
        content.add(new JScrollPane(output), constraints(1, 2, 2, 1, 1, CENTER, BOTH, areaInsets));
        setContentPane(content);
    }

    private static GridBagConstraints constraints(int x, int y, int width, double weightX, double weightY,
                                                  int anchor, int fill, Insets insets) {
        return new GridBagConstraints(x, y, width, 1, weightX, weightY, anchor, fill, insets, 0, 0);
    }

    /** Sets all texts in the current interface script. */
    private void applyTexts() {
        actions.forEach(action -> action.applyTexts(text));
        setTitle(text.get("app.title"));
        int gap = config.gap();
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, text.get("app.title"), TitledBorder.LEFT, TitledBorder.TOP),
                BorderFactory.createEmptyBorder(gap, gap, gap, gap)));
        inputLabel.setText(text.get("main.input"));
        outputLabel.setText(text.get("main.output"));
        localize(programMenu, "menu.program");
        localize(editMenu, "menu.edit");
        localize(helpMenu, "menu.help");

        if (textFileFilter != null) {
            fileChooser.removeChoosableFileFilter(textFileFilter);
        }
        textFileFilter = new FileNameExtensionFilter(text.get("file.filter"), config.fileExtensions().toArray(String[]::new));
        fileChooser.setFileFilter(textFileFilter);
    }

    private void localize(JMenu menu, String key) {
        menu.setText(text.get(key));
        menu.setMnemonic(text.mnemonic(key));
    }

    private void convert(Direction direction) {
        String source = input.getText();
        TransliterationOptions options = settings.options();
        setBusy(true);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return transliterator.transliterate(source, direction, options);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    output.setText(get());
                    output.setCaretPosition(0);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    showError(text.format("main.error", e.getCause()));
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        toCyrillic.setEnabled(!busy);
        toLatin.setEnabled(!busy);
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void clear() {
        input.setText("");
        output.setText("");
    }

    private void openFile() {
        if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = fileChooser.getSelectedFile().toPath();
        try {
            input.setText(Files.readString(file, StandardCharsets.UTF_8));
            input.setCaretPosition(0);
        } catch (IOException e) {
            showError(text.format("file.error.read", file, describe(e)));
        }
    }

    private void saveFile() {
        while (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path file = withDefaultExtension(fileChooser.getSelectedFile().toPath());
            if (Files.exists(file) && !confirmOverwrite(file)) {
                continue; // let the user pick another name
            }
            try {
                Files.writeString(file, output.getText(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                showError(text.format("file.error.write", file, describe(e)));
            }
            return;
        }
    }

    /** Appends the default extension when the text file filter is selected and the name has none of its extensions. */
    private Path withDefaultExtension(Path file) {
        List<String> extensions = config.fileExtensions();
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        boolean hasExtension = extensions.stream().anyMatch(ext -> name.endsWith("." + ext.toLowerCase(Locale.ROOT)));
        if (fileChooser.getFileFilter() != textFileFilter || hasExtension || extensions.isEmpty()) {
            return file;
        }
        return file.resolveSibling(file.getFileName() + "." + extensions.getFirst());
    }

    private boolean confirmOverwrite(Path file) {
        return JOptionPane.showConfirmDialog(this, text.format("file.overwrite.message", file),
                text.get("file.overwrite.title"), JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, text.get("error.title"), JOptionPane.ERROR_MESSAGE);
    }

    private static String describe(IOException e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    private void showOptions() {
        OptionsDialog.show(this, text, config, settings).ifPresent(this::applySettings);
    }

    void applySettings(GuiSettings newSettings) {
        boolean scriptChanged = newSettings.interfaceScript() != settings.interfaceScript();
        settings = newSettings;
        if (scriptChanged) {
            text = new UiText(settings.interfaceScript());
            applyTexts();
        }
    }
}

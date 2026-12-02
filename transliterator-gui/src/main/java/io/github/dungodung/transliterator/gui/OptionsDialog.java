package io.github.dungodung.transliterator.gui;

import io.github.dungodung.transliterator.ProtectionMarkers;
import io.github.dungodung.transliterator.RomanNumeralMode;
import io.github.dungodung.transliterator.SiUnitMode;
import io.github.dungodung.transliterator.TransliterationOptions;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.KeyStroke;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.io.Serial;

/** Lets the user change the transliteration options and the interface script. */
final class OptionsDialog extends JDialog {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient UiText text;
    private final int gap;
    private final JPanel form = new JPanel(new GridBagLayout());
    private int rows;

    private final JRadioButton djSplit;
    private final JRadioButton djMerge;
    private final JComboBox<RomanNumeralMode> romanNumerals = new JComboBox<>(RomanNumeralMode.values());
    private final JRadioButton asciiYes;
    private final JRadioButton asciiNo;
    private final JRadioButton interfaceLatin;
    private final JRadioButton interfaceCyrillic;
    private final JRadioButton foreignYes;
    private final JRadioButton foreignNo;
    private final JComboBox<ProtectionMarkers> protectionMarkers = new JComboBox<>(
            Arrays.stream(ProtectionMarkers.values()).filter(m -> m != ProtectionMarkers.NONE).toArray(ProtectionMarkers[]::new));
    private final JCheckBox ignoreProtectionMarkers = new JCheckBox();
    private final JComboBox<SiUnitMode> siUnits = new JComboBox<>(SiUnitMode.values());

    private transient GuiSettings result;

    OptionsDialog(Frame owner, UiText text, GuiConfig config, GuiSettings current) {
        super(owner, text.get("options.title"), true);
        this.text = text;
        this.gap = config.gap();
        TransliterationOptions options = current.options();

        djSplit = radio("options.dj.split", !options.djAsDje());
        djMerge = radio("options.dj.merge", options.djAsDje());
        asciiYes = radio("options.yes", options.asciiLatin());
        asciiNo = radio("options.no", !options.asciiLatin());
        interfaceLatin = radio("options.interface.latin", current.interfaceScript() == InterfaceScript.LATIN);
        interfaceCyrillic = radio("options.interface.cyrillic", current.interfaceScript() == InterfaceScript.CYRILLIC);
        foreignYes = radio("options.yes", options.convertForeignWords());
        foreignNo = radio("options.no", !options.convertForeignWords());

        romanNumerals.setSelectedItem(options.romanNumerals());
        romanNumerals.setRenderer(renderer(RomanNumeralMode.class, mode -> text.get("options.roman." + kebabCase(mode))));
        siUnits.setSelectedItem(options.siUnits());
        siUnits.setRenderer(renderer(SiUnitMode.class, mode -> text.get("options.si." + kebabCase(mode))));
        protectionMarkers.setRenderer(renderer(ProtectionMarkers.class, m -> m.opening().orElseThrow() + " " + m.closing().orElseThrow()));
        boolean ignoreMarkers = options.protectionMarkers() == ProtectionMarkers.NONE;
        protectionMarkers.setSelectedItem(ignoreMarkers ? ProtectionMarkers.BRACES : options.protectionMarkers());
        protectionMarkers.setEnabled(!ignoreMarkers);
        ignoreProtectionMarkers.setText(text.get("options.protect.ignore"));
        ignoreProtectionMarkers.setMnemonic(text.mnemonic("options.protect.ignore"));
        ignoreProtectionMarkers.setSelected(ignoreMarkers);
        ignoreProtectionMarkers.addItemListener(e -> protectionMarkers.setEnabled(!ignoreProtectionMarkers.isSelected()));

        addRow("options.dj", pair(djSplit, djMerge));
        addRow("options.roman", romanNumerals);
        addRow("options.ascii", pair(asciiYes, asciiNo));
        addRow("options.interface", pair(interfaceLatin, interfaceCyrillic));
        addRow("options.foreign", pair(foreignYes, foreignNo));
        addRow("options.protect", flow(protectionMarkers, ignoreProtectionMarkers));
        addRow("options.si", siUnits);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, text.get("options.title"), TitledBorder.LEFT, TitledBorder.TOP),
                BorderFactory.createEmptyBorder(gap, gap, gap, gap)));

        var ok = button("options.ok", this::accept);
        var cancel = button("options.cancel", this::dispose);
        var buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, gap, gap));
        buttons.add(ok);
        buttons.add(cancel);

        var content = new JPanel(new BorderLayout());
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog and returns the new settings, or empty if it was cancelled. */
    static Optional<GuiSettings> show(Frame owner, UiText text, GuiConfig config, GuiSettings current) {
        var dialog = new OptionsDialog(owner, text, config, current);
        dialog.setVisible(true); // blocks: the dialog is modal
        return Optional.ofNullable(dialog.result);
    }

    private void accept() {
        var options = new TransliterationOptions(
                djMerge.isSelected(),
                asciiYes.isSelected(),
                foreignYes.isSelected(),
                (RomanNumeralMode) romanNumerals.getSelectedItem(),
                (SiUnitMode) siUnits.getSelectedItem(),
                ignoreProtectionMarkers.isSelected()
                        ? ProtectionMarkers.NONE
                        : (ProtectionMarkers) protectionMarkers.getSelectedItem());
        result = new GuiSettings(options, interfaceCyrillic.isSelected() ? InterfaceScript.CYRILLIC : InterfaceScript.LATIN);
        dispose();
    }

    private void addRow(String labelKey, JComponent control) {
        var insets = new Insets(gap, gap, gap, gap);
        form.add(new JLabel(text.get(labelKey)), new GridBagConstraints(0, rows, 1, 1, 0, 0,
                GridBagConstraints.EAST, GridBagConstraints.NONE, insets, 0, 0));
        form.add(control, new GridBagConstraints(1, rows, 1, 1, 1, 0,
                GridBagConstraints.WEST, GridBagConstraints.NONE, insets, 0, 0));
        rows++;
    }

    private JRadioButton radio(String textKey, boolean selected) {
        return new JRadioButton(text.get(textKey), selected);
    }

    private JPanel pair(JRadioButton first, JRadioButton second) {
        var group = new ButtonGroup();
        group.add(first);
        group.add(second);
        return flow(first, second);
    }

    private JPanel flow(JComponent... components) {
        var panel = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        for (JComponent component : components) {
            panel.add(component);
        }
        return panel;
    }

    private JButton button(String key, Runnable handler) {
        var button = new JButton(text.get(key));
        button.setToolTipText(text.optional(key + ".tooltip").orElse(null));
        button.setMnemonic(text.mnemonic(key));
        button.addActionListener(e -> handler.run());
        return button;
    }

    private static String kebabCase(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    private static <T> DefaultListCellRenderer renderer(Class<T> type, Function<T, String> label) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                String shown = type.isInstance(value) ? label.apply(type.cast(value)) : "";
                return super.getListCellRendererComponent(list, shown, index, selected, focused);
            }
        };
    }
}

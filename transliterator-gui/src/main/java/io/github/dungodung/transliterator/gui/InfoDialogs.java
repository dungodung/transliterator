package io.github.dungodung.transliterator.gui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** The informational dialogs of the Help menu. */
final class InfoDialogs {

    private InfoDialogs() {
    }

    static void showVersion(Frame owner, UiText text, GuiConfig config) {
        versionDialog(owner, text, config).setVisible(true);
    }

    static void showContact(Frame owner, UiText text, GuiConfig config) {
        contactDialog(owner, text, config).setVisible(true);
    }

    static void showAbout(Frame owner, UiText text, GuiConfig config) {
        textDialog(owner, text, config, "about.title", "about.text").setVisible(true);
    }

    static void showHelp(Frame owner, UiText text, GuiConfig config) {
        textDialog(owner, text, config, "help.title", "help.text").setVisible(true);
    }

    static JDialog versionDialog(Frame owner, UiText text, GuiConfig config) {
        var name = new JLabel(text.get("app.title"));
        var version = new JLabel(text.format("version.label", config.version()));
        version.setFont(version.getFont().deriveFont(Font.BOLD));
        version.setForeground(config.versionColor());
        return dialog(owner, text, config, "version.title",
                name, version, new JLabel(text.get("version.developer")), paragraph(text.get("version.thanks"), config));
    }

    static JDialog contactDialog(Frame owner, UiText text, GuiConfig config) {
        String subject = URLEncoder.encode(text.get("contact.email.subject"), StandardCharsets.UTF_8).replace("+", "%20");
        var links = new JPanel(new GridLayout(0, 2, config.gap(), config.gap()));
        links.add(new JLabel(text.get("contact.email")));
        links.add(link(config.contactEmail(), URI.create("mailto:" + config.contactEmail() + "?subject=" + subject)));
        links.add(new JLabel(text.get("contact.website")));
        links.add(link(config.contactWebsite(), URI.create(config.contactWebsite())));
        return dialog(owner, text, config, "contact.title", links);
    }

    static JDialog textDialog(Frame owner, UiText text, GuiConfig config, String titleKey, String textKey) {
        return dialog(owner, text, config, titleKey, paragraph(text.get(textKey), config));
    }

    /** A modal dialog with a titled frame around {@code body} and a close button; not yet shown. */
    private static JDialog dialog(Frame owner, UiText text, GuiConfig config, String titleKey, JComponent... body) {
        String title = text.get(titleKey);
        var dialog = new JDialog(owner, title, true);
        int gap = config.gap();

        var close = new JButton(text.get("dialog.close"));
        close.setToolTipText(text.get("dialog.close.tooltip"));
        close.setMnemonic(text.mnemonic("dialog.close"));
        close.addActionListener(e -> dialog.dispose());

        var panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.PAGE_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP),
                BorderFactory.createEmptyBorder(gap, gap, gap, gap)));
        for (JComponent component : body) {
            component.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(component);
            panel.add(Box.createVerticalStrut(gap));
        }
        close.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(close);

        dialog.setContentPane(panel);
        dialog.getRootPane().setDefaultButton(close);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    /** A wrapped, read-only block of text that looks like a label. */
    private static JTextArea paragraph(String content, GuiConfig config) {
        var area = new JTextArea(content);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UIManager.getFont("Label.font"));
        area.setBorder(null);
        // Wrap at a fixed width so that pack() can compute the height.
        int width = config.paragraphWidth();
        area.setSize(new Dimension(width, Short.MAX_VALUE));
        area.setPreferredSize(new Dimension(width, area.getPreferredSize().height));
        return area;
    }

    /** A label that opens {@code target} in the browser or mail client, where the platform supports it. */
    private static JLabel link(String label, URI target) {
        var link = new JLabel(label);
        Desktop.Action action = "mailto".equals(target.getScheme()) ? Desktop.Action.MAIL : Desktop.Action.BROWSE;
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(action)) {
            return link;
        }
        link.setFont(link.getFont().deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    if (action == Desktop.Action.MAIL) {
                        Desktop.getDesktop().mail(target);
                    } else {
                        Desktop.getDesktop().browse(target);
                    }
                } catch (IOException | UnsupportedOperationException ex) {
                    link.getToolkit().beep();
                }
            }
        });
        return link;
    }
}

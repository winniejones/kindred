package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

final class DocsPanel extends JPanel {
    final JTextPane content = new JTextPane();
    final JButton copy = new JButton("Copy Java");
    private final KindredTheme theme;
    private StoryDocs docs;

    DocsPanel(KindredTheme theme) {
        super(new BorderLayout(0, 10));
        this.theme = theme;
        setBackground(new Color(theme.panel()));
        setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        content.setEditable(false);
        content.setBackground(getBackground());
        content.setCaretColor(new Color(theme.accent()));
        content.setSelectionColor(new Color(theme.surface()));
        content.setSelectedTextColor(new Color(theme.text()));
        content.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        content.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        var scroll = new JScrollPane(content);
        scroll.setBorder(null);
        add(scroll);
        copy.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        copy.setBackground(new Color(theme.surface()));
        copy.setForeground(new Color(theme.text()));
        copy.setPreferredSize(new Dimension(0, 34));
        copy.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(docs.code()), null);
                copy.setText("Copied");
            } catch (IllegalStateException | HeadlessException | SecurityException unavailable) {
                copy.setText("Clipboard unavailable · Retry");
            }
        });
        add(copy, BorderLayout.SOUTH);
    }

    void showEntry(Story.Entry entry) {
        docs = StoryDocs.forEntry(entry);
        copy.setText("Copy Java");
        content.getAccessibleContext().setAccessibleName(entry.title + " documentation");
        content.setText("");
        append(entry.title + "\n", 19, theme.accent(), true, false);
        append(docs.usage() + "\n", 14, theme.text(), false, false);
        heading("JAVA");
        append(docs.code() + "\n", 13, theme.text(), false, true);
        section("PROPERTIES", docs.properties());
        section("EVENTS", docs.events());
        section("KEYBOARD", docs.keyboard());
        section("ACCESSIBILITY", docs.accessibility());
        section("SOURCE", source(docs.owner()) + "\n" + source(docs.example()));
        content.setCaretPosition(0);
    }

    private String source(Class<?> type) {
        String module = switch (type.getPackageName()) {
            case "com.kindred.ui" -> "ui-core";
            case "com.kindred.ui.game" -> "ui-game";
            case "com.kindred.ui.design" -> "ui-kindred";
            case "com.kindred.ui.playground" -> "ui-playground";
            default -> throw new IllegalArgumentException(type.getName());
        };
        return module + " / " + type.getSimpleName() + ".java";
    }

    private void heading(String name) {
        append("\n" + name + "\n", 12, theme.accent(), true, false);
    }

    private void section(String name, String body) {
        heading(name);
        append(body + "\n", 14, theme.text(), false, false);
    }

    private void append(String text, int size, int color, boolean bold, boolean code) {
        var style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, code ? Font.MONOSPACED : Font.SANS_SERIF);
        StyleConstants.setFontSize(style, size);
        StyleConstants.setBold(style, bold);
        StyleConstants.setForeground(style, new Color(color));
        if (code) StyleConstants.setBackground(style, new Color(theme.pressed()));
        var document = content.getStyledDocument();
        try {
            document.insertString(document.getLength(), text, style);
        } catch (BadLocationException error) {
            throw new IllegalStateException(error);
        }
    }
}

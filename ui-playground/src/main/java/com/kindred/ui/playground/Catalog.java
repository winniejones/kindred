package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

final class Catalog extends JPanel {
    final Playground preview;
    final Inspector inspector;
    final DocsPanel docs;
    final JToggleButton help = new JToggleButton("Docs    F1");
    final JTextField search = new JTextField();
    private final JPanel rows = new JPanel();
    private final KindredTheme theme;
    private Story.Entry active;
    private List<Story.Entry> matches;
    private int cursor;

    Catalog(KindredTheme theme, Story.Entry initial) {
        super(new BorderLayout());
        this.theme = theme;
        active = initial;
        preview = new Playground(theme, initial);
        var side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(256, 580));
        side.setBackground(new Color(theme.panel()));
        side.setBorder(BorderFactory.createEmptyBorder(18, 16, 12, 16));
        var heading = new JPanel(new BorderLayout(0, 12));
        heading.setOpaque(false);
        heading.add(label("K I N D R E D    /    UI", theme.accent(), 15), BorderLayout.NORTH);
        search.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        search.setBackground(new Color(theme.pressed()));
        search.setForeground(new Color(theme.text()));
        search.setCaretColor(search.getForeground());
        search.getAccessibleContext().setAccessibleName("Search stories");
        search.setToolTipText("Search by title, group or ID");
        var caption = label("Search stories", theme.muted(), 13);
        caption.setLabelFor(search);
        heading.add(caption);
        heading.add(search, BorderLayout.SOUTH);
        search.setPreferredSize(new Dimension(210, 34));
        side.add(heading, BorderLayout.NORTH);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBackground(side.getBackground());
        var scroll = new JScrollPane(rows, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(side.getBackground());
        side.add(scroll);
        side.add(label("↑ ↓  Browse     Enter  Open", theme.muted(), 12), BorderLayout.SOUTH);
        add(side, BorderLayout.WEST);
        var workspace = new JPanel(new BorderLayout());
        var toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        toolbar.setBackground(new Color(theme.pressed()));
        var reset = new JButton("Reset preview    Ctrl+R");
        reset.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        reset.setBackground(new Color(theme.surface()));
        reset.setForeground(new Color(theme.text()));
        reset.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                new Color(theme.border())), BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        reset.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { reset.setForeground(new Color(theme.accent())); }
            @Override public void focusLost(FocusEvent e) { reset.setForeground(new Color(theme.text())); }
        });
        reset.addActionListener(event -> {
            resetPreview();
            preview.requestFocusInWindow();
        });
        var palette = new JComboBox<>(new String[]{"Forest", "Dusk"});
        palette.setSelectedIndex(theme == KindredTheme.DUSK ? 1 : 0);
        palette.addActionListener(e -> preview.theme(palette.getSelectedIndex() == 0
                ? KindredTheme.FOREST : KindredTheme.DUSK));
        var viewport = new JComboBox<>(Viewport.Preset.values());
        viewport.addActionListener(e -> preview.viewport((Viewport.Preset) viewport.getSelectedItem()));
        var paletteLabel = label("Theme", theme.muted(), 12);
        paletteLabel.setLabelFor(palette);
        toolbar.add(paletteLabel);
        toolbar.add(palette);
        var viewportLabel = label("Viewport", theme.muted(), 12);
        viewportLabel.setLabelFor(viewport);
        toolbar.add(viewportLabel);
        toolbar.add(viewport);
        toolbar.add(reset);
        workspace.add(toolbar, BorderLayout.NORTH);
        workspace.add(preview);
        add(workspace);
        inspector = new Inspector(theme, preview);
        docs = new DocsPanel(theme);
        var tools = new JPanel(new BorderLayout());
        tools.setPreferredSize(new Dimension(336, 520));
        tools.setBackground(new Color(theme.panel()));
        var cards = new CardLayout();
        var pages = new JPanel(cards);
        pages.add(inspector, "controls");
        pages.add(docs, "docs");
        help.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
        help.setBackground(new Color(theme.surface()));
        help.setForeground(new Color(theme.text()));
        help.setPreferredSize(new Dimension(336, 38));
        help.addActionListener(event -> {
            boolean reading = help.isSelected();
            if (reading) docs.showEntry(active);
            cards.show(pages, reading ? "docs" : "controls");
            help.setText(reading ? "Back to controls    F1" : "Docs    F1");
            if (reading) docs.content.requestFocusInWindow();
            else preview.requestFocusInWindow();
        });
        tools.add(help, BorderLayout.NORTH);
        tools.add(pages);
        add(tools, BorderLayout.EAST);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("F1"), "docs");
        getActionMap().put("docs", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { help.doClick(0); }
        });
        bind(docs.content, "ESCAPE", () -> help.doClick(0));
        bind(docs.copy, "ESCAPE", () -> help.doClick(0));
        bind(help, "ESCAPE", () -> { if (help.isSelected()) help.doClick(0); });
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ctrl R"), "reset");
        getActionMap().put("reset", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                resetPreview();
                preview.requestFocusInWindow();
            }
        });
        bind(search, "ctrl R", this::resetPreview);
        bind(preview, "ctrl R", this::resetPreview);
        bind(reset, "ctrl R", this::resetPreview);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        search.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { refresh(); }
            @Override public void focusLost(FocusEvent e) { refresh(); }
        });
        bind(search, "DOWN", () -> move(1));
        bind(search, "UP", () -> move(-1));
        bind(search, "ESCAPE", () -> search.setText(""));
        bind(search, "ENTER", () -> {
            if (!matches.isEmpty()) open(matches.get(cursor));
        });
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("F8"), "inspect");
        getActionMap().put("inspect", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                if (help.isSelected()) help.doClick(0);
                inspector.inspect.doClick(0);
            }
        });
        Runnable controls = () -> {
            if (help.isSelected()) help.doClick(0);
            inspector.focusEditor();
        };
        bind(preview, "F7", controls);
        bind(search, "F7", controls);
        inspector.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("F7"), "preview");
        inspector.getActionMap().put("preview", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { preview.requestFocusInWindow(); }
        });
        bind(search, "F6", preview::requestFocusInWindow);
        bind(preview, "F6", search::requestFocusInWindow);
        filter();
    }

    private JLabel label(String text, int color, int size) {
        var label = new JLabel(text);
        label.setForeground(new Color(color));
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private static void bind(JComponent component, String key, Runnable action) {
        component.getInputMap().put(KeyStroke.getKeyStroke(key), key);
        component.getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { action.run(); }
        });
    }

    private void resetPreview() {
        preview.select(active);
        inspector.attach();
    }

    Story.Entry activeEntry() { return active; }

    private void filter() {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        matches = Arrays.stream(Story.Entry.values())
                .filter(e -> (e.title + " " + e.group + " " + e.id).toLowerCase(Locale.ROOT).contains(query))
                .toList();
        cursor = Math.max(0, matches.indexOf(active));
        refresh();
    }

    private void move(int delta) {
        if (matches.isEmpty()) return;
        cursor = Math.floorMod(cursor + delta, matches.size());
        refresh();
    }

    private void open(Story.Entry entry) {
        active = entry;
        cursor = matches.indexOf(entry);
        preview.select(entry);
        if (help.isSelected()) docs.showEntry(entry);
        inspector.attach();
        preview.requestFocusInWindow();
        refresh();
    }

    private void refresh() {
        boolean focused = search.hasFocus();
        search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                new Color(focused ? theme.accent() : theme.border())), BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        rows.removeAll();
        String group = "";
        for (var entry : matches) {
            if (!group.equals(entry.group)) {
                group = entry.group;
                rows.add(Box.createVerticalStrut(14));
                rows.add(label(group.toUpperCase(Locale.ROOT), theme.muted(), 11));
                rows.add(Box.createVerticalStrut(4));
            }
            boolean highlight = focused && entry == matches.get(cursor);
            var row = label((entry == active ? "◆  " : "    ") + entry.title,
                    entry == active ? theme.accent() : theme.text(), 14);
            row.setOpaque(true);
            row.setBackground(new Color(entry == active ? theme.surface() : theme.panel()));
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                    highlight ? new Color(theme.accent()) : row.getBackground()), BorderFactory.createEmptyBorder(0,8,0,0)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            row.setPreferredSize(new Dimension(200, 32));
            row.setMinimumSize(new Dimension(0, 32));
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) open(entry);
                }
            });
            rows.add(row);
            if (highlight || (!focused && entry == active)) SwingUtilities.invokeLater(() -> {
                if (row.getParent() == rows) rows.scrollRectToVisible(row.getBounds());
            });
        }
        if (matches.isEmpty()) {
            rows.add(Box.createVerticalStrut(20));
            rows.add(label("No matches · Esc to clear", theme.muted(), 13));
        }
        rows.revalidate();
        rows.repaint();
    }
}

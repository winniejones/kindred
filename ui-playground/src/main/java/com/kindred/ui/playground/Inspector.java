package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

final class Inspector extends JPanel {
    private final Playground preview;
    private final KindredTheme theme;
    private final JPanel fields = new JPanel();
    private final List<Runnable> readers = new ArrayList<>();
    private JComponent firstEditor;
    final DefaultListModel<String> events = new DefaultListModel<>();
    final JToggleButton inspect = new JToggleButton("Accessibility    F8");
    final JButton clear = new JButton("Clear");
    private StoryControls controls;
    private boolean syncing;
    private int sequence;

    Inspector(KindredTheme theme, Playground preview) {
        super(new BorderLayout(0, 20));
        this.theme = theme;
        this.preview = preview;
        setPreferredSize(new Dimension(252, 480));
        setBackground(new Color(theme.panel()));
        setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        add(fields, BorderLayout.NORTH);

        var log = new JPanel(new BorderLayout(0, 12));
        log.setOpaque(false);
        var heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(label("ACTIONS", theme.accent()));
        clear.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        clear.setForeground(new Color(theme.text()));
        clear.setBackground(new Color(theme.surface()));
        clear.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        clear.addActionListener(e -> clearEvents());
        heading.add(clear, BorderLayout.EAST);
        log.add(heading, BorderLayout.NORTH);
        var list = new JList<>(events);
        list.setBackground(new Color(theme.pressed()));
        list.setForeground(new Color(theme.text()));
        list.setFixedCellHeight(26);
        list.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        list.getAccessibleContext().setAccessibleName("Preview actions, newest first");
        var scroll = new JScrollPane(list);
        scroll.setBorder(null);
        log.add(scroll);
        var cards = new CardLayout();
        var body = new JPanel(cards);
        body.setOpaque(false);
        var accessibility = new AccessibilityPanel(theme);
        body.add(log, "actions");
        body.add(accessibility, "inspection");
        add(body);
        inspect.setForeground(new Color(theme.text()));
        inspect.setBackground(new Color(theme.surface()));
        inspect.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
        inspect.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                new Color(theme.border())), BorderFactory.createEmptyBorder(8, 4, 8, 4)));
        inspect.addActionListener(event -> {
            boolean on = inspect.isSelected();
            cards.show(body, on ? "inspection" : "actions");
            inspect.setText(on ? "Show actions    F8" : "Accessibility    F8");
            preview.inspect(on ? accessibility : null);
        });
        add(inspect, BorderLayout.SOUTH);
        attach();
    }

    private JLabel label(String text, int color) {
        var label = new JLabel(text);
        label.setForeground(new Color(color));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void clearEvents() {
        sequence = 0;
        events.clear();
        clear.setEnabled(false);
    }

    void attach() {
        if (controls != null) controls.listen(ignored -> {});
        controls = preview.currentStory().controls();
        clearEvents();
        firstEditor = null;
        fields.removeAll();
        readers.clear();
        fields.add(label("CONTROLS", theme.accent()));
        for (var field : controls.fields()) {
            fields.add(Box.createVerticalStrut(16));
            switch (field) {
                case StoryControls.Text text -> addText(text);
                case StoryControls.Flag flag -> addFlag(flag);
                case StoryControls.Number number -> addNumber(number);
            }
        }
        if (controls.fields().isEmpty()) {
            fields.add(Box.createVerticalStrut(12));
            fields.add(label("No editable properties", theme.muted()));
        }
        controls.listen(message -> {
            syncing = true;
            try {
                readers.forEach(Runnable::run);
            } finally {
                syncing = false;
            }
            if (events.size() == 100) events.remove(99);
            events.add(0, "%03d   %s".formatted(++sequence, message));
            clear.setEnabled(true);
        });
        revalidate();
        repaint();
    }

    private void addEditor(JComponent editor) {
        if (firstEditor == null) firstEditor = editor;
        fields.add(editor);
    }

    void focusEditor() {
        if (firstEditor != null) firstEditor.requestFocusInWindow();
        else if (clear.isEnabled()) clear.requestFocusInWindow();
    }

    private void update() {
        preview.doLayout();
        preview.repaint();
    }

    private void addText(StoryControls.Text field) {
        var editor = new JTextField(field.read().get());
        editor.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        editor.setPreferredSize(new Dimension(200, 32));
        editor.setAlignmentX(LEFT_ALIGNMENT);
        editor.setBackground(new Color(theme.pressed()));
        editor.setForeground(new Color(theme.text()));
        editor.setCaretColor(editor.getForeground());
        var caption = label(field.name(), theme.muted());
        caption.setLabelFor(editor);
        fields.add(caption);
        fields.add(Box.createVerticalStrut(6));
        addEditor(editor);
        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apply(); }
            public void removeUpdate(DocumentEvent e) { apply(); }
            public void changedUpdate(DocumentEvent e) { apply(); }
            private void apply() {
                field.write().accept(editor.getText());
                update();
            }
        });
    }

    private void addFlag(StoryControls.Flag field) {
        var toggle = new JCheckBox(field.name(), field.read().getAsBoolean());
        toggle.setOpaque(false);
        toggle.setForeground(new Color(theme.text()));
        toggle.setAlignmentX(LEFT_ALIGNMENT);
        toggle.addActionListener(e -> {
            field.write().accept(toggle.isSelected());
            update();
        });
        readers.add(() -> toggle.setSelected(field.read().getAsBoolean()));
        addEditor(toggle);
    }

    private void addNumber(StoryControls.Number field) {
        var slider = new JSlider(0, field.maximum(), field.read().getAsInt());
        slider.setOpaque(false);
        slider.setAlignmentX(LEFT_ALIGNMENT);
        var caption = label(field.name() + "   " + slider.getValue(), theme.text());
        caption.setLabelFor(slider);
        slider.addChangeListener(e -> {
            caption.setText(field.name() + "   " + slider.getValue());
            if (!syncing) {
                field.write().accept(slider.getValue());
                update();
            }
        });
        readers.add(() -> slider.setValue(field.read().getAsInt()));
        fields.add(caption);
        addEditor(slider);
    }
}

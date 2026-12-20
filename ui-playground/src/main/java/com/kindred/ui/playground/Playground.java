package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public final class Playground extends JPanel {
    private KindredTheme theme;
    private Viewport.Preset preset = Viewport.Preset.AUTO;
    private Viewport viewport = preset.fit(0, 0);

    void theme(KindredTheme next) {
        theme = next;
        refresh();
    }

    void viewport(Viewport.Preset next) {
        preset = next;
        arrangePreview();
        refresh();
    }

    private void arrangePreview() {
        viewport = preset.fit(getWidth(), getHeight() - 32);
        story.arrange(viewport.width(), viewport.height());
    }

    private AccessibilityPanel inspection;

    void inspect(AccessibilityPanel panel) {
        inspection = panel;
        refresh();
    }

    private UiInspection snapshot() {
        return stage.inspect(new Bounds(0, 0, viewport.width(), viewport.height()));
    }

    private void refresh() {
        if (inspection != null) inspection.showSnapshot(snapshot());
        repaint();
    }

    private Story story;
    private Story.Entry entry;
    private UiStage stage;

    Story currentStory() { return story; }

    void select(Story.Entry next) {
        if (stage != null) stage.suspend();
        entry = next;
        story = next.factory.create(() -> theme, text -> getFontMetrics(getFont()).stringWidth(text));
        stage = story.stage();
        arrangePreview();
        if (hasFocus()) stage.resume();
        refresh();
    }

    Playground(KindredTheme theme, Story.Entry initial) {
        this.theme = theme;
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setPreferredSize(new Dimension(560, 420));
        setBackground(new Color(0x0b1115));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        select(initial);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { stage.resume(); refresh(); }
            @Override public void focusLost(FocusEvent e) { stage.suspend(); refresh(); }
        });
        var pointer = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                stage.pointerMove(viewport.logicalX(e.getX()), viewport.logicalY(e.getY()));
                refresh();
            }
            @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
            @Override public void mouseExited(MouseEvent e) { stage.pointerMove(-1, -1); refresh(); }

            @Override public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                requestFocusInWindow();
                stage.pointerDown(viewport.logicalX(e.getX()), viewport.logicalY(e.getY()));
                refresh();
            }

            @Override public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) stage.pointerUp(viewport.logicalX(e.getX()), viewport.logicalY(e.getY()));
                refresh();
            }
        };
        addMouseListener(pointer);
        addMouseMotionListener(pointer);
        addMouseWheelListener(e -> {
            int pixels = (int) Math.round(e.getPreciseWheelRotation() * 48);
            if (stage.wheel(viewport.logicalX(e.getX()), viewport.logicalY(e.getY()), pixels)) {
                e.consume();
                refresh();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { route(e, true); }
            @Override public void keyReleased(KeyEvent e) { route(e, false); }

            private void route(KeyEvent e, boolean down) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ESCAPE -> { if (down && stage.closeModal()) story.controls().emit("Dismissed · Escape"); }
                    case KeyEvent.VK_TAB -> { if (down) stage.traverse(e.isShiftDown()); }
                    case KeyEvent.VK_SPACE -> stage.key(ButtonBase.Key.SPACE, down);
                    case KeyEvent.VK_ENTER -> stage.key(ButtonBase.Key.ENTER, down);
                    default -> { return; }
                }
                e.consume();
                refresh();
            }
        });
    }

    @Override public void doLayout() {
        super.doLayout();
        arrangePreview();
        if (inspection != null) inspection.showSnapshot(snapshot());
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var copy = (Graphics2D) g.create();
        try {
            copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            var renderer = new Java2dRenderer(copy);
            var canvas = (Graphics2D) copy.create();
            try {
                canvas.translate(viewport.x(), viewport.y());
                canvas.scale(viewport.scale(), viewport.scale());
                canvas.clipRect(0, 0, viewport.width(), viewport.height());
                canvas.setColor(new Color(theme.pressed()));
                canvas.fillRect(0, 0, viewport.width(), viewport.height());
                stage.paint(new Java2dRenderer(canvas));
                if (inspection != null) AccessibilityPanel.overlay(canvas, snapshot(), viewport.scale());
            } finally {
                canvas.dispose();
            }
            renderer.centeredText(new Bounds(0, getHeight() - 32, getWidth(), 32),
                    entry.title + "     ·     F6  Catalog     ·     F7  Controls", theme.muted());
        } finally {
            copy.dispose();
        }
    }

    public static void main(String[] args) {
        var theme = List.of(args).contains("--dusk") ? KindredTheme.DUSK : KindredTheme.FOREST;
        var initial = List.of(args).stream().filter(arg -> arg.startsWith("--story="))
                .map(arg -> Story.Entry.find(arg.substring("--story=".length())))
                .findFirst().orElse(Story.Entry.SKILLS);
        SwingUtilities.invokeLater(() -> {
            var frame = new JFrame("Kindred UI Playground");
            var view = new Catalog(theme, initial);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            view.preview.requestFocusInWindow();
        });
    }
}

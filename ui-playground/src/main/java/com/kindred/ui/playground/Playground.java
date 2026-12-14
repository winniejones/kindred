package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public final class Playground extends JPanel {
    private final KindredTheme theme;
    private Story story;
    private Story.Entry entry;
    private UiStage stage;

    private void select(Story.Entry next) {
        if (stage != null) stage.suspend();
        entry = next;
        story = next.factory.create(theme, text -> getFontMetrics(getFont()).stringWidth(text));
        stage = story.stage();
        story.arrange(getWidth(), getHeight() - 32);
        if (hasFocus()) stage.resume();
        repaint();
    }

    private Playground(KindredTheme theme, Story.Entry initial) {
        this.theme = theme;
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setPreferredSize(new Dimension(560, 420));
        setBackground(new Color(theme.pressed()));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        select(initial);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { stage.resume(); repaint(); }
            @Override public void focusLost(FocusEvent e) { stage.suspend(); repaint(); }
        });
        var pointer = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                stage.pointerMove(e.getX(), e.getY());
                repaint();
            }
            @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
            @Override public void mouseExited(MouseEvent e) { stage.pointerMove(-1, -1); repaint(); }

            @Override public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                requestFocusInWindow();
                stage.pointerDown(e.getX(), e.getY());
                repaint();
            }

            @Override public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) stage.pointerUp(e.getX(), e.getY());
                repaint();
            }
        };
        addMouseListener(pointer);
        addMouseMotionListener(pointer);
        addMouseWheelListener(e -> {
            int pixels = (int) Math.round(e.getPreciseWheelRotation() * 48);
            if (stage.wheel(e.getX(), e.getY(), pixels)) {
                e.consume();
                repaint();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { route(e, true); }
            @Override public void keyReleased(KeyEvent e) { route(e, false); }

            private void route(KeyEvent e, boolean down) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_F6 -> {
                        if (!down) {
                            var entries = Story.Entry.values();
                            select(entries[(entry.ordinal() + 1) % entries.length]);
                        }
                    }
                    case KeyEvent.VK_ESCAPE -> { if (down) stage.closeModal(); }
                    case KeyEvent.VK_TAB -> { if (down) stage.traverse(e.isShiftDown()); }
                    case KeyEvent.VK_SPACE -> stage.key(ButtonBase.Key.SPACE, down);
                    case KeyEvent.VK_ENTER -> stage.key(ButtonBase.Key.ENTER, down);
                    default -> { return; }
                }
                e.consume();
                repaint();
            }
        });
    }

    @Override public void doLayout() {
        super.doLayout();
        story.arrange(getWidth(), getHeight() - 32);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var copy = (Graphics2D) g.create();
        try {
            copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            var renderer = new Java2dRenderer(copy);
            stage.paint(renderer);
            renderer.centeredText(new Bounds(0, getHeight() - 44, getWidth(), 32),
                    entry.title + "     ·     F6  Next example", theme.muted());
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
            var view = new Playground(theme, initial);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            view.requestFocusInWindow();
        });
    }
}

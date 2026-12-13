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
    private final KindredProgressBar tracking;
    private final KindredButton train;
    private final KindredButton reset;
    private final UiNode window;
    private final UiStage stage;
    private int points;

    private void confirmReset() {
        KindredDialog.confirm(stage, theme, "Reset progress?",
                "Tracking will return to zero.", "Reset", () -> updatePoints(0));
    }

    private void updatePoints(int value) {
        points = value;
        tracking.setValue(value);
        boolean advance = (train.control().focused() && value >= 40)
                || (reset.control().focused() && value == 0);
        train.control().setEnabled(value < 40);
        reset.control().setEnabled(value > 0);
        if (advance) stage.traverse(false);
    }

    private Playground(KindredTheme theme) {
        this.theme = theme;
        tracking = new KindredProgressBar(theme, "Tracking", 40);
        train = new KindredButton(theme, "Practice  +5", () -> updatePoints(points + 5));
        reset = new KindredButton(theme, "Reset progress", this::confirmReset);
        window = new KindredWindow(theme, "K I N D R E D    /    S K I L L S",
                new UiColumn(theme.gap(), List.of(
                        tracking,
                        new KindredCheckbox(theme, "Show percentage", false, tracking::setPercentage),
                        new UiSpacer(2),
                        new UiRow(theme.gap(), List.of(train, reset)))),
                new UiText("Tab / Shift+Tab     ·     Space / Enter     ·     Esc", theme.muted(), 32));
        stage = new UiStage(window);

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setPreferredSize(new Dimension(560, 420));
        setBackground(new Color(theme.pressed()));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        updatePoints(15);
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
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { route(e, true); }
            @Override public void keyReleased(KeyEvent e) { route(e, false); }

            private void route(KeyEvent e, boolean down) {
                switch (e.getKeyCode()) {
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
        int width = Math.min(460, Math.max(0, getWidth() - 48));
        stage.arrange((getWidth() - width) / 2, (getHeight() - window.height()) / 2, width);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var copy = (Graphics2D) g.create();
        try {
            copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            stage.paint(new Java2dRenderer(copy));
        } finally {
            copy.dispose();
        }
    }

    public static void main(String[] args) {
        var theme = List.of(args).contains("--dusk") ? KindredTheme.DUSK : KindredTheme.FOREST;
        SwingUtilities.invokeLater(() -> {
            var frame = new JFrame("Kindred UI Playground");
            var view = new Playground(theme);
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

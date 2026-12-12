package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public final class Playground extends JPanel {
    private int points;
    private final KindredProgressBar tracking = new KindredProgressBar("Tracking", 40);
    private final KindredButton train = new KindredButton("Practice  +5", () -> updatePoints(points + 5));
    private final KindredButton reset = new KindredButton("Reset progress", () -> updatePoints(0));
    private final UiColumn column = new UiColumn(12, List.of(
            new UiText("K I N D R E D    /    S K I L L S", 0xffeac887, 54),
            tracking,
            new KindredCheckbox("Show percentage", false, tracking::setPercentage),
            train, reset,
            new UiText("Tab / Shift+Tab     ·     Space / Enter", 0xffb7c9c0, 40)
    ));
    private final UiStage stage = new UiStage(column);


    private void updatePoints(int value) {
        points = value;
        tracking.setValue(value);
        boolean advance = (train.control().focused() && value >= 40)
                || (reset.control().focused() && value == 0);
        train.control().setEnabled(value < 40);
        reset.control().setEnabled(value > 0);
        if (advance) stage.traverse(false);
    }

    private Playground() {
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setPreferredSize(new Dimension(560, 420));
        setBackground(new Color(0x142320));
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
        int width = Math.min(360, Math.max(0, getWidth() - 48));
        stage.arrange((getWidth() - width) / 2, (getHeight() - column.height()) / 2, width);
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
        SwingUtilities.invokeLater(() -> {
            var frame = new JFrame("Kindred UI Playground");
            var view = new Playground();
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

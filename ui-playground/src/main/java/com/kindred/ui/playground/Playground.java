package com.kindred.ui.playground;

import com.kindred.ui.Bounds;
import com.kindred.ui.ButtonBase.Key;
import com.kindred.ui.design.KindredButton;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public final class Playground extends JPanel {
    private boolean open;
    private final KindredButton skills = new KindredButton("Skills", () -> open = !open);

    private Bounds buttonBounds() {
        return new Bounds((getWidth() - 180) / 2, 94, 180, 44);
    }

    private Playground() {
        setFocusable(true);
        setPreferredSize(new Dimension(560, 320));
        setBackground(new Color(0x142320));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        var button = skills.control();
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { button.focus(true); repaint(); }
            @Override public void focusLost(FocusEvent e) { button.focus(false); repaint(); }
        });
        var pointer = new MouseAdapter() {
            private boolean inside(MouseEvent e) {
                return buttonBounds().contains(e.getX(), e.getY());
            }

            @Override public void mouseMoved(MouseEvent e) { button.pointerMove(inside(e)); repaint(); }
            @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
            @Override public void mouseExited(MouseEvent e) { button.pointerMove(false); repaint(); }

            @Override public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e) || !inside(e)) return;
                requestFocusInWindow();
                button.pointerDown(true);
                repaint();
            }

            @Override public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) button.pointerUp(inside(e));
                repaint();
            }
        };
        addMouseListener(pointer);
        addMouseMotionListener(pointer);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_SPACE -> button.keyDown(Key.SPACE);
                    case KeyEvent.VK_ENTER -> button.keyDown(Key.ENTER);
                    case KeyEvent.VK_ESCAPE -> open = false;
                }
                repaint();
            }

            @Override public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) button.keyUp(Key.SPACE);
                if (e.getKeyCode() == KeyEvent.VK_ENTER) button.keyUp(Key.ENTER);
                repaint();
            }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var copy = (Graphics2D) g.create();
        try {
            copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            var renderer = new Java2dRenderer(copy);
            renderer.centeredText(new Bounds(0, 28, getWidth(), 40), "KINDRED   /   BUTTON", 0xffeac887);
            skills.paint(renderer, buttonBounds());
            if (open) {
                var panel = new Bounds((getWidth() - 300) / 2, 162, 300, 58);
                renderer.fill(panel, 0xff253b36);
                renderer.centeredText(panel, "Tracking  4     •     Fishing  2", 0xfff2e7d0);
            }
            renderer.centeredText(new Bounds(0, 246, getWidth(), 36),
                    "Click, Space or Enter to toggle   ·   Esc to close", 0xffb7c9c0);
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

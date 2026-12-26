package com.kindred;

import com.kindred.engine.input.InputState;
import com.kindred.engine.input.Keyboard;
import com.kindred.ui.Bounds;
import com.kindred.ui.ButtonBase;
import com.kindred.ui.UiStage;
import java.awt.Component;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

final class GameInput extends MouseAdapter implements KeyListener, FocusListener {
    interface Host {
        boolean chatting();
        void chatFocus(boolean focused);
        void type(KeyEvent event);
        void worldPress(int code);
        void updatePanels();
    }

    private enum Owner { WORLD, CHAT, LEGACY, PANEL, BLOCKED }

    private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();
    private final Map<Integer, Owner> held = new HashMap<>();
    private final Component canvas;
    private final Host host;
    private final Keyboard keyboard;
    private final InputState legacy;
    private final int width;
    private final int height;
    private UiStage panel;
    private Bounds bounds;
    private Owner pointer;
    private enum Mode { PANEL, POPUP, SIDEBAR }
    private Mode mode = Mode.PANEL;
    private boolean sidebarFocused;
    private boolean focused = true;

    GameInput(Component canvas, int width, int height, Keyboard keyboard, InputState legacy, Host host) {
        this.canvas = canvas;
        this.width = width;
        this.height = height;
        this.keyboard = keyboard;
        this.legacy = legacy;
        this.host = host;
        canvas.addKeyListener(this);
        canvas.addFocusListener(this);
        canvas.addMouseListener(this);
        canvas.addMouseMotionListener(this);
        canvas.addMouseWheelListener(this);
    }

    GameViewport viewport() {
        return new GameViewport(width, height, canvas.getWidth(), canvas.getHeight());
    }

    void drain() {
        for (Runnable event; (event = pending.poll()) != null;) event.run();
    }

    void dismiss() {
        cancel();
        panel = null;
        mode = Mode.PANEL;
    }

    void showPopup(UiStage stage, Bounds area) {
        show(stage, area);
        mode = Mode.POPUP;
    }

    void dock(UiStage stage, Bounds area) {
        cancel();
        panel = stage;
        mode = Mode.SIDEBAR;
        sidebarFocused = false;
        bounds = area;
        panel.arrange(new Bounds(0, 0, width, height));
    }

    private void focusSidebar(boolean value) {
        if (sidebarFocused == value) return;
        cancel();
        sidebarFocused = value;
        if (value) {
            host.chatFocus(false);
            panel.resume();
        }
    }

    void show(UiStage stage, Bounds area) {
        mode = Mode.PANEL;
        cancel();
        host.chatFocus(false);
        panel = stage;
        arrangePanel(area);
        if (focused) panel.resume();
    }

    void arrangePanel(Bounds area) {
        bounds = area;
        panel.arrange(area);
    }

    UiStage panel() { return panel; }

    private void cancel() {
        keyboard.clear();
        held.replaceAll((key, owner) -> Owner.BLOCKED);
        if (panel != null) panel.suspend();
        pointer = null;
        legacy.updateMousePosition(-1, -1);
        if (legacy.isButtonDown(InputState.MOUSE_LEFT)) {
            legacy.setButtonUp(InputState.MOUSE_LEFT);
            flushPanels();
        }
    }

    private void flushPanels() {
        host.updatePanels();
        legacy.clearFrameEvents();
        if (host.chatting()) keyboard.clear();
    }

    private void key(KeyEvent event) {
        int code = event.getKeyCode();
        if (event.getID() == KeyEvent.KEY_RELEASED) {
            var owner = held.remove(code);
            if (owner == Owner.WORLD) keyboard.keyReleased(event);
            if (owner == Owner.PANEL && panel != null) activate(code, false);
            return;
        }
        if (!focused) return;
        var previous = held.putIfAbsent(code, Owner.BLOCKED);
        if (previous != null) {
            if (previous == Owner.CHAT && host.chatting() && code != KeyEvent.VK_ENTER) host.type(event);
            return;
        }
        if (mode == Mode.SIDEBAR && code == KeyEvent.VK_F6 && !panel.hasModal()) {
            focusSidebar(!sidebarFocused);
            return;
        }
        if (panel != null && (mode != Mode.SIDEBAR || sidebarFocused)) {
            if (code == KeyEvent.VK_ESCAPE) {
                if (!panel.closeModal()) {
                    if (mode == Mode.SIDEBAR) focusSidebar(false);
                    else dismiss();
                }
            } else if (code == KeyEvent.VK_TAB) {
                panel.traverse(event.isShiftDown());
            } else {
                held.put(code, Owner.PANEL);
                activate(code, true);
            }
        } else if (code == KeyEvent.VK_ENTER && event.isControlDown()) {
            cancel();
            host.chatFocus(!host.chatting());
        } else if (host.chatting()) {
            held.put(code, Owner.CHAT);
            host.type(event);
        } else {
            held.put(code, Owner.WORLD);
            host.worldPress(code);
            keyboard.keyPressed(event);
        }
    }

    private void activate(int code, boolean down) {
        if (code == KeyEvent.VK_ENTER) panel.key(ButtonBase.Key.ENTER, down);
        if (code == KeyEvent.VK_SPACE) panel.key(ButtonBase.Key.SPACE, down);
    }

    private void enqueueKey(KeyEvent event) {
        int id = event.getID(), code = event.getKeyCode(), modifiers = event.getModifiersEx();
        char character = event.getKeyChar();
        long when = event.getWhen();
        pending.add(() -> key(new KeyEvent(canvas, id, when, modifiers, code, character)));
    }

    private void enqueuePointer(MouseEvent event, int wheel) {
        var view = viewport();
        int x = view.logicalX(event.getX()), y = view.logicalY(event.getY());
        int id = event.getID();
        pending.add(() -> routePointer(id, x, y, wheel));
    }

    private void routePointer(int id, int x, int y, int wheel) {
        if (!focused) return;
        boolean over = panel != null && (bounds.contains(x, y)
                || (mode == Mode.SIDEBAR && panel.hasModal()));
        boolean blocked = panel != null && (over || panel.hasModal());
        if (id == MouseEvent.MOUSE_WHEEL) {
            if (over) panel.wheel(x, y, wheel);
            return;
        }
        if (panel != null) panel.pointerMove(over ? x : -1, over ? y : -1);
        legacy.updateMousePosition(blocked || pointer == Owner.PANEL ? -1 : x,
                blocked || pointer == Owner.PANEL ? -1 : y);
        if (id == MouseEvent.MOUSE_PRESSED) {
            if (blocked) {
                if (mode == Mode.SIDEBAR) focusSidebar(true);
                pointer = Owner.PANEL;
                if (over) panel.pointerDown(x, y);
            } else {
                if (mode == Mode.SIDEBAR) {
                    focusSidebar(false);
                    legacy.updateMousePosition(x, y);
                } else if (panel != null) {
                    boolean consume = mode == Mode.POPUP;
                    dismiss();
                    if (consume) return;
                    legacy.updateMousePosition(x, y);
                }
                pointer = Owner.LEGACY;
                flushPanels();
                legacy.setButtonDown(InputState.MOUSE_LEFT);
                flushPanels();
            }
        } else if (id == MouseEvent.MOUSE_RELEASED) {
            var source = pointer;
            pointer = null;
            if (source == Owner.PANEL && panel != null) panel.pointerUp(x, y);
            if (source == Owner.LEGACY) {
                legacy.setButtonUp(InputState.MOUSE_LEFT);
                flushPanels();
            }
        }
    }

    @Override public void keyPressed(KeyEvent e) { enqueueKey(e); }
    @Override public void keyReleased(KeyEvent e) { enqueueKey(e); }
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void mousePressed(MouseEvent e) { if (e.getButton() == MouseEvent.BUTTON1) enqueuePointer(e, 0); }
    @Override public void mouseReleased(MouseEvent e) { if (e.getButton() == MouseEvent.BUTTON1) enqueuePointer(e, 0); }
    @Override public void mouseMoved(MouseEvent e) { enqueuePointer(e, 0); }
    @Override public void mouseDragged(MouseEvent e) { enqueuePointer(e, 0); }
    @Override public void mouseEntered(MouseEvent e) { enqueuePointer(e, 0); }
    @Override public void mouseExited(MouseEvent e) { pending.add(() -> routePointer(MouseEvent.MOUSE_EXITED, -1, -1, 0)); }
    @Override public void mouseWheelMoved(MouseWheelEvent e) {
        enqueuePointer(e, (int) Math.round(e.getPreciseWheelRotation() * 48));
    }

    @Override public void focusLost(FocusEvent e) {
        pending.add(() -> {
            focused = false;
            cancel();
            held.clear();
        });
    }

    @Override public void focusGained(FocusEvent e) {
        pending.add(() -> {
            focused = true;
            if (panel != null && (mode != Mode.SIDEBAR || sidebarFocused)) panel.resume();
        });
    }
}

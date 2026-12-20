package com.kindred.ui;

import java.util.Objects;

/** One retained control. The host routes primary pointer and keyboard events. */
public final class ButtonBase {
    public enum Key { ENTER, SPACE }

    private final Runnable action;
    private boolean enabled = true;
    private boolean focused;
    private boolean hovered;
    private boolean captured;
    private Key held;

    public ButtonBase(Runnable action) {
        this.action = Objects.requireNonNull(action);
    }

    public boolean enabled() { return enabled; }
    public boolean focused() { return focused; }
    public boolean hovered() { return hovered; }
    public boolean pressed() { return held != null || (captured && hovered); }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            focus(false);
            hovered = false;
        }
    }

    public void focus(boolean value) {
        focused = enabled && value;
        if (!focused) {
            captured = false;
            held = null;
        }
    }

    public void pointerMove(boolean inside) {
        hovered = enabled && inside;
    }

    public void pointerDown(boolean inside) {
        pointerMove(inside);
        if (hovered && held == null) {
            focus(true);
            captured = true;
        }
    }

    public void pointerUp(boolean inside) {
        pointerMove(inside);
        boolean activate = captured && hovered;
        captured = false;
        if (activate) action.run();
    }

    public void keyDown(Key key) {
        if (focused && !captured && held == null) held = Objects.requireNonNull(key);
    }

    public void keyUp(Key key) {
        if (held != null && held == key) {
            held = null;
            action.run();
        }
    }
}

package com.kindred.ui;

/** Keeps the restoration target while a scope is suspended. */
public final class FocusManager {
    private ButtonBase focused;

    public void focus(ButtonBase next) {
        if (focused != null && focused != next) focused.focus(false);
        focused = next;
        if (next != null) next.focus(true);
    }

    public void traverse(FocusScope scope, boolean backwards) {
        focus(scope.next(focused, backwards));
    }

    public void resume(FocusScope scope) {
        if (focused != null && focused.enabled() && scope.controls().contains(focused)) focus(focused);
        else traverse(scope, false);
    }

    boolean hasFocusedControl() {
        return focused != null && focused.focused();
    }

    public void suspend() {
        if (focused != null) focused.focus(false);
    }

    public void key(ButtonBase.Key key, boolean down) {
        if (focused == null) return;
        if (down) focused.keyDown(key);
        else focused.keyUp(key);
    }
}

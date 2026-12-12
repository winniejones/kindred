package com.kindred.ui;

import java.util.ArrayList;
import java.util.List;

/** Single-column stage. Layout, hit testing and Tab order share the same rows. */
public final class UiStage {
    private final UiColumn column;
    private final List<Bounds> rows = new ArrayList<>();
    private final List<ButtonBase> controls;
    private ButtonBase focused;
    private ButtonBase captured;

    public UiStage(UiColumn column) {
        this.column = column;
        controls = column.children().stream().flatMap(n -> n.activation().stream()).toList();
    }

    public void arrange(int x, int y, int width) {
        rows.clear();
        for (UiNode child : column.children()) {
            rows.add(new Bounds(x, y, width, child.height()));
            y += child.height() + column.gap();
        }
    }

    public void paint(UiRenderer renderer) {
        for (int i = 0; i < rows.size(); i++) {
            column.children().get(i).paint(renderer, rows.get(i));
        }
    }

    private ButtonBase hit(int x, int y) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).contains(x, y)) {
                return column.children().get(i).activation().filter(ButtonBase::enabled).orElse(null);
            }
        }
        return null;
    }

    private void focus(ButtonBase next) {
        if (focused != null && focused != next) {
            focused.focus(false);
            captured = null;
        }
        focused = next;
        if (next != null) next.focus(true);
    }

    public void traverse(boolean backwards) {
        int count = controls.size();
        int start = focused == null && backwards ? 0 : controls.indexOf(focused);
        for (int i = 1; i <= count; i++) {
            var next = controls.get(Math.floorMod(start + (backwards ? -i : i), count));
            if (next.enabled()) {
                focus(next);
                return;
            }
        }
        focus(null);
    }

    public void resume() {
        if (focused != null && focused.enabled()) focus(focused);
        else traverse(false);
    }

    public void suspend() {
        if (focused != null) focused.focus(false);
        captured = null;
        controls.forEach(c -> c.pointerMove(false));
    }

    public void pointerMove(int x, int y) {
        var target = hit(x, y);
        controls.forEach(c -> c.pointerMove(c == target));
    }

    public void pointerDown(int x, int y) {
        pointerMove(x, y);
        var target = hit(x, y);
        if (target == null) return;
        focus(target);
        captured = target;
        captured.pointerDown(true);
    }

    public void pointerUp(int x, int y) {
        var source = captured;
        captured = null;
        if (source != null) source.pointerUp(source == hit(x, y));
        pointerMove(x, y);
    }

    public void key(ButtonBase.Key key, boolean down) {
        if (focused == null) return;
        if (down) focused.keyDown(key);
        else focused.keyUp(key);
    }
}

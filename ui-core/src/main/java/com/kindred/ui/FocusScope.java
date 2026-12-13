package com.kindred.ui;

import java.util.List;

/** Logical traversal order for one layer. */
public record FocusScope(List<ButtonBase> controls) {
    public FocusScope {
        controls = List.copyOf(controls);
    }

    ButtonBase next(ButtonBase current, boolean backwards) {
        int count = controls.size();
        int start = current == null ? (backwards ? 0 : -1) : controls.indexOf(current);
        for (int i = 1; i <= count; i++) {
            var next = controls.get(Math.floorMod(start + (backwards ? -i : i), count));
            if (next.enabled()) return next;
        }
        return null;
    }
}

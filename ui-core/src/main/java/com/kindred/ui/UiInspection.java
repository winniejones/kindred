package com.kindred.ui;

import java.util.List;

/** A read-only view of the current input layer in logical coordinates. */
public record UiInspection(int modalDepth, List<Item> items) {
    public UiInspection {
        items = List.copyOf(items);
    }

    public record Item(UiSemantics semantics, Bounds bounds, Bounds visible,
                       int tabOrder, boolean focused, boolean disabled) {
        public boolean offscreen() { return visible.width() == 0 || visible.height() == 0; }
        public boolean unnamed() {
            return semantics.name().isBlank() && semantics.role() != UiSemantics.Role.TEXT;
        }
    }
}

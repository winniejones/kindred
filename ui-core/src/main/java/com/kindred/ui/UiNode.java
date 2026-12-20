package com.kindred.ui;

import java.util.Optional;

/** Fixed intrinsic height, flexible width. Arrange emits paint and hit targets in order. */
public interface UiNode {
    int height();

    default UiSemantics semantics() { return UiSemantics.DECORATIVE; }

    default UiNode sized(UiSize policy) { return new UiSized(policy, this); }
    default UiSize size(boolean row) { return row ? UiSize.fill() : UiSize.wrap(); }
    default int preferredWidth(UiLayout layout) { return 0; }

    default Bounds measure(int availableWidth) {
        return new Bounds(0, 0, Math.max(0, availableWidth), height());
    }

    default void arrange(Bounds bounds, UiLayout place) {
        place.accept(this, bounds);
    }

    default void paint(UiRenderer renderer, Bounds bounds) {}
    default Optional<ButtonBase> activation() { return Optional.empty(); }
}

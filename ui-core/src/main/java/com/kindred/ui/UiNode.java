package com.kindred.ui;

import java.util.Optional;
import java.util.function.BiConsumer;

/** Fixed intrinsic height, flexible width. Arrange emits paint and hit targets in order. */
public interface UiNode {
    int height();

    default Bounds measure(int availableWidth) {
        return new Bounds(0, 0, Math.max(0, availableWidth), height());
    }

    default void arrange(Bounds bounds, BiConsumer<UiNode, Bounds> place) {
        place.accept(this, bounds);
    }

    default void paint(UiRenderer renderer, Bounds bounds) {}
    default Optional<ButtonBase> activation() { return Optional.empty(); }
}

package com.kindred.ui;

import java.util.function.BiConsumer;

/** Layout callback with host-provided font metrics. */
@FunctionalInterface
public interface UiLayout extends BiConsumer<UiNode, Bounds> {
    default int textWidth(String text) {
        throw new IllegalStateException("Supply text metrics to UiStage for wrap sizing");
    }

    default void viewport(UiScrollArea area, Bounds bounds, Runnable children) {
        throw new UnsupportedOperationException("Scroll layout requires viewport support");
    }
}

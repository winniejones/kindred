package com.kindred.ui;

/** Coordinates are logical pixels. Colors are packed ARGB. */
public interface UiRenderer {
    void fill(Bounds bounds, int argb);
    void centeredText(Bounds bounds, String text, int argb);

    default void modalBackdrop(Bounds bounds, int argb) {
        fill(bounds, argb);
    }

    default void ellipsizedText(Bounds bounds, String text, int argb) {
        centeredText(bounds, text, argb);
    }

    default void clipped(Bounds clip, Runnable paint) {
        throw new UnsupportedOperationException("Scroll rendering requires clipping support");
    }
}

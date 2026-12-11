package com.kindred.ui;

/** Coordinates are logical pixels. Colors are packed ARGB. */
public interface UiRenderer {
    void fill(Bounds bounds, int argb);
    void centeredText(Bounds bounds, String text, int argb);
}

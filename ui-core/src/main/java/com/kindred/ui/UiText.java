package com.kindred.ui;

import java.util.function.IntSupplier;

public record UiText(String text, IntSupplier paintColor, int height) implements UiNode {
    public UiText(String text, int color, int height) {
        this(text, () -> color, height);
    }

    public int color() { return paintColor.getAsInt(); }

    @Override public UiSemantics semantics() {
        return new UiSemantics(UiSemantics.Role.TEXT, text);
    }

    @Override public void paint(UiRenderer renderer, Bounds bounds) {
        renderer.centeredText(bounds, text, color());
    }
    @Override public int preferredWidth(UiLayout layout) { return layout.textWidth(text); }
}

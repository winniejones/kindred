package com.kindred.ui;

public record UiText(String text, int color, int height) implements UiNode {
    @Override public void paint(UiRenderer renderer, Bounds bounds) {
        renderer.centeredText(bounds, text, color);
    }
}

package com.kindred.ui;

public record UiBox(int padding, int background, UiNode content) implements UiNode {
    public UiBox {
        if (padding < 0) throw new IllegalArgumentException("Negative padding");
    }

    @Override public int height() { return content.height() + 2 * padding; }

    @Override public void arrange(Bounds b, UiLayout place) {
        place.accept(this, b);
        content.arrange(new Bounds(b.x() + padding, b.y() + padding,
                Math.max(0, b.width() - 2 * padding), Math.max(0, b.height() - 2 * padding)), place);
    }

    @Override public void paint(UiRenderer renderer, Bounds b) { renderer.fill(b, background); }
    @Override public int preferredWidth(UiLayout layout) { return 2 * padding + content.preferredWidth(layout); }
}

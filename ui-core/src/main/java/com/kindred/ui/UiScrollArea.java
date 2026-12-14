package com.kindred.ui;

import java.util.Objects;

/** Vertical viewport. The child retains its intrinsic height while the viewport resizes. */
public final class UiScrollArea implements UiNode {
    private final UiNode content;
    private final int height;
    private int offset;
    private int maximum;

    public UiScrollArea(int height, UiNode content) {
        if (height <= 0) throw new IllegalArgumentException("Expected positive height");
        this.height = height;
        this.content = Objects.requireNonNull(content);
    }

    public int offset() { return offset; }
    public int maximum() { return maximum; }
    @Override public int height() { return height; }
    @Override public int preferredWidth(UiLayout layout) { return content.preferredWidth(layout); }

    boolean scroll(int delta) {
        int next = Math.clamp((long) offset + delta, 0, maximum);
        if (next == offset) return false;
        offset = next;
        return true;
    }

    @Override public void arrange(Bounds bounds, UiLayout layout) {
        int fullHeight = content.height();
        maximum = Math.max(0, fullHeight - bounds.height());
        offset = Math.min(offset, maximum);
        if (bounds.width() <= 0 || bounds.height() <= 0) return;
        layout.viewport(this, bounds, () -> content.arrange(
                new Bounds(bounds.x(), bounds.y() - offset, bounds.width(), fullHeight), layout));
    }
}

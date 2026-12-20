package com.kindred.ui;

import java.util.List;

/** Top aligned. Unsized children share the remaining width. */
public record UiRow(int gap, List<UiNode> children) implements UiNode {
    public UiRow {
        children = List.copyOf(children);
        if (gap < 0 || children.stream().anyMatch(n -> n.height() < 0)) {
            throw new IllegalArgumentException("Negative layout dimension");
        }
    }

    @Override public int height() {
        return children.stream().mapToInt(UiNode::height).max().orElse(0);
    }

    @Override public int preferredWidth(UiLayout layout) {
        return children.stream().mapToInt(child -> child.size(true).mode() == UiSize.Mode.FIXED
                ? child.size(true).pixels() : child.preferredWidth(layout)).sum()
                + Math.max(0, children.size() - 1) * gap;
    }

    @Override public void arrange(Bounds b, UiLayout place) {
        int spacing = UiSize.gap(gap, b.width(), children.size());
        int[] widths = UiSize.allocate(children, b.width() - spacing * (children.size() - 1), true, place);
        int x = b.x();
        for (int i = 0; i < children.size(); i++) {
            var child = children.get(i);
            child.arrange(new Bounds(x, b.y(), widths[i], Math.min(b.height(), child.height())), place);
            x += widths[i] + spacing;
        }
    }
}

package com.kindred.ui;

import java.util.List;
import java.util.function.BiConsumer;

/** Top-aligned equal shares. A spacer reserves one share. */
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

    @Override public void arrange(Bounds b, BiConsumer<UiNode, Bounds> place) {
        int count = children.size();
        int remaining = Math.max(0, b.width() - gap * (count - 1));
        int x = b.x();
        for (var child : children) {
            int width = remaining / count--;
            child.arrange(new Bounds(x, b.y(), width, child.height()), place);
            remaining -= width;
            x += width + gap;
        }
    }
}

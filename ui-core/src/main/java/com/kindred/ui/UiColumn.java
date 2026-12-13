package com.kindred.ui;

import java.util.List;

public record UiColumn(int gap, List<UiNode> children) implements UiNode {
    public UiColumn {
        children = List.copyOf(children);
        if (gap < 0 || children.stream().anyMatch(node -> node.height() < 0)) {
            throw new IllegalArgumentException("Negative layout dimension");
        }
    }

    public int height() {
        return children.stream().mapToInt(UiNode::height).sum()
                + Math.max(0, children.size() - 1) * gap;
    }

    @Override public void arrange(Bounds b, java.util.function.BiConsumer<UiNode, Bounds> place) {
        int y = b.y();
        for (var child : children) {
            child.arrange(new Bounds(b.x(), y, b.width(), child.height()), place);
            y += child.height() + gap;
        }
    }
}

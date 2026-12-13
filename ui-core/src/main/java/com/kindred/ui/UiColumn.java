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
        return children.stream().mapToInt(child -> child.size(false).mode() == UiSize.Mode.FIXED
                ? child.size(false).pixels() : child.height()).sum()
                + Math.max(0, children.size() - 1) * gap;
    }

    @Override public int preferredWidth(UiLayout layout) {
        return children.stream().mapToInt(child -> child.preferredWidth(layout)).max().orElse(0);
    }

    @Override public void arrange(Bounds b, UiLayout place) {
        int spacing = UiSize.gap(gap, b.height(), children.size());
        int[] heights = UiSize.allocate(children, b.height() - spacing * (children.size() - 1), false, place);
        int y = b.y();
        for (int i = 0; i < children.size(); i++) {
            children.get(i).arrange(new Bounds(b.x(), y, b.width(), heights[i]), place);
            y += heights[i] + spacing;
        }
    }
}

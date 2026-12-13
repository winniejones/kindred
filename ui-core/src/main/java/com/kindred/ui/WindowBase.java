package com.kindred.ui;

import java.util.List;
import java.util.function.BiConsumer;

public final class WindowBase implements UiNode {
    private final UiColumn slots;

    public WindowBase(UiNode header, UiNode content, UiNode footer, int gap) {
        slots = new UiColumn(gap, List.of(header, content, footer));
    }

    @Override public int height() { return slots.height(); }

    @Override public void arrange(Bounds bounds, BiConsumer<UiNode, Bounds> place) {
        slots.arrange(bounds, place);
    }
}

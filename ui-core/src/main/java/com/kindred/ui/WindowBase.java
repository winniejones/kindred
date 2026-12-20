package com.kindred.ui;

import java.util.List;

public final class WindowBase implements UiNode {
    private final UiColumn slots;

    public WindowBase(UiNode header, UiNode content, UiNode footer, int gap) {
        slots = new UiColumn(gap, List.of(header, content, footer));
    }

    @Override public int height() { return slots.height(); }

    @Override public void arrange(Bounds bounds, UiLayout place) {
        slots.arrange(bounds, place);
    }
    @Override public int preferredWidth(UiLayout layout) { return slots.preferredWidth(layout); }
}

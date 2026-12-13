package com.kindred.ui.design;

import com.kindred.ui.*;

public final class KindredWindow implements UiNode {
    private final UiBox frame;

    public KindredWindow(KindredTheme theme, String title, UiNode content, UiNode footer) {
        var header = new UiText(title, theme.accent(), 36);
        var slots = new WindowBase(header, content, footer, theme.gap());
        frame = new UiBox(1, theme.border(), new UiBox(theme.padding(), theme.panel(), slots));
    }

    @Override public int height() { return frame.height(); }

    @Override public void arrange(Bounds bounds, UiLayout place) {
        frame.arrange(bounds, place);
    }
    @Override public int preferredWidth(UiLayout layout) { return frame.preferredWidth(layout); }
}

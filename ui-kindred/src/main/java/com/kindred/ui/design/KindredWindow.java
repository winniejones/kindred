package com.kindred.ui.design;

import com.kindred.ui.*;

public final class KindredWindow implements UiNode {
    private final UiBox frame;
    private final String title;

    @Override public UiSemantics semantics() {
        return new UiSemantics(UiSemantics.Role.WINDOW, title);
    }

    public KindredWindow(ThemeSource theme, String title, UiNode content, UiNode footer) {
        this.title = title;
        var header = new UiText(title, theme::accent, 36);
        var slots = new WindowBase(header, content, footer, theme.gap());
        frame = new UiBox(1, theme::border, new UiBox(theme.padding(), theme::panel, slots));
    }

    @Override public int height() { return frame.height(); }

    @Override public void arrange(Bounds bounds, UiLayout place) {
        place.accept(this, bounds);
        frame.arrange(bounds, place);
    }
    @Override public int preferredWidth(UiLayout layout) { return frame.preferredWidth(layout); }
}

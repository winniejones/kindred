package com.kindred.ui.design;

import com.kindred.ui.*;

public final class KindredWindow implements UiNode {
    private final UiBox frame;
    private final String title;
    private final UiNode compact;

    @Override public UiSemantics semantics() {
        return new UiSemantics(UiSemantics.Role.WINDOW, title);
    }

    public KindredWindow(ThemeSource theme, String title, UiNode content, UiNode footer) {
        this(theme, title, content, footer, null);
    }

    KindredWindow(ThemeSource theme, String title, UiNode content, UiNode footer, UiNode compact) {
        this.compact = compact;
        this.title = title;
        var header = new UiText(title, theme::accent, 36);
        var slots = new WindowBase(header, content, footer, theme.gap());
        frame = new UiBox(1, theme::border, new UiBox(theme.padding(), theme::panel, slots));
    }

    @Override public int height() { return frame.height(); }

    @Override public void arrange(Bounds bounds, UiLayout place) {
        place.accept(this, bounds);
        if (compact != null && (bounds.height() < height() || bounds.width() < 260)) {
            compact.arrange(bounds, place);
        } else {
            frame.arrange(bounds, place);
        }
    }
    @Override public int preferredWidth(UiLayout layout) { return frame.preferredWidth(layout); }
}

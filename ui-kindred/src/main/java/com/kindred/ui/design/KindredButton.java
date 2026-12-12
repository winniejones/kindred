package com.kindred.ui.design;

import com.kindred.ui.Bounds;
import com.kindred.ui.ButtonBase;
import com.kindred.ui.UiRenderer;

public final class KindredButton implements com.kindred.ui.UiNode {
    private final String label;
    private final ButtonBase control;

    public KindredButton(String label, Runnable onAction) {
        this.label = label;
        control = new ButtonBase(onAction);
    }

    public ButtonBase control() { return control; }
    @Override public int height() { return 44; }
    @Override public java.util.Optional<ButtonBase> activation() { return java.util.Optional.of(control); }

    public void paint(UiRenderer renderer, Bounds bounds) {
        int surface = 0xff36574c;
        if (!control.enabled()) surface = 0xff363b39;
        else if (control.pressed()) surface = 0xff203b34;
        else if (control.hovered()) surface = 0xff487464;

        renderer.fill(bounds, control.focused() ? 0xfff6d590 : 0xff839487);
        renderer.fill(new Bounds(bounds.x() + 2, bounds.y() + 2,
                bounds.width() - 4, bounds.height() - 4), surface);
        renderer.centeredText(bounds, label, control.enabled() ? 0xfffff2da : 0xff999999);
    }
}

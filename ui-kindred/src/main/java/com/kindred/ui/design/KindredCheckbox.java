package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.Optional;
import java.util.function.Consumer;

public final class KindredCheckbox implements UiNode {
    private final String label;
    private final ButtonBase control;
    private boolean checked;

    public KindredCheckbox(String label, boolean initial, Consumer<Boolean> changed) {
        this.label = label;
        checked = initial;
        control = new ButtonBase(() -> {
            checked = !checked;
            changed.accept(checked);
        });
    }

    public boolean checked() { return checked; }
    @Override public Optional<ButtonBase> activation() { return Optional.of(control); }
    @Override public int height() { return 40; }

    @Override public void paint(UiRenderer r, Bounds b) {
        r.fill(b, control.focused() ? 0xfff6d590 : 0xff304942);
        int color = control.pressed() ? 0xff142320 : control.hovered() ? 0xff36574c : 0xff203630;
        r.fill(new Bounds(b.x()+2, b.y()+2, b.width()-4, b.height()-4), color);
        r.fill(new Bounds(b.x()+14, b.y()+10, 20, 20), 0xffeac887);
        var box = new Bounds(b.x()+16, b.y()+12, 16, 16);
        r.fill(box, color);
        if (checked) r.centeredText(box, "×", 0xfffff2da);
        r.centeredText(b, label, control.enabled() ? 0xfffff2da : 0xffadbbb6);
    }
}

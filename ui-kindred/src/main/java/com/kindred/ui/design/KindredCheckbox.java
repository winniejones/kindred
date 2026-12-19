package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.Optional;
import java.util.function.Consumer;

public final class KindredCheckbox implements UiNode {
    private String label;
    public String label() { return label; }
    public void setLabel(String label) { this.label = java.util.Objects.requireNonNull(label); }
    private final ButtonBase control;
    private boolean checked;

    private final ThemeSource theme;

    public KindredCheckbox(String label, boolean initial, Consumer<Boolean> changed) {
        this(KindredTheme.FOREST, label, initial, changed);
    }

    public KindredCheckbox(ThemeSource theme, String label, boolean initial, Consumer<Boolean> changed) {
        this.theme = theme;
        this.label = label;
        checked = initial;
        control = new ButtonBase(() -> {
            checked = !checked;
            changed.accept(checked);
        });
    }

    public boolean checked() { return checked; }
    public void setChecked(boolean value) { checked = value; }
    @Override public Optional<ButtonBase> activation() { return Optional.of(control); }
    @Override public int height() { return 40; }

    @Override public UiSemantics semantics() {
        return new UiSemantics(UiSemantics.Role.CHECKBOX, label, checked ? "checked" : "unchecked");
    }

    @Override public void paint(UiRenderer r, Bounds b) {
        r.fill(b, control.focused() ? theme.accent() : theme.border());
        int color = control.pressed() ? theme.pressed() : control.hovered() ? theme.surface() : theme.panel();
        r.fill(new Bounds(b.x()+2, b.y()+2, b.width()-4, b.height()-4), color);
        r.fill(new Bounds(b.x()+14, b.y()+10, 20, 20), theme.accent());
        var box = new Bounds(b.x()+16, b.y()+12, 16, 16);
        r.fill(box, color);
        if (checked) r.centeredText(box, "×", theme.text());
        r.centeredText(b, label, control.enabled() ? theme.text() : theme.muted());
    }
    @Override public int preferredWidth(UiLayout layout) { return layout.textWidth(label) + 80; }
}

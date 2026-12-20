package com.kindred.ui.design;

import com.kindred.ui.UiSemantics;
import com.kindred.ui.Bounds;
import com.kindred.ui.UiLayout;
import com.kindred.ui.ButtonBase;
import com.kindred.ui.UiRenderer;

public final class KindredButton implements com.kindred.ui.UiNode {
    private String label;
    public String label() { return label; }
    public void setLabel(String label) { this.label = java.util.Objects.requireNonNull(label); }
    private final ButtonBase control;

    private final ThemeSource theme;

    public KindredButton(String label, Runnable onAction) {
        this(KindredTheme.FOREST, label, onAction);
    }

    public KindredButton(ThemeSource theme, String label, Runnable onAction) {
        this.theme = theme;
        this.label = label;
        control = new ButtonBase(onAction);
    }

    public ButtonBase control() { return control; }
    @Override public int height() { return 44; }
    @Override public java.util.Optional<ButtonBase> activation() { return java.util.Optional.of(control); }

    @Override public UiSemantics semantics() {
        return new UiSemantics(UiSemantics.Role.BUTTON, label);
    }

    @Override public void paint(UiRenderer renderer, Bounds bounds) {
        int surface = theme.surface();
        if (!control.enabled()) surface = theme.disabled();
        else if (control.pressed()) surface = theme.pressed();
        else if (control.hovered()) surface = theme.hover();

        renderer.fill(bounds, control.focused() ? theme.accent() : theme.border());
        renderer.fill(new Bounds(bounds.x() + 2, bounds.y() + 2,
                bounds.width() - 4, bounds.height() - 4), surface);
        renderer.centeredText(bounds, label, control.enabled() ? theme.text() : theme.muted());
    }
    @Override public int preferredWidth(UiLayout layout) { return layout.textWidth(label) + 32; }
}

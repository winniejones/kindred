package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;
import java.util.function.ToIntFunction;

record Samples(UiStage stage, int height) implements Story {
    private static Samples sample(UiNode node, ToIntFunction<String> metrics) {
        return new Samples(new UiStage(node, metrics), node.height());
    }

    static Story colors(KindredTheme t, ToIntFunction<String> metrics) {
        return sample(new UiColumn(8, List.of(
                swatch("Panel", t.panel(), t.text()), swatch("Surface", t.surface(), t.text()),
                swatch("Hover", t.hover(), t.text()), swatch("Accent", t.accent(), t.pressed()),
                swatch("Text", t.text(), t.pressed()))), metrics);
    }

    private static UiNode swatch(String name, int color, int ink) {
        return new UiBox(8, color, new UiText("%s     #%06X".formatted(name, color & 0xffffff), ink, 32));
    }

    static Story buttons(KindredTheme t, ToIntFunction<String> metrics) {
        var count = new KindredProgressBar(t, "Cycle", 5);
        var button = new KindredButton(t, "Advance cycle", new Runnable() {
            private int clicks;
            @Override public void run() { count.setValue(++clicks % 6); }
        });
        return sample(new UiColumn(t.gap(), List.of(count, button,
                new KindredCheckbox(t, "Disable button", false, value -> button.control().setEnabled(!value)))), metrics);
    }

    static Story states(KindredTheme t, ToIntFunction<String> metrics) {
        return sample(new UiColumn(t.gap(), List.of(
                new UiText("BUTTON    /    VISUAL STATES", t.accent(), 38),
                snapshot(t, "Default", c -> {}),
                snapshot(t, "Hovered", c -> c.pointerMove(true)),
                snapshot(t, "Pressed", c -> c.pointerDown(true)),
                snapshot(t, "Focused", c -> c.focus(true)),
                snapshot(t, "Disabled", c -> c.setEnabled(false)),
                new UiText("Static comparison  ·  Open Buttons to interact", t.muted(), 36))), metrics);
    }

    private static UiNode snapshot(KindredTheme t, String label, java.util.function.Consumer<ButtonBase> init) {
        var button = new KindredButton(t, label, () -> {});
        init.accept(button.control());
        // Keep simulated focus and pointer capture out of the live traversal order.
        return new UiNode() {
            @Override public int height() { return button.height(); }
            @Override public void paint(UiRenderer r, Bounds b) { button.paint(r, b); }
        };
    }

    static Story disabled(KindredTheme t, ToIntFunction<String> metrics) {
        var button = new KindredButton(t, "Save changes", () -> {});
        button.control().setEnabled(false);
        return sample(new UiColumn(t.gap(), List.of(button,
                new UiText("Disabled  ·  Skipped during keyboard navigation", t.muted(), 32))), metrics);
    }

    static Factory checkbox(boolean checked, boolean enabled) {
        return (theme, metrics) -> {
            var checkbox = new KindredCheckbox(theme, "Show details", checked, value -> {});
            checkbox.activation().orElseThrow().setEnabled(enabled);
            return sample(checkbox, metrics);
        };
    }

    static Factory progress(int initial) {
        return (theme, metrics) -> {
            var bar = new KindredProgressBar(theme, "Progress", 100);
            bar.setValue(initial);
            return sample(new UiColumn(theme.gap(), List.of(bar,
                    new KindredCheckbox(theme, "Show percentage", false, bar::setPercentage))), metrics);
        };
    }

    static Story confirmation(KindredTheme t, ToIntFunction<String> metrics) {
        return dialog(t, metrics, true);
    }

    static Story dialog(KindredTheme t, ToIntFunction<String> metrics) {
        return dialog(t, metrics, false);
    }

    private static Story dialog(KindredTheme t, ToIntFunction<String> metrics, boolean initiallyOpen) {
        class Example {
            final KindredProgressBar result = new KindredProgressBar(t, "Confirmed", 1);
            final KindredButton open = new KindredButton(t, "Open dialog", this::show);
            final Samples view = sample(new UiColumn(t.gap(), List.of(
                    new UiSpacer(64), open, result, new UiSpacer(64))), metrics);

            void show() {
                result.setValue(0);
                KindredDialog.confirm(view.stage(), t, "Confirm action?", "Escape returns to the preview.",
                        "Confirm", () -> result.setValue(1));
            }
        }
        var example = new Example();
        if (initiallyOpen) example.show();
        return example.view;
    }

    @Override public void arrange(int width, int available) {
        int w = Math.max(0, Math.min(420, width - 48));
        stage.arrange((width - w) / 2, (available - height) / 2, w);
    }
}

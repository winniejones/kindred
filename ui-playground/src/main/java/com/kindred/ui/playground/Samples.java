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

    static Story dialog(KindredTheme t, ToIntFunction<String> metrics) {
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
        return new Example().view;
    }

    @Override public void arrange(int width, int available) {
        int w = Math.max(0, Math.min(420, width - 48));
        stage.arrange((width - w) / 2, (available - height) / 2, w);
    }
}

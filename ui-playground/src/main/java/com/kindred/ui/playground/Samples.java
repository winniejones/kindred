package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.ToIntFunction;

record Samples(UiStage stage, int height, StoryControls controls) implements Story {
    private static Samples sample(UiNode node, ToIntFunction<String> metrics) {
        return sample(node, metrics, new StoryControls());
    }

    private static Samples sample(UiNode node, ToIntFunction<String> metrics, StoryControls controls) {
        return new Samples(new UiStage(node, metrics), node.height(), controls);
    }

    static Story colors(ThemeSource t, ToIntFunction<String> metrics) {
        return sample(new UiColumn(8, List.of(
                swatch("Panel", t::panel, t::text), swatch("Surface", t::surface, t::text),
                swatch("Hover", t::hover, t::text), swatch("Accent", t::accent, t::pressed),
                swatch("Text", t::text, t::pressed))), metrics);
    }

    private static UiNode swatch(String name, IntSupplier color, IntSupplier ink) {
        return new UiNode() {
            @Override public int height() { return 48; }
            @Override public void paint(UiRenderer renderer, Bounds bounds) {
                int value = color.getAsInt();
                renderer.fill(bounds, value);
                renderer.centeredText(bounds, "%s     #%06X".formatted(name, value & 0xffffff), ink.getAsInt());
            }
        };
    }

    static Story buttons(ThemeSource t, ToIntFunction<String> metrics) {
        return button(t, metrics, false);
    }

    private static Story button(ThemeSource t, ToIntFunction<String> metrics, boolean disabled) {
        var controls = new StoryControls();
        var count = new KindredProgressBar(t, "Cycle", 5);
        var button = new KindredButton(t, disabled ? "Save changes" : "Advance cycle", () -> {
            count.setValue((count.value() + 1) % 6);
            controls.emit("Activated · " + count.value());
        });
        button.control().setEnabled(!disabled);
        var toggle = new KindredCheckbox(t, "Disable button", disabled, value -> {
            button.control().setEnabled(!value);
            controls.emit("Disabled · " + value);
        });
        controls.add(new StoryControls.Text("Label", button::label, button::setLabel));
        controls.add(new StoryControls.Flag("Disabled", toggle::checked, value -> {
            toggle.setChecked(value);
            button.control().setEnabled(!value);
        }));
        return sample(new UiColumn(t.gap(), List.of(count, button, toggle)), metrics, controls);
    }

    static Story states(ThemeSource t, ToIntFunction<String> metrics) {
        return sample(new UiColumn(t.gap(), List.of(
                new UiText("BUTTON    /    VISUAL STATES", t::accent, 38),
                snapshot(t, "Default", c -> {}),
                snapshot(t, "Hovered", c -> c.pointerMove(true)),
                snapshot(t, "Pressed", c -> c.pointerDown(true)),
                snapshot(t, "Focused", c -> c.focus(true)),
                snapshot(t, "Disabled", c -> c.setEnabled(false)),
                new UiText("Static comparison  ·  Open Buttons to interact", t::muted, 36))), metrics);
    }

    private static UiNode snapshot(ThemeSource t, String label, java.util.function.Consumer<ButtonBase> init) {
        var button = new KindredButton(t, label, () -> {});
        init.accept(button.control());
        // Keep simulated focus and pointer capture out of the live traversal order.
        return new UiNode() {
            @Override public int height() { return button.height(); }
            @Override public void paint(UiRenderer r, Bounds b) { button.paint(r, b); }
        };
    }

    static Story disabled(ThemeSource t, ToIntFunction<String> metrics) {
        return button(t, metrics, true);
    }

    static Factory checkbox(boolean checked, boolean enabled) {
        return (theme, metrics) -> {
            var controls = new StoryControls();
            var checkbox = new KindredCheckbox(theme, "Show details", checked,
                    value -> controls.emit("Checked · " + value));
            var activation = checkbox.activation().orElseThrow();
            activation.setEnabled(enabled);
            controls.add(new StoryControls.Text("Label", checkbox::label, checkbox::setLabel));
            controls.add(new StoryControls.Flag("Checked", checkbox::checked, checkbox::setChecked));
            controls.add(new StoryControls.Flag("Disabled", () -> !activation.enabled(),
                    value -> activation.setEnabled(!value)));
            return sample(checkbox, metrics, controls);
        };
    }

    static Factory progress(int initial) {
        return (theme, metrics) -> {
            var controls = new StoryControls();
            var bar = new KindredProgressBar(theme, "Progress", 100);
            bar.setValue(initial);
            var units = new KindredCheckbox(theme, "Show percentage", false, value -> {
                bar.setPercentage(value);
                controls.emit("Percentage · " + value);
            });
            controls.add(new StoryControls.Text("Label", bar::label, bar::setLabel));
            controls.add(new StoryControls.Number("Value", Math.toIntExact(bar.maximum()), () -> Math.toIntExact(bar.value()), bar::setValue));
            controls.add(new StoryControls.Flag("Show percentage", units::checked, value -> {
                units.setChecked(value);
                bar.setPercentage(value);
            }));
            return sample(new UiColumn(theme.gap(), List.of(bar, units)), metrics, controls);
        };
    }

    static Story confirmation(ThemeSource t, ToIntFunction<String> metrics) {
        return dialog(t, metrics, true);
    }

    static Story dialog(ThemeSource t, ToIntFunction<String> metrics) {
        return dialog(t, metrics, false);
    }

    private static Story dialog(ThemeSource t, ToIntFunction<String> metrics, boolean initiallyOpen) {
        class Example {
            final KindredProgressBar result = new KindredProgressBar(t, "Confirmed", 1);
            final KindredButton open = new KindredButton(t, "Open dialog", this::activate);
            final Samples view = sample(new UiColumn(t.gap(), List.of(
                    new UiSpacer(64), open, result, new UiSpacer(64))), metrics);

            void activate() {
                show();
                view.controls().emit("Opened dialog");
            }

            void show() {
                result.setValue(0);
                KindredDialog.confirm(view.stage(), t, "Confirm action?", "Escape returns to the preview.",
                        "Confirm", () -> {
                            result.setValue(1);
                            view.controls().emit("Confirmed");
                        }, () -> view.controls().emit("Cancelled"));
            }
        }
        var example = new Example();
        if (initiallyOpen) example.show();
        return example.view;
    }

    @Override public void arrange(int width, int available) {
        int w = Math.clamp(width - 48, Math.min(width, 180), 420);
        var panel = new Bounds((width - w) / 2, (available - height) / 2, w, height);
        stage.arrange(panel, new Bounds(0, 0, width, available));
    }
}

package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredTheme;
import java.util.List;
import java.util.function.ToIntFunction;

final class SizingStory implements Story {
    private final UiStage stage;
    private final StoryControls controls = new StoryControls();
    @Override public StoryControls controls() { return controls; }

    SizingStory(KindredTheme theme, ToIntFunction<String> metrics) {
        var mixed = new UiRow(theme.gap(), List.of(
                block("Fixed  112", theme).sized(UiSize.fixed(112)),
                block("Wrap label", theme).sized(UiSize.wrap()),
                block("Fill", theme).sized(UiSize.fill())));
        var equal = new UiRow(theme.gap(), List.of(block("Fill", theme), block("Fill", theme)));
        var content = new UiColumn(theme.gap(), List.of(
                new UiText("LAYOUT    /    MAIN AXIS", theme.accent(), 40),
                mixed, equal,
                new UiBox(8, theme.pressed(), new UiText("Vertical fill", theme.muted(), 32))
                        .sized(UiSize.fill()),
                new UiText("Resize the window to compare widths", theme.text(), 32)));
        stage = new UiStage(new UiBox(theme.padding(), theme.panel(), content), metrics);
    }

    private static UiNode block(String label, KindredTheme theme) {
        return new UiBox(12, theme.surface(), new UiText(label, theme.text(), 24));
    }

    @Override public UiStage stage() { return stage; }

    @Override public void arrange(int width, int height) {
        stage.arrange(new Bounds(24, 24, Math.max(0, width - 48), Math.max(0, height - 48)));
    }
}

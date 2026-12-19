package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

final class ScrollStory implements Story {
    private final UiStage stage;
    private final StoryControls controls = new StoryControls();
    @Override public StoryControls controls() { return controls; }
    private int selected;

    ScrollStory(KindredTheme theme, ToIntFunction<String> metrics) {
        var entries = new ArrayList<UiNode>();
        for (int i = 1; i <= 50; i++) {
            int index = i;
            entries.add(new KindredButton(theme, "Entry %02d".formatted(i), () -> {
                selected = index;
                controls.emit("Selected entry " + index);
            }));
        }
        var scroll = new UiScrollArea(240, new UiColumn(6, entries));
        var status = new UiNode() {
            @Override public int height() { return 36; }
            @Override public void paint(UiRenderer renderer, Bounds b) {
                String text = selected == 0 ? "Wheel or Tab to browse" : "Selected entry " + selected;
                renderer.centeredText(b, text, theme.muted());
            }
        };
        var body = new UiColumn(theme.gap(), List.of(
                new UiText("SCROLL    /    50 ENTRIES", theme.accent(), 32),
                scroll.sized(UiSize.fill()), status));
        stage = new UiStage(new UiBox(theme.padding(), theme.panel(), body), metrics);
    }

    @Override public UiStage stage() { return stage; }

    @Override public void arrange(int width, int height) {
        stage.arrange(new Bounds(24, 16, Math.max(0, width - 48), Math.max(0, height - 32)));
    }
}

package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.ThemeSource;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

final class LabelsStory implements Story {
    private final StoryControls controls = new StoryControls();
    private final UiStage stage;

    LabelsStory(ThemeSource theme, ToIntFunction<String> metrics) {
        stage = new UiStage(new UiBox(theme.padding(), theme::panel,
                new UiColumn(theme.gap(), List.of(
                        new UiText("SVENSKA", theme::accent, 32),
                        paragraph("Vill du återställa alla framsteg för den valda färdigheten? Du kan inte ångra ändringen.", theme),
                        new UiText("DEUTSCH", theme::accent, 32),
                        paragraph("Möchtest du den gesamten Fortschritt für diese Fähigkeit zurücksetzen? Diese Änderung kann nicht rückgängig gemacht werden.", theme)))), metrics);
    }

    private static UiNode paragraph(String text, ThemeSource theme) {
        return new UiNode() {
            @Override public int height() { return 96; }

            @Override public void arrange(Bounds bounds, UiLayout layout) {
                var lines = new ArrayList<UiNode>();
                String line = "";
                for (String word : text.split(" ")) {
                    String candidate = line.isEmpty() ? word : line + " " + word;
                    if (!line.isEmpty() && layout.textWidth(candidate) > bounds.width()) {
                        lines.add(new UiText(line, theme::text, 24));
                        line = word;
                    } else line = candidate;
                }
                lines.add(new UiText(line, theme::text, 24));
                new UiColumn(0, lines).arrange(bounds, layout);
            }
        };
    }

    @Override public UiStage stage() { return stage; }
    @Override public StoryControls controls() { return controls; }

    @Override public void arrange(int width, int height) {
        int w = Math.max(0, width - 48);
        stage.arrange(24, Math.max(0, (height - 336) / 2), w);
    }
}

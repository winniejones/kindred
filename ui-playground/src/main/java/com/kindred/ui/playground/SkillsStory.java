package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;
import java.util.function.ToIntFunction;

final class SkillsStory implements Story {
    private final KindredTheme theme;
    private final KindredProgressBar tracking;
    private final KindredButton train;
    private final KindredButton reset;
    private final UiNode window;
    private final UiStage stage;
    private final StoryControls controls = new StoryControls();
    @Override public StoryControls controls() { return controls; }
    private int points;

    private void confirmReset() {
        controls.emit("Opened reset dialog");
        KindredDialog.confirm(stage, theme, "Reset progress?",
                "Tracking will return to zero.", "Reset", () -> {
                    updatePoints(0);
                    controls.emit("Reset progress");
                }, () -> controls.emit("Cancelled reset"));
    }

    private void updatePoints(int value) {
        points = Math.clamp(value, 0, 40);
        tracking.setValue(points);
        boolean advance = (train.control().focused() && value >= 40)
                || (reset.control().focused() && value == 0);
        train.control().setEnabled(value < 40);
        reset.control().setEnabled(value > 0);
        if (advance) stage.traverse(false);
    }

    SkillsStory(KindredTheme theme, ToIntFunction<String> metrics) {
        this.theme = theme;
        tracking = new KindredProgressBar(theme, "Tracking", 40);
        train = new KindredButton(theme, "Practice  +5", () -> {
            updatePoints(points + 5);
            controls.emit("Practice · " + points);
        });
        reset = new KindredButton(theme, "Reset progress", this::confirmReset);
        window = new KindredWindow(theme, "K I N D R E D    /    S K I L L S",
                new UiColumn(theme.gap(), List.of(
                        tracking,
                        new KindredCheckbox(theme, "Show percentage", false, value -> {
                            tracking.setPercentage(value);
                            controls.emit("Percentage · " + value);
                        }),
                        new UiSpacer(2),
                        new UiRow(theme.gap(), List.of(
                                train.sized(UiSize.fill()), reset.sized(UiSize.wrap()))))),
                new UiText("Tab / Shift+Tab     ·     Space / Enter     ·     Esc", theme.muted(), 32));
        stage = new UiStage(window, metrics);

        updatePoints(15);
        controls.add(new StoryControls.Number("Points", 40, () -> points, this::updatePoints));
    }

    @Override public UiStage stage() { return stage; }

    @Override public void arrange(int width, int height) {
        int panelWidth = Math.min(640, Math.max(0, width - 48));
        stage.arrange((width - panelWidth) / 2, (height - window.height()) / 2, panelWidth);
    }
}

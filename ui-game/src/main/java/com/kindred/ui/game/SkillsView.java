package com.kindred.ui.game;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

public final class SkillsView {
    public record Labels(String title, String percentage, String keyboard) {}

    private final KindredProgressBar progress;
    private final KindredCheckbox units;
    private final UiNode window;
    private final UiStage stage;

    public SkillsView(ThemeSource theme, Labels labels, UiNode actions,
                      Consumer<Boolean> onPercentage, ToIntFunction<String> metrics) {
        progress = new KindredProgressBar(theme, "", 1);
        units = new KindredCheckbox(theme, labels.percentage(), false, checked -> {
            progress.setPercentage(checked);
            onPercentage.accept(checked);
        });
        var content = new UiColumn(theme.gap(), List.of(progress, units, new UiSpacer(2), actions));
        window = new KindredWindow(theme, labels.title(), content,
                new UiText(labels.keyboard(), theme::muted, 32));
        stage = new UiStage(window, metrics);
    }

    public void setPercentage(boolean checked) {
        units.setChecked(checked);
        progress.setPercentage(checked);
    }

    public void update(String label, long value, long maximum) {
        progress.setLabel(label);
        progress.setRange(value, maximum);
    }

    public UiNode window() { return window; }
    public UiStage stage() { return stage; }
    public int height() { return window.height(); }
}

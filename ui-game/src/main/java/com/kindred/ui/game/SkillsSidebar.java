package com.kindred.ui.game;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;
import java.util.function.ToIntFunction;

public final class SkillsSidebar {
    public record Labels(SkillsView.Labels details, String options, String inspect, String xp,
                         String percentage, String close, String closeOptions) {}

    private final UiStage stage;
    private final PlayerStatsView stats;
    private final SkillsView details;
    private final KindredCheckbox percentage;
    private final KindredProgressBar summary;
    private final KindredButton inspect;
    private final ToIntFunction<String> metrics;
    private final int width;

    public SkillsSidebar(ThemeSource theme, Labels labels, Bounds slot, ToIntFunction<String> metrics) {
        this(theme, labels, slot, metrics, null, null);
    }

    public SkillsSidebar(ThemeSource theme, Labels labels, Bounds slot, ToIntFunction<String> metrics,
                         PlayerStatsView stats, Bounds statsArea) {
        this.stats = stats;
        this.metrics = metrics;
        width = slot.width() - 14;
        summary = new KindredProgressBar(theme, labels.xp(), 1);
        inspect = new KindredButton(theme, labels.inspect(), this::openDetails);
        percentage = new KindredCheckbox(theme, labels.percentage(), false, this::setPercentage);
        var panels = new PanelStack(theme, this::stage, (label, open) -> {});
        var status = new UiNode() {
            private final UiText unavailable = new UiText(labels.xp() + "  —", theme::muted, 36);
            public int height() { return summary.height(); }
            public void arrange(Bounds bounds, UiLayout layout) {
                UiNode value = inspect.control().enabled() ? summary : unavailable;
                value.arrange(bounds, layout);
            }
        };
        panels.add(labels.details().title(), inspect, close -> panels.slot(status,
                new UiRow(4, List.of(inspect, new KindredButton(theme, labels.close(), close)))), true);
        panels.add(labels.options(), percentage, close -> panels.slot(percentage,
                new KindredButton(theme, labels.closeOptions(), close)), false);
        stage = new UiStage(new UiNode() {
            public int height() { return slot.height(); }
            public void arrange(Bounds canvas, UiLayout layout) {
                panels.arrange(slot.intersect(canvas), layout);
                if (stats != null) stats.arrange(statsArea.intersect(canvas), layout);
            }
        }, metrics);
        details = new SkillsView(theme, labels.details(),
                new KindredButton(theme, labels.close(), stage::closeModal), this::setPercentage, metrics);
    }

    private void openDetails() { stage.openModal(details.window()); }
    public UiStage stage() { return stage; }

    private void setPercentage(boolean checked) {
        percentage.setChecked(checked);
        if (stats != null) stats.setPercentage(checked);
        details.setPercentage(checked);
        var maximum = summary.maximum();
        summary.setPercentage(checked || metrics.applyAsInt(
                summary.label() + "     " + maximum + " / " + maximum) > width);
    }

    public void update(String label, long xp, long maximum) {
        details.update(label, xp, maximum);
        summary.setRange(xp, maximum);
        setPercentage(percentage.checked());
        if (!inspect.control().enabled()) {
            inspect.control().setEnabled(true);
            stage.relayout();
        }
    }

    public void clear() {
        stage.closeModal();
        inspect.control().setEnabled(false);
        stage.relayout();
    }
}

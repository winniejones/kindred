package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.game.SkillsView;
import com.kindred.ui.game.PanelStack;
import java.util.List;
import java.util.function.ToIntFunction;

final class SidebarStory implements Story {
    private final StoryControls controls = new StoryControls();
    private final UiStage stage;
    private final KindredProgressBar summary;
    private final SkillsView details;
    private final KindredCheckbox trail;
    private final ThemeSource theme;
    private int xp;

    SidebarStory(ThemeSource theme, ToIntFunction<String> metrics) {
        this.theme = theme;
        summary = new KindredProgressBar(theme, "XP", 100);
        var inspect = new KindredButton(theme, "Details", this::showDetails);
        trail = new KindredCheckbox(theme, "Trail", true, enabled -> controls.emit("Trail " + enabled));
        var sidebar = new PanelStack(theme, this::stage, (label, opened) ->
                controls.emit((opened ? "Opened " : "Closed ") + label));
        sidebar.add("Skills", inspect, close -> sidebar.slot(summary, new UiRow(4, List.of(inspect,
                new KindredButton(theme, "Close", close)))), true);
        sidebar.add("Options", trail, close -> sidebar.slot(trail,
                new KindredButton(theme, "Close options", close)), true);
        var walk = new KindredButton(theme, "Walk  +5 XP", () -> update((xp + 5) % 100));
        var field = new UiColumn(8, List.of(new UiText("Training path", theme::accent, 44),
                new Path(), walk));
        var row = new UiRow(12, List.of(field, sidebar.sized(UiSize.fixed(176))));
        var root = new UiNode() {
            public int height() { return 254; }
            public void arrange(Bounds b, UiLayout layout) {
                int height = Math.min(height(), b.height());
                row.arrange(new Bounds(b.x(), b.y() + (b.height() - height) / 2, b.width(), height), layout);
            }
        };
        stage = new UiStage(root, metrics);
        details = new SkillsView(theme, new SkillsView.Labels("Skills", "Show percentage",
                "Tab / Shift+Tab    Space / Enter    Esc"),
                new KindredButton(theme, "Close details", stage::closeModal), checked -> {
                    summary.setPercentage(checked);
                    controls.emit("Percentage " + checked);
                }, metrics);
        update(35);
        controls.add(new StoryControls.Number("XP", 99, () -> xp, this::update));
    }

    private void update(int value) {
        xp = value;
        summary.setValue(xp);
        details.update("XP", xp, 100);
        controls.emit("XP " + xp);
    }

    private void showDetails() {
        stage.openModal(details.window());
        controls.emit("Opened details");
    }

    public UiStage stage() { return stage; }
    public StoryControls controls() { return controls; }

    public void arrange(int width, int height) {
        int w = Math.min(480, width);
        int h = Math.min(336, height);
        var area = new Bounds((width - w) / 2, (height - h) / 2, w, h);
        stage.arrange(area);
    }

    private final class Path implements UiNode {
        public int height() { return 150; }

        public void paint(UiRenderer r, Bounds b) {
            r.fill(b, theme.panel());
            if (b.width() < 40 || b.height() < 52) return;
            int y = b.y() + b.height() / 2;
            int start = b.x() + 16;
            int distance = b.width() - 32;
            r.fill(new Bounds(start, y, distance, 2), theme.border());
            for (int i = 0; i <= 10; i++) {
                int x = start + i * distance / 10;
                r.fill(new Bounds(x - 3, y - 2, 6, 6),
                        trail.checked() && i * 10 <= xp ? theme.accent() : theme.border());
            }
            int x = start + xp * distance / 100;
            r.fill(new Bounds(x - 6, y - 15, 12, 12), theme.accent());
            r.fill(new Bounds(x - 4, y - 25, 8, 8), theme.text());
        }
    }
}

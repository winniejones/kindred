package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.game.SkillsView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

final class SidebarStory implements Story {
    private final StoryControls controls = new StoryControls();
    private final List<UiNode> stack = new ArrayList<>();
    private final UiStage stage;
    private final KindredProgressBar summary;
    private final SkillsView details;
    private final KindredButton skillsButton;
    private final KindredButton optionsButton;
    private final KindredButton inspect;
    private final KindredCheckbox trail;
    private final UiNode skills;
    private final UiNode options;
    private final ThemeSource theme;
    private Bounds area = new Bounds(0, 0, 0, 0);
    private int xp;

    SidebarStory(ThemeSource theme, ToIntFunction<String> metrics) {
        this.theme = theme;
        summary = new KindredProgressBar(theme, "XP", 100);
        inspect = new KindredButton(theme, "Details", this::showDetails);
        skillsButton = new KindredButton(theme, "Skills", this::toggleSkills);
        optionsButton = new KindredButton(theme, "Options", this::toggleOptions);
        trail = new KindredCheckbox(theme, "Trail", true, enabled -> controls.emit("Trail " + enabled));
        skills = slot(summary, new UiRow(4, List.of(inspect,
                new KindredButton(theme, "Close", this::toggleSkills))));
        options = slot(trail, new KindredButton(theme, "Close options", this::toggleOptions));
        stack.addAll(List.of(skills, options));
        var walk = new KindredButton(theme, "Walk  +5 XP", () -> update((xp + 5) % 100));
        var field = new UiColumn(8, List.of(new UiText("Training path", theme::accent, 44),
                new Path(), walk));
        var launchers = new UiRow(4, List.of(skillsButton, optionsButton));
        var root = new UiNode() {
            public int height() { return 254; }
            public void arrange(Bounds b, UiLayout layout) {
                var nodes = new ArrayList<UiNode>();
                nodes.add(launchers);
                if (!stack.isEmpty()) nodes.add(new UiColumn(2, stack));
                var sidebar = new UiColumn(8, nodes);
                var row = new UiRow(12, List.of(field, sidebar.sized(UiSize.fixed(176))));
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

    private UiNode slot(UiNode top, UiNode bottom) {
        return new UiBox(1, theme::border, new UiBox(6, theme::panel,
                new UiColumn(6, List.of(top.sized(UiSize.fixed(38)), bottom.sized(UiSize.fixed(42))))));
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

    private void toggleSkills() { toggle(skills, skillsButton, inspect.control()); }
    private void toggleOptions() { toggle(options, optionsButton, trail.activation().orElseThrow()); }

    private void toggle(UiNode slot, KindredButton launcher, ButtonBase first) {
        boolean opening = !stack.remove(slot);
        if (opening) stack.add(slot);
        stage.arrange(area);
        stage.requestFocus(opening ? first : launcher.control());
        controls.emit((opening ? "Opened " : "Closed ") + launcher.label());
    }

    public UiStage stage() { return stage; }
    public StoryControls controls() { return controls; }

    public void arrange(int width, int height) {
        int w = Math.min(480, width);
        int h = Math.min(336, height);
        area = new Bounds((width - w) / 2, (height - h) / 2, w, h);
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

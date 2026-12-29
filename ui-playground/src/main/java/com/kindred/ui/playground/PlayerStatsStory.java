package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.ThemeSource;
import com.kindred.ui.game.PlayerStatsView;
import java.util.function.ToIntFunction;

final class PlayerStatsStory implements Story {
    private final StoryControls controls = new StoryControls();
    private final PlayerStatsView stats;
    private final UiStage stage;
    private int hp = 82, xp = 65, level = 2;
    private boolean percent, missing;

    PlayerStatsStory(ThemeSource theme, ToIntFunction<String> metrics) {
        stats = new PlayerStatsView(theme, new PlayerStatsView.Labels("HP", "XP", "Lv", "-"), metrics);
        stage = new UiStage(stats, metrics);
        controls.add(new StoryControls.Number("HP", 110, () -> hp, v -> { hp = v; refresh(); }));
        controls.add(new StoryControls.Number("XP", 150, () -> xp, v -> { xp = v; refresh(); }));
        controls.add(new StoryControls.Number("Level", 99, () -> level, v -> { level = Math.max(1, v); refresh(); }));
        controls.add(new StoryControls.Flag("XP as %", () -> percent, v -> { percent = v; refresh(); }));
        controls.add(new StoryControls.Flag("Missing player", () -> missing, v -> { missing = v; refresh(); }));
        refresh();
    }

    private void refresh() {
        stats.setHealth(hp, missing ? 0 : 110);
        stats.setExperience(missing ? 0 : level, xp, missing ? 0 : 150);
        stats.setPercentage(percent);
        controls.emit(missing ? "Player unavailable" : "Level " + level + " · HP " + hp + " · XP " + xp);
    }

    public UiStage stage() { return stage; }
    public StoryControls controls() { return controls; }
    public void arrange(int width, int height) {
        int w = Math.min(width, 176), h = Math.min(height, stats.height());
        stage.arrange(new Bounds((width - w) / 2, (height - h) / 2, w, h));
    }
}

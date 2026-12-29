package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredTheme;
import com.kindred.ui.game.PlayerStatsView;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlayerStatsStoryTest {
    private final Bounds area = new Bounds(0, 0, 176, 50);

    private List<String> painted(UiStage stage) {
        var labels = new ArrayList<String>();
        stage.paint(new UiRenderer() {
            public void fill(Bounds bounds, int color) {}
            public void centeredText(Bounds bounds, String text, int color) { labels.add(text); }
        });
        return labels;
    }

    @Test void missingPlayerAndZeroHealthRemainDistinctWithoutTabStops() {
        var story = new PlayerStatsStory(KindredTheme.FOREST, text -> text.length() * 8);
        story.arrange(176, 50);
        var fields = story.controls().fields();
        ((StoryControls.Number) fields.get(0)).write().accept(0);
        ((StoryControls.Flag) fields.get(3)).write().accept(true);
        var missing = (StoryControls.Flag) fields.get(4);
        missing.write().accept(true);
        assert painted(story.stage()).containsAll(List.of("HP -", "XP -", "Lv -"));
        missing.write().accept(false);
        assert painted(story.stage()).containsAll(List.of("HP 0 / 110", "XP 43%", "Lv 2"));
        assert story.stage().inspect(area).items().stream().allMatch(item -> item.tabOrder() == 0);
    }

    @Test void largeTotalsRemainAvailableWhenOnlyPercentageFits() {
        var stats = new PlayerStatsView(KindredTheme.FOREST, new PlayerStatsView.Labels("HP", "XP", "Lv", "-"),
                text -> text.length() * 8);
        var stage = new UiStage(stats, text -> text.length() * 8);
        stage.arrange(area);
        stats.setExperience(8, 3000000000L, 4000000000L);
        assert painted(stage).contains("XP 75%");
        assert stage.inspect(area).items().stream().anyMatch(item ->
                "3000000000 / 4000000000".equals(item.semantics().value()));
    }
}

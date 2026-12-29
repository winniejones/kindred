package com.kindred;

import com.kindred.engine.entity.components.ExperienceComponent;
import com.kindred.engine.entity.components.HealthComponent;
import com.kindred.ui.game.PlayerStatsView;
import com.kindred.game.text.PlayerTextResolver;
import com.kindred.ui.Bounds;
import com.kindred.ui.design.KindredButton;
import com.kindred.ui.design.KindredTheme;
import com.kindred.ui.game.SkillsView;
import com.kindred.ui.game.SkillsSidebar;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.ToIntFunction;

import static com.kindred.game.text.PlayerTextKey.*;

final class SkillsPresenter {
    private final GameInput input;
    private final PlayerTextResolver text;
    private final IntSupplier player;
    private final IntFunction<ExperienceComponent> lookup;
    private final ToIntFunction<String> metrics;
    private SkillsView view;
    private SkillsSidebar sidebar;
    private PlayerStatsView stats;
    private IntFunction<HealthComponent> healthLookup;
    private int owner;
    private int level;
    private long xp;
    private long threshold;

    SkillsPresenter(GameInput input, PlayerTextResolver text, IntSupplier player,
                    IntFunction<ExperienceComponent> lookup,
                    ToIntFunction<String> metrics) {
        this.input = input;
        this.text = text;
        this.player = player;
        this.lookup = lookup;
        this.metrics = metrics;
    }

    private SkillsView.Labels labels() {
        return new SkillsView.Labels(text.resolve(SKILLS_TITLE), text.resolve(SKILLS_PERCENTAGE),
                text.resolve(SKILLS_HINT));
    }

    void dock(Bounds area, Bounds statsArea, IntFunction<HealthComponent> healthLookup) {
        this.healthLookup = healthLookup;
        stats = new PlayerStatsView(KindredTheme.FOREST, new PlayerStatsView.Labels(
                text.resolve(STATS_HP), text.resolve(SIDEBAR_XP), text.resolve(STATS_LEVEL),
                text.resolve(STATS_MISSING)), metrics);
        var labels = new SkillsSidebar.Labels(labels(), text.resolve(SIDEBAR_OPTIONS),
                text.resolve(SIDEBAR_DETAILS), text.resolve(SIDEBAR_XP), text.resolve(SIDEBAR_PERCENT),
                text.resolve(SKILLS_CLOSE), text.resolve(SIDEBAR_CLOSE_OPTIONS));
        sidebar = new SkillsSidebar(KindredTheme.FOREST, labels, area, metrics, stats, statsArea);
        input.dock(sidebar.stage(), area);
        sidebar.clear();
        refresh();
    }

    void open() {
        owner = player.getAsInt();
        var experience = lookup.apply(owner);
        if (experience == null || experience.xpToNextLevel <= 0) return;
        var labels = labels();
        var close = new KindredButton(text.resolve(SKILLS_CLOSE), input::dismiss);
        view = new SkillsView(KindredTheme.FOREST, labels, close, ignored -> {}, metrics);
        display(experience);
        input.showPopup(view.stage(), bounds());
    }

    private Bounds bounds() {
        var viewport = input.viewport();
        int width = Math.min(viewport.width(), Math.max(440, view.stage().preferredWidth()));
        return new Bounds((viewport.width() - width) / 2,
                (viewport.height() - view.height()) / 2, width, view.height());
    }

    void refresh() {
        if (sidebar != null) {
            int current = player.getAsInt();
            var health = current < 0 ? null : healthLookup.apply(current);
            if (health == null) stats.setHealth(0, 0);
            else stats.setHealth(health.currentHealth, health.maxHealth);
            var experience = current < 0 ? null : lookup.apply(current);
            if (experience == null) stats.setExperience(0, 0, 0);
            else stats.setExperience(experience.currentLevel, experience.currentXP, experience.xpToNextLevel);
            if (owner != current || experience == null || experience.xpToNextLevel <= 0) {
                if (threshold > 0) sidebar.clear();
                threshold = 0;
                owner = current;
            }
            if (experience != null && experience.xpToNextLevel > 0 && changed(experience)) display(experience);
            return;
        }
        if (view == null) return;
        if (input.panel() != view.stage()) {
            view = null;
            return;
        }
        var experience = player.getAsInt() == owner ? lookup.apply(owner) : null;
        if (experience == null || experience.xpToNextLevel <= 0) {
            input.dismiss();
            view = null;
        } else if (changed(experience)) {
            boolean resize = level != experience.currentLevel || threshold != experience.xpToNextLevel;
            display(experience);
            if (resize) input.arrangePanel(bounds());
        }
    }

    private boolean changed(ExperienceComponent experience) {
        return level != experience.currentLevel || xp != experience.currentXP
                || threshold != experience.xpToNextLevel;
    }

    private void display(ExperienceComponent experience) {
        level = experience.currentLevel;
        xp = experience.currentXP;
        threshold = experience.xpToNextLevel;
        var label = text.resolve(SKILLS_PROGRESS).formatted(level);
        if (sidebar != null) sidebar.update(label, xp, threshold);
        else view.update(label, xp, threshold);
    }
}

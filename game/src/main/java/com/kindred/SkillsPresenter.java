package com.kindred;

import com.kindred.engine.entity.components.ExperienceComponent;
import com.kindred.game.text.PlayerTextResolver;
import com.kindred.ui.Bounds;
import com.kindred.ui.design.KindredButton;
import com.kindred.ui.design.KindredTheme;
import com.kindred.ui.game.SkillsView;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

import static com.kindred.game.text.PlayerTextKey.*;

final class SkillsPresenter {
    private final GameInput input;
    private final PlayerTextResolver text;
    private final IntSupplier player;
    private final IntFunction<ExperienceComponent> lookup;
    private SkillsView view;
    private int owner;
    private int level;
    private long xp;
    private long threshold;

    SkillsPresenter(GameInput input, PlayerTextResolver text, IntSupplier player,
                    IntFunction<ExperienceComponent> lookup) {
        this.input = input;
        this.text = text;
        this.player = player;
        this.lookup = lookup;
    }

    void open() {
        owner = player.getAsInt();
        var experience = lookup.apply(owner);
        if (experience == null || experience.xpToNextLevel <= 0) return;
        var labels = new SkillsView.Labels(text.resolve(SKILLS_TITLE), text.resolve(SKILLS_PERCENTAGE),
                text.resolve(SKILLS_HINT));
        var close = new KindredButton(text.resolve(SKILLS_CLOSE), input::dismiss);
        view = new SkillsView(KindredTheme.FOREST, labels, close, ignored -> {}, null);
        display(experience);
        var viewport = input.viewport();
        int width = Math.min(440, viewport.width());
        input.showPopup(view.stage(), new Bounds((viewport.width() - width) / 2,
                (viewport.height() - view.height()) / 2, width, view.height()));
    }

    void refresh() {
        if (view == null) return;
        if (input.panel() != view.stage()) {
            view = null;
            return;
        }
        var experience = player.getAsInt() == owner ? lookup.apply(owner) : null;
        if (experience == null || experience.xpToNextLevel <= 0) {
            input.dismiss();
            view = null;
        } else if (level != experience.currentLevel || xp != experience.currentXP
                || threshold != experience.xpToNextLevel) {
            display(experience);
        }
    }

    private void display(ExperienceComponent experience) {
        level = experience.currentLevel;
        xp = experience.currentXP;
        threshold = experience.xpToNextLevel;
        view.update(text.resolve(SKILLS_PROGRESS).formatted(level), xp, threshold);
    }
}

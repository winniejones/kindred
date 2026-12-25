# Architecture checkpoint — Skills preview

Keep the legacy window as the default until the desktop checks pass. Review the
interaction differences before starting Options or removing either implementation.

## Boundaries

- Both hosts build the same SkillsView from ui-game. The view accepts labels, actions and values. It has no ECS, network or Playground dependency.
- SkillsStory owns sample Tracking, Practice and Reset. SkillsPresenter reads the current player's ExperienceComponent after the experience update. It never writes XP. Level and XP are available now. Tracking has no equivalent here.
- The presenter updates the existing progress bar when the level, XP or threshold changes. The value and maximum getters now return long. Losing the player or valid progression closes the panel. Reopening starts a new view.
- The preview is a centered popup. An outside press dismisses it and consumes the gesture. The default sidebar stacks windows. Decide whether the preview also needs stacking before rollout.
- The game uses fixed bounds and no text measurement callback. Check long labels and large XP totals before adding wrapping or relying on automatic sizing.

## Verification

The isolated Java 21 run covered 47 UI and 9 game input and presenter test methods.
All 32 Playground visual baselines matched. This run excluded full game startup and
the legacy sidebar wiring. Run the Gradle suite and desktop checks before merge.

```sh
./gradlew :game:test :engine:test :ui-core:test :ui-java2d:test :ui-kindred:test :ui-game:check :ui-playground:check
./gradlew :game:run --args="--skills-preview"
```

1. Complete the [input checks](../architecture/game-input.md) separately. Launch without flags and verify legacy Skills and Options stacking.
2. With the preview flag, click Skills. Compare level and XP with player state. Check alignment and clipping at the configured display scale.
3. Tab and Shift+Tab between the checkbox and Close. Toggle with Space. Gain XP across a level boundary and verify that focus and percentage survive the threshold change.
4. Close with Enter, Escape and an outside click in separate runs. Check that chat, movement and sidebar actions do not receive the dismissal. Reopen after switching applications.
5. Check player replacement and missing progression. The old panel must close. Reopen for the new player and confirm no demo actions appear.

# Architecture checkpoint — Skills preview

**Decision for this branch** Keep the sidebar as the default. Compare `--skills-preview` with
`--sidebar-preview` in separate runs. Keep the legacy layout as the default until the desktop checks pass.

Desktop feedback confirmed functionality in the docked preview. The initial lag was addressed by optimizing terrain rendering, and the warm retest reached 60 FPS. See the [performance checkpoint](sidebar-performance.md) for measurements and remaining desktop validation.

## Player stats checkpoint

The warm retest above predates PlayerStats. Only `--sidebar-preview` replaces the legacy stats panel. The presenter samples health and experience after simulation. The shared view receives values without retaining entity references. It uses the original 176 × 50 slot and adds no keyboard stops. Options and Details share the XP preference. Long totals fall back to a percentage while inspection retains the exact values.

Run `./gradlew :ui-playground:run --args="--story=player-stats"` to compare [Forest](../../ui-playground/src/test/visual/expected/forest/player-stats.png) and [Dusk](../../ui-playground/src/test/visual/expected/dusk/player-stats.png). Isolated tests cover missing data, zero health, long totals and focus across updates. Repeat the [desktop checks](../architecture/game-input.md#docked-sidebar-preview) before rollout.

## Why keep both for now?

The [sidebar](../../engine/src/main/java/com/kindred/engine/ui/widgets/SidebarWidget.java)
uses [logical dimensions](../../engine/src/main/java/com/kindred/engine/ui/Const.java)
in a 900 × 500 viewport. Its 180 px column leaves 176 px between margins.
The first slot starts at y = 247. Two 100 px panels with a 2 px gap end at y = 449.
The current 296 px Skills window alone would end at y = 543.

| Behavior | Default sidebar | Preview |
| --- | --- | --- |
| Presentation | 176 × 100 slot with title and close action | Centered window, at least 440 × 296 on the game canvas |
| Options | Can stack beside the play area with Skills | An outside press dismisses Skills and consumes that press. Opening Options then takes another click. |
| Gameplay | Sidebar can stay visible during play | The panel owns the keyboard. Simulation continues. |
| Progression | Legacy Skills slot has no XP content | Read-only player level, XP and percentage |

**Prototype reviewed in isolation** The [sidebar story](../architecture/playground.md#compact-sidebar-prototype)
uses two 176 × 100 slots, with a second slot for a local Trail option.
[Tests](../../ui-playground/src/test/java/com/kindred/ui/playground/SidebarStoryTest.java)
cover both orders, reflow, restored focus, constrained height, shared XP and
units, and modal isolation. A local Walk action is available while both summaries
are visible. This does not verify actual movement, keyboard handoff from the
legacy sidebar, or chat. Test these in game before deciding on a default.
The [docked preview](../architecture/game-input.md#docked-sidebar-preview)
is now the second consumer. Both hosts use [PanelStack](../../ui-game/src/main/java/com/kindred/ui/game/PanelStack.java)
for launcher order, immediate reflow and focus restoration. The game supplies
a session preference for XP units. Trail and Walk remain Playground fixtures.

![Docked Skills and Options with test data at 2×](sidebar-preview.png)

This isolated Java2D render shows 65 of 150 XP. Subsequent desktop feedback and a screenshot confirmed that the docked host renders and the legacy button bar is replaced. Detailed parity checks remain listed below.

## Boundaries

- Both hosts build the same SkillsView from ui-game. The view accepts labels, actions and values. It has no ECS, network or Playground dependency.
- SkillsStory owns sample Tracking, Practice and Reset. SkillsPresenter reads the current player's ExperienceComponent after the experience update. It never writes XP. Level and XP are available now. Tracking has no equivalent here.
- The presenter updates the existing progress bar when the level, XP or threshold changes. The value and maximum getters now return long. Losing the player or valid progression closes the panel. Reopening starts a new view.
- R5 passes for the preview. Neither host shares sample actions. The game supplies all Skills strings, including Close. The generic confirmation dialog still needs a localizable Cancel before a game flow uses it.
- Both hosts use SkillsView. GameInput owns the popup hit area. Keep the remeasurement tied to level and threshold changes. A change to XP alone leaves the layout intact.

## Reproduced and fixed

The longer test translation and 19-digit XP values needed 510 px in a 394 px
progress area. The renderer clipped both ends. The presenter now measures the
root using the game image font and updates layout and input bounds together.
A fresh graphics context isolates the overlay from legacy font and clip changes.
The measured example grew from 440 to 572 px. Content wider than the full
viewport can still clip and needs a compact or multiline design.

These headless Java2D crops use the same test data, first with the old fixed
bounds and then with measured bounds.

![Fixed width clips the level and XP threshold](skills-before.png)

![Measured width shows the complete progress line](skills-after.png)

## Verification

The isolated Java 21 run covered 51 UI and 14 game input and presenter test
methods using an assertion runner. All 34 Playground visual baselines matched.
[Presenter tests](../../game/src/test/java/com/kindred/SkillsPresenterTest.java)
cover long text, 2× hit testing after resizing, Shift+Tab, a held Space across
focus loss, level changes, replacement and dismissal. The test-only zz bundle
exercises long labels. The run excluded GameMain and legacy sidebar wiring.

## Pending desktop and Gradle checks

Run the suite in a full checkout. Capture the results before merge.

```sh
./gradlew :game:test :engine:test :ui-core:test :ui-java2d:test :ui-kindred:test :ui-game:check :ui-playground:check
./gradlew :game:run --args="--skills-preview"
```

1. Complete the [input checks](../architecture/game-input.md) separately. Launch without flags and verify legacy Skills and Options stacking.
2. With the preview flag, click Skills. Compare level and XP with player state. Check alignment and clipping at the configured display scale.
3. Tab and Shift+Tab between the checkbox and Close. Toggle with Space. Gain XP across a level boundary and verify that focus and percentage survive the threshold change.
4. Close with Enter, Escape and an outside click in separate runs. Check that chat, movement and sidebar actions do not receive the dismissal. Reopen after switching applications.
5. Check player replacement and missing progression. The old panel must close. Reopen for the new player and confirm no demo actions appear.

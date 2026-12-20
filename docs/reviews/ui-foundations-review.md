# Kindred UI foundations review

Reviewed [master at 16df1df](https://github.com/winniejones/kindred/tree/16df1df3bea8bae65451fc4bd86ae42ed5f4a558). This is a review and proposed work order. No runtime changes or rendering decision.

**First fix focus recovery. Before enabling a panel in game, resolve input ownership.**
Keep the current renderer while developing an independently testable UI.
See the [delivery plan](../roadmap/ui.md) and [rendering experiment gate](../roadmap/rendering-experiments.md).

## Findings

P0 blocks game integration. P1 belongs in the next UI refinement or before shipping the affected view. P2 needs evidence from a consumer or a measurement.

### P0 · R1 · A held key can outlive its owner

[GameMain](../../game/src/main/java/com/kindred/GameMain.java) forwards a key press to Keyboard when chat is inactive. Its keyReleased skips Keyboard while chat has focus.
[Keyboard](../../engine/src/main/java/com/kindred/engine/input/Keyboard.java) retains currentKeys until release.
Hold W, focus chat with Ctrl+Enter, release W, then leave chat. The release can be lost. This is a source trace of an existing integration hazard. Actual movement was not tested.

Mouse presses also reach inputState before the new stage could claim them.
[UiStage](../../ui-core/src/main/java/com/kindred/ui/UiStage.java) routes only the top layer internally, but pointerDown, pointerUp and key return void. Wheel reports a changed offset. At a scroll boundary that is insufficient to infer permission to zoom the world.

- Route events once before gameplay mutations. Keep the owner of each press through release or cancel it on focus transfer. Cancel held input on window deactivation. Prevent repeat events from starting a second action in a new owner.
- Define blocking on panel backgrounds, disabled children, outside-modal clicks and wheel boundaries. Respect visible stacking with legacy UI. Keep Escape consumed through release when dismissing a dialog.
- Give stage mutation, layout and painting one owner. GameMain has AWT listeners and a GameThread. Queue ordered input to the game thread and apply presenter updates there before layout. Do not retain AWT event objects.
- Verify W → chat → release, held attack → modal, drag out, cancel on focus loss and Escape over a world action. Each press sequence must cause at most one action and leave no stuck state.

### P1 · R2 · Focus can disappear after a state or layout change

Reproduced headlessly with two [buttons](../../ui-kindred/src/main/java/com/kindred/ui/design/KindredButton.java) in a UiColumn. Arrange at 120 × 80 and resume.

1. Disable the first focused button and arrange again. Inspection reports zero focused controls despite the enabled second button.
2. Resume to focus the second button. Arrange at 0 × 0 and restore 120 × 80. The second button remains unfocused.

[ButtonBase](../../ui-core/src/main/java/com/kindred/ui/ButtonBase.java) clears its flag on disable. Layer.arrange compares control lists, which can remain equal. When all targets collapse, the previous target is removed and there is no replacement until space returns.
[SkillsStory](../../ui-playground/src/main/java/com/kindred/ui/playground/SkillsStory.java) already compensates for some changes by traversing explicitly.

Add regression tests beside SizingTest and StageTest. Define an explicit active/suspended state. Reconcile focus after state updates and layout. Prefer the retained eligible control, then a deterministic enabled successor. An empty scope may have no focus. Recover on repopulation. Never steal focus from search or a modal. Verify that releasing a cancelled press cannot activate the successor. Remove the story workaround only once shared behavior covers it.

### P1 · R3 · A checkbox can paint outside its clickable area

Reproduced by arranging a [KindredCheckbox](../../ui-kindred/src/main/java/com/kindred/ui/design/KindredCheckbox.java) at (0, 0, 12, 40) on a transparent 80 × 40 Java2D surface.
Pixel (20, 18) became opaque. Press and release there did not toggle the box. UiSize allows shrinking while the glyph starts at x + 14 with width 20.

Define how the skin degrades under compression. Keep icon and label within the assigned bounds, reserving separate label space. Test widths 0, 1, 12, 34 and normal size with long labels and an adjacent control. Assert both pixels and hit results. Keep the full accessible name.

### P1 · R4 · A modal can focus an almost invisible action

Reproduced with KindredDialog.confirm on a 180 × 60 stage. Cancel and OK were 44 pixels high with only two visible rows each. Cancel received focus.
UiStage.layout centers the intrinsic dialog height without limiting it to the available height. This is a stress case for a constrained host.

Constrain the dialog to its host. Keep actions reachable, scroll content first and define a minimum supported viewport or fallback when actions cannot fit. Test Tab, Shift+Tab, Escape, pointer activation and restoration after resizing an open dialog. Inspection must agree with the visible controls.

### P1 · R5 · Keep sample actions and text out of the game

SkillsStory combines demo points, Practice, Reset, inspector events and layout.
[KindredDialog](../../ui-kindred/src/main/java/com/kindred/ui/design/KindredDialog.java) hardcodes Cancel. [SidebarWidget](../../engine/src/main/java/com/kindred/engine/ui/widgets/SidebarWidget.java) currently toggles a window. This does not establish a gameplay contract for training or resetting skills.

Extract only shared presentation. Pass resolved text, read-only values and callbacks. Keep mock commands in Playground. Follow [ADR 0002](../adr/0002-localizable-player-facing-text.md) for all game-facing strings, including dialog actions. Verify a longer translation and a refresh while focused. No demo action may change real XP.

### P2 · R6 · Measure before optimizing

Pointer movement searches targets and updates hover across the scope. A successful wheel movement rebuilds the active layout. Inspection allocates a snapshot and Playground can request it during refresh and paint. These are cost paths, not measured bottlenecks.

Use identical 50 and 500 row fixtures, warm up, record layout counts, frame times and allocations during idle, hover and scroll with inspection off and on. Record JDK, machine, viewport and sample duration. Introduce caching or virtualization only if the measured cost warrants it. Preserve traversal to offscreen controls.

## Boundaries and maintenance

| Area | Keep | Revisit when |
| --- | --- | --- |
| ui-core | Logical bounds, shared paint and hit order, nested viewport clipping, modal scopes and focus manager. Keep UiStage as the public coordinator. | Separate routing if ownership tests require it. UiNode.activation exposes ButtonBase. Exercise caret input or composite navigation before generalizing it. |
| ui-java2d | Graphics2D stays in the adapter. Clipped restores the parent clip in finally. | UiRenderer.clipped throws by default. Require a nested clip and matching font metrics test from a second backend. Avoid a speculative GPU API. |
| ui-kindred | ThemeSource and retained setters allow live updates. | For intrinsic label changes explicitly arrange again. Use stable control instances and avoid rebuilding the tree on each tick. |
| ui-playground | Fresh stories, isolated controls, role/name/value inspection and visual fixtures. | Verify actual screen reader announcements separately. UiInspection describes the active layer and provides no platform notifications. |
| Game | Keep legacy panels until equivalent paths pass. | Rendering stretches the composited buffer to canvas size while input divides by fixed SCALE. The frame is currently fixed. Share a forward and inverse transform before introducing resizing, independent UI scale or a new camera. |

Avoid a second component framework, a general binding engine and a new module per view. Reconsider shared packaging with the first real second consumer. Refresh the outdated module and test inventory in AGENTS.md separately.

## Verification scope

Compiled all four UI modules with Java 21 on Linux. Ran 33 existing test methods headlessly via temporary Java runners with assertions enabled (4 core, 1 Java2D, 13 design, 15 Playground). Removed test annotations in temporary copies and translated the core JUnit assertions to Java assertions. Verified all 32 initial PNGs in Forest and Dusk. Separate temporary probes reproduced R2–R4. These edge cases need committed regression tests in the implementation branch.

Gradle was unavailable in the review environment. No Gradle/JUnit launch, desktop playthrough, Windows raster check, screen reader session or performance benchmark was performed. Recheck with the wrapper from the repository root.

```sh
./gradlew :ui-core:test :ui-java2d:test :ui-kindred:test :ui-playground:check
```

The existing green snapshots cover initial presentation. They cannot detect stuck keys, focus changes or arbitrary viewport constraints.

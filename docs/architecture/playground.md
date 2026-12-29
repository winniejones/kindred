# Kindred UI Playground

See the [foundation review](../reviews/ui-foundations-review.md) and [cross-module delivery plan](../roadmap/ui.md) for priorities and integration gates.

Use this desktop catalog to exercise components in isolation before integrating
them into the game. It runs the real Java2D renderer with local sample data.
The catalog belongs to ui-playground. The engine and the game can build without it.

## Story documentation

Press F1 or select Docs to read the active story alongside the live preview.
Use Copy Java for the snippet or select individual lines. These are method-body
examples using Java 21 with imports from `com.kindred.ui.*`,
`com.kindred.ui.design.*` and `java.util.List`. The source section names the
owning module, component and example file. Some examples isolate one part of
a larger story, such as the percentage toggle in Skills.

Filtering preserves the current documentation until you open a match. F1
returns to the preview. Escape from the documentation closes only the panel,
leaving an open preview dialog intact. F8 switches to accessibility inspection.

## Try the current stories

From the repository root with JDK 21, use the Gradle wrapper.

```powershell
.\gradlew.bat :ui-playground:run
.\gradlew.bat :ui-playground:run --args="--story=sizing --dusk"
.\gradlew.bat :ui-core:test :ui-java2d:test :ui-kindred:test :ui-playground:test
```

On Linux and macOS use ./gradlew. F6 switches focus between search and preview. Search
matches title, group or ID without regard to case. Up and Down move the
candidate outline. Enter or a click opens a fresh example. Escape clears
the query in search and closes a modal in the preview. The diamond marks
the open example. Filtering alone preserves its state.

The sidebar uses Swing for desktop text input and navigation. The preview
keeps the existing Kindred input route and Java2D renderer. Search and
preview receive keys through separate focused components.

| ID | What to try | Expected result |
| --- | --- | --- |
| [skills](../../ui-playground/src/main/java/com/kindred/ui/playground/SkillsStory.java) | Practice to 40. Open Reset, Tab, Escape, reopen and confirm. | Disabled buttons leave traversal. Cancel has initial focus. Escape returns to Reset. Confirm resets to zero. |
| [sidebar](../../ui-playground/src/main/java/com/kindred/ui/playground/SidebarStory.java) | Close the upper slot, reopen it and repeat with the other slot. Walk, open Details, switch units and press Escape. | The lower slot moves up. Close restores focus to the launcher. Details returns focus to its opener. |
| [player-stats](../../ui-playground/src/main/java/com/kindred/ui/playground/PlayerStatsStory.java) | Set HP to zero, change XP units and toggle Missing player. | Missing values show dashes. Restoring the player brings back zero HP and the selected XP units. No tab stops are added. |
| [sizing](../../ui-playground/src/main/java/com/kindred/ui/playground/SizingStory.java) | Grow the window in both directions. | The first block stays 112 pixels wide. The next fits its label. Fill receives the rest. The second row splits evenly and the last panel grows vertically. |
| `colors` | Start with --dusk and compare the palette. | Swatches use the selected theme. |
| `buttons` | Advance the cycle, then disable the button. | Further activation is blocked while disabled. |
| `dialog` | Open the dialog and confirm or cancel. | Only confirmation fills the indicator. |

## Theme and viewport

The toolbar changes the preview only. The surrounding catalog retains the
startup theme. Switch between Forest and Dusk while a confirmation is open.
The same story, controls, dialog stack and action log remain mounted. Opening
another example or resetting it keeps both toolbar selections.

| Viewport | Logical pixels |
| --- | --- |
| Auto | Available preview area above the shortcut strip |
| Compact | 480 × 400 |
| Tablet | 800 × 600 |
| HD | 1280 × 720 |

Fixed sizes are centered and scaled down uniformly when needed. The pointer
uses the inverse transform. These sizes simulate layout space, not device DPI.
Use `--story=labels` to compare Swedish and German sentences at each width.
This example wraps at word boundaries within a fixed paragraph height.
Ordinary UiText labels remain single-line.

For a new story, pass the supplied ThemeSource to controls. Use method
references such as theme::text and theme::panel for paint-time colors.
Both palettes currently share spacing. Layout tokens captured at construction
would need remeasurement for themes with different spacing.

## Controls and actions

Open `progress-partial` to try the inspector. Edit Label, adjust Value and toggle
Show percentage. Using the checkbox in the preview also updates the inspector.
F7 moves to the first editable property and returns to the preview from the
inspector. When an example has no fields, F7 can focus Clear after an event.

| Story | Editable properties |
| --- | --- |
| Buttons and disabled button | Label and disabled state |
| Checkbox variants | Label, checked and disabled state |
| Progress variants | Label, value and percentage display |
| Skills | Tracking points |
| Skills · Sidebar | XP from 0 to 99 |
| Player stats | HP, XP, level, XP as %, Missing player |

The Actions list keeps the latest 100 preview actions, newest first. Property
edits update the component silently. Clear empties only the log. Ctrl+R and
opening another story discard the old log and restore fresh component state.
Static samples have no editable properties. Dialog and scroll examples log
interactions without property editors.

Use one StoryControls instance per story. Register Text, Flag and Number fields
with getters and setters for the live component. Emit one event from each
user action after state changes. Programmatic setters must avoid firing
activation callbacks. Swing editors stay in Inspector.

## Accessibility inspector

Use F8 to toggle between Actions and Accessibility. The preview keeps its
state and the action log continues recording. Use F8 while the preview has
focus to inspect keyboard navigation without moving focus to the sidebar.

- Cyan outlines mark visible semantic bounds. Numbers show enabled tab stops.
  Gold marks keyboard focus. A red exclamation point flags a missing name.
- The panel reports role, name, value and logical x, y, width and height.
  Partially clipped targets also report visible bounds. Offscreen rows stay
  in tab order and become visible when traversed.
- Open `dialog-open` to inspect modal isolation. Only the top layer appears.
  Escape restores the underlying scope.
- Open `checkbox` and erase Label to exercise the missing-name warning.
  Disable the checkbox and verify its tab number disappears.
- Static button snapshots simulate appearance only. Use `buttons` for actual
  focus and activation. Decorative paint operations have no semantic entry.

These are developer diagnostics. Platform accessibility events, assistive
technology integration and NVDA testing remain separate work.

## Component variants

Use **Ctrl+R** in search or preview, or click **Reset preview**, to rebuild only
the open example. The current theme, search query and catalog selection survive.
Launch a variant directly with this command.

```powershell
.\gradlew.bat :ui-playground:run --args="--story=button-states --dusk"
```

| IDs | Initial state and interaction |
| --- | --- |
| `button-states` | Static comparison of default, hovered, pressed, focused and disabled. Use `buttons` for live input. |
| `button-disabled` | Save changes is disabled and skipped during traversal. |
| `checkbox`, `checkbox-checked`, `checkbox-disabled` | Starts unchecked, checked or checked and locked. Toggle with Space or click. |
| `progress-empty`, `progress-partial`, `progress-complete` | Starts at 0, 60 or 100. Toggle percentage formatting independently. |
| `dialog-open` | Starts with the confirmation modal open. Escape dismisses it. Reset opens it again. |

## Scroll example

Run `./gradlew :ui-playground:run --args="--story=scroll"` or select Scroll area in Layout.
[ScrollStory](../../ui-playground/src/main/java/com/kindred/ui/playground/ScrollStory.java)
keeps the title and activation status outside a vertical viewport. Wheel over
the list and click a partially visible entry. Only the visible part responds.
Shift+Tab from the first entry reveals entry 50. Tab wraps back to entry 1.

## Add a story

1. Implement [Story](../../ui-playground/src/main/java/com/kindred/ui/playground/Story.java) in ui-playground. Take a ThemeSource and a ToIntFunction<String> for font metrics. Construct a fresh stage and fixture per instance.
2. Return that stage from stage(). In arrange(width, height), place the root inside the supplied viewport. The host already reserved space for its footer. Keep input listeners and Swing out of the story.
3. Register a stable lowercase ID, display title, group and factory in Story.Entry. Keep entries of a group together. Duplicate IDs fail registry initialization. See BUTTONS("buttons", "Buttons", "Controls", Samples::buttons).
4. Launch by ID in Forest and Dusk. Resize, activate with pointer and keyboard, switch away while pressed and revisit. Verify initial state and focus. Put reusable behavior tests in the module that owns the behavior.
5. Add the entry to the exhaustive switch in StoryDocs. Include a Java example, properties, events, keys, accessibility notes and source classes.
6. Keep examples small. Add a separate story for a full workflow when it teaches something a component alone cannot demonstrate.

## Visual regression checks

Run `./gradlew :ui-playground:visualTest` or `./gradlew :ui-playground:check`.
On Windows use `gradlew.bat`. Each registered story starts fresh in Forest
and Dusk. The test paints only the initial stage at 560 × 420, without the
desktop host. Keep keyboard, pointer and state changes covered by interaction tests.

The [runner](../../ui-playground/src/test/java/com/kindred/ui/playground/VisualSnapshots.java)
uses headless Java 21 and a bundled 16 px DejaVu Sans subset without hinting
([license](../../ui-playground/src/test/visual/LICENSE.txt)). Extend the font
subset when introducing new characters. The PNGs were generated on Linux.
Every pixel must match. If many stories show tiny text differences, check
the JDK and platform before updating references.

1. Compare the [expected PNGs](../../ui-playground/src/test/visual/expected)
   with `ui-playground/build/reports/visual/actual/<theme>/<id>.png`.
   For changed pixels, the matching file under `diff/` highlights them in pink.
2. For intentional changes or new stories run
   `./gradlew :ui-playground:updateVisualSnapshots`. This rewrites both themes.
   Remove obsolete PNGs manually after checking renamed or removed IDs.
3. Review both themes with `git status --short` and an image viewer.
   Run the checks again and commit the reviewed images with the change.

## Next milestones

The next integration work is tracked in the [UI delivery plan](../roadmap/ui.md).

| Priority | Deliverable | Acceptance check |
| --- | --- | --- |
| P0.1 · Complete | UiScrollArea in core with viewport clipping, wheel input and keyboard reveal. Share clipping bounds with hit testing. | A list of 50 buttons scrolls. A clipped button cannot be clicked. Tab reveals the next focused item. The header stays fixed. |
| P0.2 · Complete | Searchable catalog in the desktop host. Group Foundations, Layout, Controls, Overlays and Game examples. Preserve stable IDs. | Search by title, navigate with arrows, Enter opens the selection. Escape clears search. F6 moves between navigation and preview. Typing in search does not trigger a preview action. |
| P0.3 · Complete | Directly addressable variants and isolated preview reset. | Launch disabled, empty, complete and confirmation cases directly. Reject duplicate IDs. Reset reconstructs only the active story. |
| P1.1 · Complete | Editable controls for label, value, disabled and checked state. Show an event log with a clear action. | Editing values updates the preview. One activation produces one event. Reset restores defaults. |
| P1.2 · Complete | Viewport presets, live theme selection and localized sample paragraphs. | Resize without losing selection. Theme changes preserve points. The labels example reflows at compact width. |
| P1.3 · Complete | Inspect focus, tab order, bounds, clipping, roles and accessible names. | Overlay identifies the active modal and flags unnamed controls. Verify actual screen reader output separately after platform integration. |
| P1.4 · Complete | Add headless story checks and repeatable render snapshots. | Run every ID with fixed viewport, font and fixtures. Fail on missing examples or unexpected behavior. Review image changes per theme. |
| P2 · Complete | Show short usage examples, owning source and keyboard help alongside each story. | A contributor can implement a second consumer without reading the Swing host. |

## Compact sidebar prototype

Run `./gradlew :ui-playground:run --args="--story=sidebar"`. Use F6 for the preview,
F7 for the XP slider and F8 to inspect focus. Switch between Forest and Dusk.
The [game preview](game-input.md#docked-sidebar-preview) shares PanelStack with this story. In Playground both slots start open and use 176 × 100 logical pixels each at the compact preset.

- Walk advances a local marker by five XP and wraps at 100. Trail toggles completed steps.
- Tab to Skills or Options. Space or Enter closes the corresponding slot. Reopening appends it below the other one and focuses its first action.
- Open Details and change the XP slider while the dialog is open. The same progress and percentage setting survive dismissal. The modal blocks Walk.
- Reset with Ctrl+R to restore the initial order and 35 XP.

[Forest](../../ui-playground/src/test/visual/expected/forest/sidebar.png) · [Dusk](../../ui-playground/src/test/visual/expected/dusk/sidebar.png)

## Game migration checkpoints

- SkillsStory and the opt-in game presenter share [SkillsView](../../ui-game/src/main/java/com/kindred/ui/game/SkillsView.java). Keep Tracking, Practice and Reset local to Playground. See the [integration checkpoint](../reviews/ui-game-integration.md).
- Verify the [input adapter](game-input.md) ahead of player actions. Check click-through, held movement keys, text focus, scaling and modal dismissal alongside legacy UI.
- Migrate Skills first, then Options. Use the same catalog fixtures to reproduce bugs before changing the game adapter. Keep the legacy equivalent until the new view passes keyboard, pointer and resize checks in game.
- Add minimap and chat stories before replacing each legacy widget. Chat requires text editing and scroll history. Minimap needs a render adapter and deterministic sample data.

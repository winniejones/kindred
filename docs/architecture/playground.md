# Kindred UI Playground

Use this desktop catalog to exercise components in isolation before integrating
them into the game. It runs the real Java2D renderer with local sample data.
The catalog belongs to ui-playground. The engine and the game can build without it.

## Try the current stories

From the repository root with JDK 21, use the Gradle wrapper.

```powershell
.\gradlew.bat :ui-playground:run
.\gradlew.bat :ui-playground:run --args="--story=sizing --dusk"
.\gradlew.bat :ui-core:test :ui-java2d:test :ui-kindred:test :ui-playground:classes
```

On Linux and macOS use ./gradlew. Press F6 to cycle. Switching suspends the
current stage and creates fresh data, including when leaving an open modal.

| ID | What to try | Expected result |
| --- | --- | --- |
| [skills](../../ui-playground/src/main/java/com/kindred/ui/playground/SkillsStory.java) | Practice to 40. Open Reset, Tab, Escape, reopen and confirm. | Disabled buttons leave traversal. Cancel has initial focus. Escape returns to Reset. Confirm resets to zero. |
| [sizing](../../ui-playground/src/main/java/com/kindred/ui/playground/SizingStory.java) | Grow the window in both directions. | The first block stays 112 pixels wide. The next fits its label. Fill receives the rest. The second row splits evenly and the last panel grows vertically. |

## Scroll example

Run `./gradlew :ui-playground:run --args="--story=scroll"` or press F6 twice from Skills.
[ScrollStory](../../ui-playground/src/main/java/com/kindred/ui/playground/ScrollStory.java)
keeps the title and activation status outside a vertical viewport. Wheel over
the list and click a partially visible entry. Only the visible part responds.
Shift+Tab from the first entry reveals entry 50. Tab wraps back to entry 1.

## Add a story

1. Implement [Story](../../ui-playground/src/main/java/com/kindred/ui/playground/Story.java) in ui-playground. Take a KindredTheme and a ToIntFunction<String> for font metrics. Construct a fresh stage and fixture per instance.
2. Return that stage from stage(). In arrange(width, height), place the root inside the supplied viewport. The host already reserved space for its footer. Keep input listeners and Swing out of the story.
3. Register a stable lowercase ID, display title and constructor in Story.Entry. For example, add BUTTONS("buttons", "Buttons", ButtonsStory::new) once ButtonsStory exists.
4. Launch by ID in Forest and Dusk. Resize, activate with pointer and keyboard, switch away while pressed and revisit. Verify initial state and focus. Put reusable behavior tests in the module that owns the behavior.
5. Keep examples small. Add a separate story for a full workflow when it teaches something a component alone cannot demonstrate.

## Next milestones

The first target is a searchable sidebar and an isolated preview. Each row is a
suggested change with a check that a reviewer can repeat.

| Priority | Deliverable | Acceptance check |
| --- | --- | --- |
| P0.1 · Complete | UiScrollArea in core with viewport clipping, wheel input and keyboard reveal. Share clipping bounds with hit testing. | A list of 50 buttons scrolls. A clipped button cannot be clicked. Tab reveals the next focused item. The header stays fixed. |
| P0.2 | Add a catalog shell in the desktop host. Group Foundations, Layout, Controls, Overlays and Game examples. Preserve stable IDs. | Search by title, navigate with arrows, Enter opens the selection. Escape clears search. F6 moves between navigation and preview once the sidebar replaces cycling. Typing in search does not trigger a preview action. |
| P0.3 | Add standalone Button, Checkbox, Progress and Dialog variants with named initial states. | Launch disabled, empty, complete and confirmation cases directly. Reject duplicate IDs. Reset reconstructs only the active story. |
| P1.1 | Add editable controls for label, value, disabled and checked state. Show an event log with a clear action. | Editing values updates the preview. One activation produces one event. Reset restores defaults. |
| P1.2 | Add viewport presets, live theme selection and long localized labels. | Resize without losing selection. Theme changes preserve points. Long labels remain readable after multiline support lands. |
| P1.3 | Inspect focus, tab order, bounds, clipping, roles and accessible names. | Overlay identifies the active modal and flags unnamed controls. Verify actual screen reader output separately after platform integration. |
| P1.4 | Add headless story checks and repeatable render snapshots. | Run every ID with fixed viewport, font and fixtures. Fail on missing examples or unexpected behavior. Review image changes per theme. |
| P2 | Show short usage examples, owning source and keyboard help alongside each story. | A contributor can implement a second consumer without reading the Swing host. |

## Game migration checkpoints

- Extract the reusable Skills view from the story once game integration starts. Both hosts should compose that view. Inject sample state in Playground and a presenter in game. Keep ECS imports out of the catalog.
- Introduce the new input adapter ahead of player actions. Check click-through, held movement keys, text focus, scaling and modal dismissal alongside legacy UI.
- Migrate Skills first, then Options. Use the same catalog fixtures to reproduce bugs before changing the game adapter. Keep the legacy equivalent until the new view passes keyboard, pointer and resize checks in game.
- Add sidebar, stats, minimap and chat stories before replacing each legacy widget. Chat requires text editing and scroll history. Minimap needs a render adapter and deterministic sample data.

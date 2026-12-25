# Kindred UI foundations

See the [foundation review](../reviews/ui-foundations-review.md) and [cross-module delivery plan](../roadmap/ui.md) for priorities and integration gates.

Run `./gradlew :ui-playground:run` with JDK 21 on a desktop. On Windows use
`.\gradlew.bat :ui-playground:run`. Check the Java home in gradle.properties
if Gradle reports an invalid JDK path. Run `./gradlew :ui-core:test :ui-kindred:test :ui-playground:classes`
to test behavior and compile the demo without a display.

Press **F6** to switch between search and preview. See the [Playground roadmap](playground.md)
for direct launch, registration, test cases and migration checkpoints.

## Skills in game

Run `./gradlew :game:run --args="--skills-preview"` and select Skills in the sidebar.
The preview reads the active player's level and XP. Launch without the flag for the
legacy window. See the [integration checkpoint](../reviews/ui-game-integration.md).

## Skills playground

[Playground](../../ui-playground/src/main/java/com/kindred/ui/playground/Playground.java)
uses a retained UiColumn with a heading, progress bar, checkbox, two buttons and
keyboard hints. Practice increases tracking by five. Reset opens a confirmation dialog. Cancel receives focus first. Tab stays inside the dialog. Escape or Cancel restores focus to Reset. Confirming returns progress to zero.
Show percentage switches units. These are sample values local to the demo.

```java
var progress = new KindredProgressBar("Tracking", 40);
progress.setValue(15);
var units = new KindredCheckbox("Show percentage", false, progress::setPercentage);
var stage = new UiStage(new UiColumn(12, List.of(progress, units)));
stage.arrange(20, 20, 320);
```

Arrange again on resize. UiStage shares row bounds across paint and pointer input.
Tab and Shift+Tab wrap through enabled controls. Space and Enter activate on
release. Check that dragging off cancels a press, and that reaching 40 moves
focus to Reset. UiStage advances focus after an action disables its own control.
After external enabled-state changes, call stage.reconcileFocus() once per batch.
Layout already does this. A retained eligible control keeps focus. A disabled
control yields to the next enabled control in tab order. An empty layout can
recover at the first enabled control when targets return. Suspend the stage
when focus leaves the host. Layout and modal changes then wait for resume().
Explicit traversal or a direct press on a control also takes focus.
Swing traversal is disabled only on the dedicated single-surface demo panel.

The gold outline indicates logical focus. Screen readers still see a Swing
surface. UiNode.semantics supplies live role, name and value data. UiStage.inspect
takes an immutable snapshot of the active layer and intersects targets with
the logical canvas and scroll clips. F8 displays it in Playground. Platform
change notifications and a Java accessibility adapter remain future work.

## Nested layout and themes

Run `./gradlew :ui-playground:run --args="--dusk"` for the alternative palette.
The default is Forest. Pass a fixed KindredTheme or a live ThemeSource into controls and windows. Playground updates preview colors in place.

Rows default to equal shares and columns default to intrinsic heights.
Use child.sized(UiSize.fixed(112)), child.sized(UiSize.wrap()) or
child.sized(UiSize.fill()) on the main axis. Gaps reserve space first.
Fixed and wrapped children shrink proportionally if they cannot fit. Fill
children split the remainder. Zero-area targets drop out of input and painting.
Use stage.arrange(new Bounds(x, y, width, height)) for vertical fill.
Pass a text-width function to UiStage when measuring wrapped labels.
Custom nodes should implement preferredWidth for horizontal wrap.
Wrap sizes to a single line and does not break text into multiple lines.
The arrange callback now uses UiLayout, which carries the font metrics.
 UiBox adds padding and a background. WindowBase composes
header, body and footer. Java2D clips text to each label. Long labels do not wrap.

UiStage arranges each layer into ordered targets for painting and hit testing.
Only the top layer routes input. Each layer retains a FocusManager and a scope
in logical order. Use a separate control instance per placement. Call arrange
before resume and after resizing. The demo panel owns Escape handling.

## Constrained controls and dialogs

KindredCheckbox keeps the mark inside its assigned bounds. Java2D shortens
long labels with an ellipsis when it fits. The accessible name stays complete.
At 32 logical pixels wide or less only the indicator or border fits.

Use `stage.arrange(panel, canvas)` when the panel can extend beyond the host.
The intersection limits modal placement. The one-argument overload uses the
panel as the available canvas. Confirmation dialogs keep the action row
outside the scrollable details in compact mode. With the default labels,
allow at least 180 × 60 logical pixels. Below 140 wide or 48 high the dialog
shows details only. Escape still closes it through the host. Enlarge the view
to enable the actions again. Check translated labels at the intended size.

## Vertical scrolling

Place `new UiScrollArea(240, content)` inside a column. Use `.sized(UiSize.fill())`
to occupy the available height. The child keeps its intrinsic height. Pass wheel
movement in logical pixels to `stage.wheel(x, y, pixels)`. It returns true when
an offset changes. Nested areas hand off to their parent at the edge.

The stage uses the same intersected viewport for painting and pointer input.
Offscreen controls stay in traversal order so keyboard focus can reveal them.
Custom renderers must implement UiRenderer.clipped and restore the old clip.
The current implementation lays out all rows on scroll. Virtualization and a
draggable scrollbar remain future work.

## Boundaries

| Module | Owns | Direct project dependencies |
| --- | --- | --- |
| ui-core | UiStage, UiColumn, UiText, drawing contract, ButtonBase | none |
| ui-java2d | Graphics2D drawing and font metrics | ui-core |
| ui-kindred | Button, checkbox and progress bar skins | ui-core |
| ui-game | Shared game views, including Skills | ui-kindred |
| ui-playground | Swing host, event translation, sample data | ui-game, ui-java2d |

Keep AWT, engine input, ECS and game assets out of core. The host owns the graphics
context and disposes its copy. Swing confines changes to the event dispatch thread.
In the game, queue input for the simulation thread and use one logical coordinate
transform. Keep ECS reads in game presenters and pass display data and callbacks
into views. Existing game and engine modules remain untouched in this slice.

## Roadmap

Each row is a proposed independently reviewable change. Keep the playground runnable.

| Order | Work | Acceptance check |
| --- | --- | --- |
| 0 · Included | Retained button, renderer, skin, playground and behavior tests | Demonstrate pointer and keyboard activation without loading a level. |
| 1 · Partial | Nested rows, columns, boxes and spacers included. Main-axis sizing and single-line metrics included. Add multiline wrapping | Replace manual demo coordinates. Resize and change labels without overlapping children. |
| 2 · Partial | Modal scopes included. Handle dynamic node removal and capture cancellation | Two overlapping buttons produce one action. Tab traverses visible enabled controls. Removal cancels capture. |
| 2a · Accessibility | Connect existing semantics to platform state changes and a Java accessibility adapter | Verify keyboard and NVDA output for the checkbox and progress changes. |
| 3 · Window | Slots and modal restoration included. Use UiScrollArea for long window bodies and add a title-bar close action | Skills opens and closes with keyboard and mouse. Content clipping leaves the close button interactive. |
| 4 · Styling | Forest and Dusk colors and spacing included. Live preview colors included. Add typography tokens | Switch themes without changing control state or behavior. |
| 5 · Integration | Adapt game input before player actions, migrate Skills then Options | Consumed clicks never reach combat or legacy panels. Verify scaling and window order. |
| 6 · HUD | Migrate sidebar and stats through presenters, then minimap and chat | Verify player reassignment, chat focus, text entry and Forest Crisis feedback before retiring legacy code. |

Defer reactive bindings, generalized styling rules and rendering caches until a
second example or a measurement justifies them. Add nine-slice rendering when the
first resizable artwork is available.

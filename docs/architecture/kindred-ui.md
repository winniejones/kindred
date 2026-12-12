# Kindred UI foundations

Run `./gradlew :ui-playground:run` with JDK 21 on a desktop. On Windows use
`.\gradlew.bat :ui-playground:run`. Check the Java home in gradle.properties
if Gradle reports an invalid JDK path. Run `./gradlew :ui-core:test :ui-kindred:test :ui-playground:classes`
to test behavior and compile the demo without a display.

## Skills playground

[Playground](../../ui-playground/src/main/java/com/kindred/ui/playground/Playground.java)
uses a retained UiColumn with a heading, progress bar, checkbox, two buttons and
keyboard hints. Practice increases tracking by five. Reset returns to zero.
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
focus to Reset. When a focused action disables itself, this host advances focus.
Swing traversal is disabled only on the dedicated single-surface demo panel.

The gold outline indicates logical focus. Screen readers still see a Swing
surface. Semantic roles, names, values, change notifications and a platform
accessibility adapter remain future work.

## Boundaries

| Module | Owns | Direct project dependencies |
| --- | --- | --- |
| ui-core | UiStage, UiColumn, UiText, drawing contract, ButtonBase | none |
| ui-java2d | Graphics2D drawing and font metrics | ui-core |
| ui-kindred | Button, checkbox and progress bar skins | ui-core |
| ui-playground | Swing host, event translation, sample data | ui-kindred, ui-java2d |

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
| 1 · Partial | Extend single-column layout to nested containers, text measurement, Row and Spacer | Replace manual demo coordinates. Resize and change labels without overlapping children. |
| 2 · Partial | Extend flat focus traversal and capture to overlapping nodes and removal | Two overlapping buttons produce one action. Tab traverses visible enabled controls. Removal cancels capture. |
| 2a · Accessibility | Add roles, names, values, state changes and a Java accessibility adapter | Verify keyboard and NVDA output for the checkbox and progress changes. |
| 3 · Window | Header, clipped content and footer slots, close action and focus restoration | Skills opens and closes with keyboard and mouse. Content clipping leaves the close button interactive. |
| 4 · Styling | Extract semantic colors, spacing and type tokens. Add a second theme | Switch themes without changing control state or behavior. |
| 5 · Integration | Adapt game input before player actions, migrate Skills then Options | Consumed clicks never reach combat or legacy panels. Verify scaling and window order. |
| 6 · HUD | Migrate sidebar and stats through presenters, then minimap and chat | Verify player reassignment, chat focus, text entry and Forest Crisis feedback before retiring legacy code. |

Defer reactive bindings, generalized styling rules and rendering caches until a
second example or a measurement justifies them. Add nine-slice rendering when the
first resizable artwork is available.

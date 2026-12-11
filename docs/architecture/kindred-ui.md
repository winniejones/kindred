# Kindred UI foundations

Run `./gradlew :ui-playground:run` with JDK 21 on a desktop. On Windows use
`.\gradlew.bat :ui-playground:run`. Check the Java home in gradle.properties
if Gradle reports an invalid JDK path. Run `./gradlew :ui-core:test :ui-playground:classes`
to test behavior and compile the demo without a display.

## First example

[Playground](../../ui-playground/src/main/java/com/kindred/ui/playground/Playground.java)
keeps one [KindredButton](../../ui-kindred/src/main/java/com/kindred/ui/design/KindredButton.java)
alive across frames. Click Skills or press Space or Enter to toggle sample values.
Escape hides them. Press inside and release outside to cancel. Resize to check that
the visible button and its hit area stay aligned. No game data is loaded.

```java
private boolean open;
private final KindredButton skills = new KindredButton("Skills", () -> open = !open);
```

The host passes the same logical bounds to paint and hit testing. It forwards input
to skills.control(). The callback owns visibility. ButtonBase owns press, hover,
focus and cancellation. The sample panel is drawn inline until layout and slots exist.

## Boundaries

| Module | Owns | Direct project dependencies |
| --- | --- | --- |
| ui-core | Bounds, drawing contract, headless ButtonBase | none |
| ui-java2d | Graphics2D drawing and font metrics | ui-core |
| ui-kindred | KindredButton and its visual states | ui-core |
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
| 1 · Layout | UiStage, node tree, measure and arrange, Text, Row, Column and Spacer | Replace manual demo coordinates. Resize and change labels without overlapping children. |
| 2 · Input | Route topmost first, pointer capture, focus traversal and cancellation | Two overlapping buttons produce one action. Tab traverses visible enabled controls. Removal cancels capture. |
| 3 · Window | Header, clipped content and footer slots, close action and focus restoration | Skills opens and closes with keyboard and mouse. Content clipping leaves the close button interactive. |
| 4 · Styling | Extract semantic colors, spacing and type tokens. Add a second theme | Switch themes without changing control state or behavior. |
| 5 · Integration | Adapt game input before player actions, migrate Skills then Options | Consumed clicks never reach combat or legacy panels. Verify scaling and window order. |
| 6 · HUD | Migrate sidebar and stats through presenters, then minimap and chat | Verify player reassignment, chat focus, text entry and Forest Crisis feedback before retiring legacy code. |

Defer reactive bindings, generalized styling rules and rendering caches until a
second example or a measurement justifies them. Add nine-slice rendering when the
first resizable artwork is available.

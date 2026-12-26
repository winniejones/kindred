# Open and close Options (`FLOW-sidebar-options`)

## Syfte

This flow describes the default layout. The [opt-in sidebar](../architecture/game-input.md#docked-sidebar-preview) adds an XP display preference, keyboard focus and immediate reflow when either slot closes.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Know what the Options button does in the desktop game. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. Options starts closed. Click the Options button to open the panel below the sidebar buttons.
2. The panel has an Options title and an X close button, but no settings to view or change. Opening it does not pause the game.
3. Click Options again to close the panel. No setting is applied or saved.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Click Options in the right-hand sidebar during play."])
  s1["Options starts closed. Click the Options button to open the panel below the sidebar buttons."]
  start --> s1
  s2["The panel has an Options title and an X close button, but no settings to view or change. Opening it does not pause the game."]
  s1 --> s2
  s3["Click Options again to close the panel. No setting is applied or saved."]
  s2 --> s3
  goal(["Mål - Know what the Options button does in the desktop game"])
  s3 --> goal
  x1["Clicking X also closes the panel and resets the Options button to its unselected state."]
  s3 -.-> x1
  x2["In the default layout, Options and Skills can be open at the same time. The most recently opened panel is placed below the other one."]
  s3 -.-> x2
  x3["In the default layout, closing the upper Options panel with X leaves the lower Skills panel in place until the next Skills or Options toggle. Closing via the sidebar button recalculates the stack immediately."]
  s3 -.-> x3
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
**Förutsättningar:** The desktop game is running, rather than the separate UI Playground.
- Alternativ: Clicking X also closes the panel and resets the Options button to its unselected state.
- Alternativ: In the default layout, Options and Skills can be open at the same time. The most recently opened panel is placed below the other one.
- Alternativ: In the default layout, closing the upper Options panel with X leaves the lower Skills panel in place until the next Skills or Options toggle. Closing via the sidebar button recalculates the stack immediately.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Feature: Options (`FEAT-sidebar-options`)
<!-- generated:related:end -->

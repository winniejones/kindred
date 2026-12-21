# View the minimap placeholder (`FLOW-sidebar-minimap`)

## Syfte

This flow distinguishes the space reserved for a future map from the cues available to the Player today.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Distinguish the sidebar placeholder from the navigation cues in the game world. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. A black square appears at the top of the right-hand sidebar, above the Player stats.
2. Moving through the level does not change the square. It shows no terrain, Player position, Wolves, NPCs, objectives or discovered signs.
3. The square provides no minimap navigation, panning or zoom.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Start a session in the desktop game."])
  s1["A black square appears at the top of the right-hand sidebar, above the Player stats."]
  start --> s1
  s2["Moving through the level does not change the square. It shows no terrain, Player position, Wolves, NPCs, objectives or discovered signs."]
  s1 --> s2
  s3["The square provides no minimap navigation, panning or zoom."]
  s2 --> s3
  goal(["Mål - Distinguish the sidebar placeholder from the navigation cues in the game world"])
  s3 --> goal
  x1["The Forest Crisis greybox draws its colored area outlines in the game world, not in the sidebar - red for the Threat Zone, green for the Safe Place, yellow for Wolf warning areas and orange for contact areas."]
  s3 -.-> x1
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: The Forest Crisis greybox draws its colored area outlines in the game world, not in the sidebar: red for the Threat Zone, green for the Safe Place, yellow for Wolf warning areas and orange for contact areas.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Feature: Minimap placeholder (`FEAT-sidebar-minimap`)
<!-- generated:related:end -->

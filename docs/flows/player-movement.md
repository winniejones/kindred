# Walk through the Forest Crisis map (`FLOW-player-movement`)

## Syfte

This flow explains what the Player can use for navigation and what a blocked step means when exploring or retreating.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Move on walkable terrain and understand what blocks the Player. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. Use WASD or the arrow keys to walk. Combining a horizontal and vertical direction moves diagonally.
2. If a map tile blocks the Player's collision box, the blocked direction is limited but the other direction can still move along the obstacle.
3. The camera follows the Player and stops panning at the level edges.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Hold a movement key during play."])
  s1["Use WASD or the arrow keys to walk. Combining a horizontal and vertical direction moves diagonally."]
  start --> s1
  s2["If a map tile blocks the Player's collision box, the blocked direction is limited but the other direction can still move along the obstacle."]
  s1 --> s2
  s3["The camera follows the Player and stops panning at the level edges."]
  s2 --> s3
  goal(["Mål - Move on walkable terrain and understand what blocks the Player"])
  s3 --> goal
  x1["Diagonal movement is faster than movement along one axis on open ground because each axis applies the same step independently."]
  s3 -.-> x1
  x2["The Shepherd and trail markers, the colored zone outlines and the three Wolves do not block Player walking like solid terrain. A Wolf can still hit a Player who walks close to it while it is pursuing."]
  s3 -.-> x2
  x3["Once an attack is underway, walking input does not move the Player until the slash effect finishes. A movement step can still happen on the update that starts the attack."]
  s3 -.-> x3
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
**Förutsättningar:** Chat input is not focused for a new gameplay key press.
- Alternativ: Diagonal movement is faster than movement along one axis on open ground because each axis applies the same step independently.
- Alternativ: The Shepherd and trail markers, the colored zone outlines and the three Wolves do not block Player walking like solid terrain. A Wolf can still hit a Player who walks close to it while it is pursuing.
- Alternativ: Once an attack is underway, walking input does not move the Player until the slash effect finishes. A movement step can still happen on the update that starts the attack.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Feature: Player movement and melee (`FEAT-player-movement-melee`)
<!-- generated:related:end -->

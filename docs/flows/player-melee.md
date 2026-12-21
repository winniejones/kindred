# Attack with the Player's melee swing (`FLOW-player-melee`)

## Syfte

This flow separates what the swing looks like from how the game chooses what it hits.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Understand when an attack starts, what it hits and when walking resumes. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. Space starts a swing when the Player is not already attacking and the cooldown has expired → TR-player-start-melee
2. The swing shows a directional effect, but the damage check is circular. In the default game the attack deals 10 damage to each eligible living enemy within 45 world pixels. Facing, the slash graphic and intervening terrain are not checked for the hit.
3. Walking resumes after the slash effect ends. Holding Space can start another swing once both the effect and the configured half-second cooldown are over.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Press or hold Space during normal play."])
  s1["Space starts a swing when the Player is not already attacking and the cooldown has expired - Start a melee attack with Space"]
  start --> s1
  s2["The swing shows a directional effect, but the damage check is circular. In the default game the attack deals 10 damage to each eligible living enemy within 45 world pixels. Facing, the slash graphic and intervening terrain are not checked for the hit."]
  s1 --> s2
  s3["Walking resumes after the slash effect ends. Holding Space can start another swing once both the effect and the configured half-second cooldown are over."]
  s2 --> s3
  goal(["Mål - Understand when an attack starts, what it hits and when walking resumes"])
  s3 --> goal
  x1["A swing with no enemy in range still shows the effect and starts the cooldown. Non-enemy characters are not targets of the Player's attack."]
  s3 -.-> x1
  x2["If the slash animation data for the current direction is unavailable, the attack does not start."]
  s3 -.-> x2
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: A swing with no enemy in range still shows the effect and starts the cooldown. Non-enemy characters are not targets of the Player's attack.
- Alternativ: If the slash animation data for the current direction is unavailable, the attack does not start.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Övergång: Start a melee attack with Space (`TR-player-start-melee`) i [Player](../domain/player.md) (`ENT-player`)
- Feature: Player movement and melee (`FEAT-player-movement-melee`)
<!-- generated:related:end -->

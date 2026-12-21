# Earn XP and level up in Forest Crisis (`FLOW-player-progression`)

## Syfte

The sidebar shows whether the Player's actions advance the character. The engine's generic progression rules are separate from the scenario rewards needed to make that progress possible in Forest Crisis.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: See whether actions in Forest Crisis change the Player's XP or Level. Status: discrepancy
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. The sidebar shows Level 1, an XP bar and XP: 0 / 100.
2. Hearing the Shepherd, examining the Predator Trail and defeating Wolves leave XP unchanged. The Wolves count toward crisis progress but are worth zero XP.
3. The current map has no reachable XP award, so the Player cannot reach Level 2 or choose a First Improvement through normal play.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Start a session on the Forest Crisis greybox map."])
  s1["The sidebar shows Level 1, an XP bar and XP - 0 / 100."]
  start --> s1
  s2["Hearing the Shepherd, examining the Predator Trail and defeating Wolves leave XP unchanged. The Wolves count toward crisis progress but are worth zero XP."]
  s1 --> s2
  s3["The current map has no reachable XP award, so the Player cannot reach Level 2 or choose a First Improvement through normal play."]
  s2 --> s3
  goal(["Mål - See whether actions in Forest Crisis change the Player's XP or Level"])
  s3 --> goal
  x1["The engine awards combat XP when an opponent with a positive reward is defeated and automatically levels up at the threshold. Neither step is reachable on the current map."]
  s3 -.-> x1
  x2["The Skills button opens an empty Skills panel, not the First Improvement choice."]
  s3 -.-> x2
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: The engine awards combat XP when an opponent with a positive reward is defeated and automatically levels up at the threshold. Neither step is reachable on the current map.
- Alternativ: The Skills button opens an empty Skills panel, not the First Improvement choice.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- **FLOW-player-progression** Earn XP and level up in Forest Crisis: The spec calls for “partial XP for relevant actions”, including “combat XP” on the first Wolf defeat, and says “all legitimate outcomes must produce Level 2”. The current map has no playable source of XP: the scenario interactions do not award it, Wolves are worth zero, and the XP-bearing prototype enemy is only spawned by a map marker that is absent here.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Övergång: Contribute damage to a defeated opponent worth XP (`TR-player-earn-combat-xp`) i [Player](../domain/player.md) (`ENT-player`)
- Övergång: Reach the next XP threshold (`TR-player-level-up`) i [Player](../domain/player.md) (`ENT-player`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

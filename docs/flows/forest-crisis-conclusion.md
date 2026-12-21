# Conclude Forest Crisis and receive the crisis reward (`FLOW-forest-crisis-conclusion`)

## Syfte

This flow separates what qualifies as an outcome from how the story acknowledges it and rewards the Player. See [Player progression](player-progression.md) for XP before any crisis reward.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Conclude the crisis, reach Level 2 from the crisis reward and choose a First Improvement. Status: discrepancy
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. The Player can fulfill the Combat Outcome condition by defeating two Wolves.
2. There is no playable Reflection Conversation. The game does not finalize the crisis or grant its final XP reward and First Improvement.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["The tracked progress meets a Crisis Outcome condition."])
  s1["The Player can fulfill the Combat Outcome condition by defeating two Wolves."]
  start --> s1
  s2["There is no playable Reflection Conversation. The game does not finalize the crisis or grant its final XP reward and First Improvement."]
  s1 --> s2
  goal(["Mål - Conclude the crisis, reach Level 2 from the crisis reward and choose a First Improvement"])
  s2 --> goal
  x1["The Balance and Mixed conditions exist internally, but neither Balance action can be performed in the game."]
  s2 -.-> x1
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: The Balance and Mixed conditions exist internally, but neither Balance action can be performed in the game.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- **FLOW-forest-crisis-conclusion** Conclude Forest Crisis and receive the crisis reward: The spec says the crisis “formally concludes only through the Elder Reflection Conversation” and that “final XP fills the remaining amount needed for Level 2”. The running game can record Wolf defeats but does not evaluate outcome readiness or open that conversation or reward flow.
- **TR-forest-crisis-mixed-ready** Combine a Predator Defeat with one Balance action: The spec requires that “completing only one Balance action plus defeating a Wolf” produce the Mixed Outcome. The rule exists internally, but the game has no interaction that records either Balance action.
- **TR-forest-crisis-balance-ready** Complete the second Balance action: ADR 0001 requires a path where the player can “resolve the local crisis … without defeating any enemy”. The internal rule allows that count, but neither Balance action is reachable by a player in the game.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Övergång: Combine a Predator Defeat with one Balance action (`TR-forest-crisis-mixed-ready`) i [Forest Crisis](../domain/forest-crisis.md) (`ENT-forest-crisis`)
- Övergång: Complete the second Balance action (`TR-forest-crisis-balance-ready`) i [Forest Crisis](../domain/forest-crisis.md) (`ENT-forest-crisis`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

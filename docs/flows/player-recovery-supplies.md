# Heal and replenish recovery supplies (`FLOW-player-recovery-supplies`)

## Syfte

The supplies give the Player a choice between immediate healing and recovery over time. The limited reserve gives the Player a reason to return to the Safe Place.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Use supplies to restore health and, if needed, collect the limited reserve. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. The chat reports three Bandages and two Food at the start of the session.
2. Press B to spend one Bandage for up to 35 health immediately, or F to spend one Food for up to 30 health over 10 seconds of play.
3. Press E near the center of the Safe Place to collect one Bandage and one Food from the emergency cache. This is available once per session.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Choose to heal or approach the emergency cache at the Safe Place."])
  s1["The chat reports three Bandages and two Food at the start of the session."]
  start --> s1
  s2["Press B to spend one Bandage for up to 35 health immediately, or F to spend one Food for up to 30 health over 10 seconds of play."]
  s1 --> s2
  s3["Press E near the center of the Safe Place to collect one Bandage and one Food from the emergency cache. This is available once per session."]
  s2 --> s3
  goal(["Mål - Use supplies to restore health and, if needed, collect the limited reserve"])
  s3 --> goal
  x1["Healing is capped at maximum health. A Bandage or Food can still be spent at full health."]
  s3 -.-> x1
  x2["The recovery keys report when the corresponding supply is empty. Pressing F during an active Food recovery reports that recovery is already active without spending another Food."]
  s3 -.-> x2
  x3["Interacting with the cache after it has been claimed reports that it is empty, even after a Defeat."]
  s3 -.-> x3
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
**Förutsättningar:** The chat input must not have focus for these keys to act on the world.; Bandages and Food cannot be used while defeated.
- Alternativ: Healing is capped at maximum health. A Bandage or Food can still be spent at full health.
- Alternativ: The recovery keys report when the corresponding supply is empty. Pressing F during an active Food recovery reports that recovery is already active without spending another Food.
- Alternativ: Interacting with the cache after it has been claimed reports that it is empty, even after a Defeat.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

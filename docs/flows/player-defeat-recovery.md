# Continue after a Defeat (`FLOW-player-defeat-recovery`)

## Syfte

The Safe Place lets the Player regain their bearings before deciding how to approach the danger again.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Resume play without resetting the character or Forest Crisis progress. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. The Player is defeated → TR-player-defeat
2. Without pressing a key, the Player reappears at the Safe Place with half their maximum health. The chat reports the recovery and its supply cost → TR-player-recover-at-safe-place
3. Continue exploring with the same character and the progress already made in this session.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Damage reduces the Player's health to zero."])
  s1["The Player is defeated - Take damage that reduces health to zero"]
  start --> s1
  s2["Without pressing a key, the Player reappears at the Safe Place with half their maximum health. The chat reports the recovery and its supply cost - Recover automatically at the Safe Place"]
  s1 --> s2
  s3["Continue exploring with the same character and the progress already made in this session."]
  s2 --> s3
  goal(["Mål - Resume play without resetting the character or Forest Crisis progress"])
  s3 --> goal
  x1["Without a Bandage, the Player spends one Food instead. If both are gone, recovery still happens without a supply cost."]
  s3 -.-> x1
  x2["If Food healing was already active, its remaining healing is lost."]
  s3 -.-> x2
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: Without a Bandage, the Player spends one Food instead. If both are gone, recovery still happens without a supply cost.
- Alternativ: If Food healing was already active, its remaining healing is lost.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Övergång: Take damage that reduces health to zero (`TR-player-defeat`) i [Player](../domain/player.md) (`ENT-player`)
- Övergång: Recover automatically at the Safe Place (`TR-player-recover-at-safe-place`) i [Player](../domain/player.md) (`ENT-player`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

# Reduce the immediate Wolf threat (`FLOW-forest-crisis-wolf-defeats`)

## Syfte

This flow isolates the response to the immediate danger so it can be compared with work on the underlying disturbance.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Meet the internal Combat Outcome condition. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. A warning appears in the chat when the Player enters a Wolf's warning area. Entering its contact area triggers pursuit.
2. Use Space to attack. Defeat one Wolf; a chat line confirms the defeat, but no outcome condition is met → TR-forest-crisis-first-wolf
3. Defeat a second distinct Wolf. The game records the defeat and the stored progress meets the internal Combat Outcome condition, but the chat shows no crisis conclusion → TR-forest-crisis-combat-ready
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Approach a Wolf in the Threat Zone."])
  s1["A warning appears in the chat when the Player enters a Wolf's warning area. Entering its contact area triggers pursuit."]
  start --> s1
  s2["Use Space to attack. Defeat one Wolf; a chat line confirms the defeat, but no outcome condition is met - Defeat the first Wolf"]
  s1 --> s2
  s3["Defeat a second distinct Wolf. The game records the defeat and the stored progress meets the internal Combat Outcome condition, but the chat shows no crisis conclusion - Defeat the second Wolf"]
  s2 --> s3
  goal(["Mål - Meet the internal Combat Outcome condition"])
  s3 --> goal
  x1["The Player can break contact by leaving the Threat Zone or entering the Safe Place."]
  s3 -.-> x1
  x2["Defeating the third Wolf also counts, but the Combat Outcome condition is unchanged."]
  s3 -.-> x2
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: The Player can break contact by leaving the Threat Zone or entering the Safe Place.
- Alternativ: Defeating the third Wolf also counts, but the Combat Outcome condition is unchanged.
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
- Övergång: Defeat the Wolf in combat (`TR-wolf-defeat`) i [Wolf](../domain/wolf.md) (`ENT-wolf`)
- Övergång: Defeat the first Wolf (`TR-forest-crisis-first-wolf`) i [Forest Crisis](../domain/forest-crisis.md) (`ENT-forest-crisis`)
- Övergång: Defeat the second Wolf (`TR-forest-crisis-combat-ready`) i [Forest Crisis](../domain/forest-crisis.md) (`ENT-forest-crisis`)
- Övergång: Defeat the third Wolf (`TR-forest-crisis-third-wolf`) i [Forest Crisis](../domain/forest-crisis.md) (`ENT-forest-crisis`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

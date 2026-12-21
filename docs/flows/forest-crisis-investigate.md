# Hear the Shepherd's report and examine the trail (`FLOW-forest-crisis-investigate`)

## Syfte

The opening grounds the crisis in a local account and gives the Player something to observe in the world.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Discover the Predator Trail at Shepherd's Farm. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. The chat shows a quiet moment in the Village and a hint to interact.
2. Approach the Shepherd and press E to read the report of the Inciting Attack in the chat.
3. Go to Shepherd's Farm, approach the Predator Trail and press E. The chat shows Observation Text and the sign is recorded internally.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Start the game."])
  s1["The chat shows a quiet moment in the Village and a hint to interact."]
  start --> s1
  s2["Approach the Shepherd and press E to read the report of the Inciting Attack in the chat."]
  s1 --> s2
  s3["Go to Shepherd's Farm, approach the Predator Trail and press E. The chat shows Observation Text and the sign is recorded internally."]
  s2 --> s3
  goal(["Mål - Discover the Predator Trail at Shepherd's Farm"])
  s3 --> goal
  x1["The Predator Trail can be examined before hearing the Shepherd's report."]
  s3 -.-> x1
  x2["With chat input focused, E does not trigger a world interaction."]
  s3 -.-> x2
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: The Predator Trail can be examined before hearing the Shepherd's report.
- Alternativ: With chat input focused, E does not trigger a world interaction.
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

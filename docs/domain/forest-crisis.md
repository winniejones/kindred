# Forest Crisis (`ENT-forest-crisis`)

Tracks which Crisis Outcome the recorded actions would qualify for, separately from concluding the crisis in play.

## Syfte

Forest Crisis is where Kindred tests whether responding to the immediate danger and addressing its cause can both feel like meaningful progress. [ADR 0001](../adr/0001-nonviolent-main-outcome.md) explains why defeating an enemy must not be the only route to a conclusion.

## Vem använder det

<!-- generated:roles:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Player (`ROLE-player`)
<!-- generated:roles:end -->

## Hur det fungerar

Read the diagram as a map of outcome eligibility, not as a quest log. Its terminal marker means the eligibility calculation has no higher-priority outcome; it does not mean the story has ended. The [conclusion flow](../flows/forest-crisis-conclusion.md) documents the difference.

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
stateDiagram-v2
  state "No Outcome Readiness" as ST_forest_crisis_not_ready
  state "Combat Outcome Readiness" as ST_forest_crisis_combat_ready
  state "Mixed Outcome Readiness" as ST_forest_crisis_mixed_ready
  state "Balance Outcome Readiness" as ST_forest_crisis_balance_ready
  [*] --> ST_forest_crisis_not_ready
  ST_forest_crisis_not_ready --> ST_forest_crisis_not_ready: Defeat the first Wolf [Player]
  ST_forest_crisis_not_ready --> ST_forest_crisis_combat_ready: Defeat the second Wolf [Player]
  ST_forest_crisis_combat_ready --> ST_forest_crisis_combat_ready: Defeat the third Wolf [Player]
  ST_forest_crisis_not_ready --> ST_forest_crisis_mixed_ready: Combine a Predator Defeat with one Balance action [Player] (avvikelse)
  ST_forest_crisis_combat_ready --> ST_forest_crisis_mixed_ready: Combine a Predator Defeat with one Balance action [Player] (avvikelse)
  ST_forest_crisis_not_ready --> ST_forest_crisis_balance_ready: Complete the second Balance action [Player] (avvikelse)
  ST_forest_crisis_mixed_ready --> ST_forest_crisis_balance_ready: Complete the second Balance action [Player] (avvikelse)
  ST_forest_crisis_balance_ready --> [*]
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
| ID | Åtgärd | Från → Till | Roller | Villkor | Effekter | Status |
|---|---|---|---|---|---|---|
| TR-forest-crisis-first-wolf | Defeat the first Wolf | No Outcome Readiness → No Outcome Readiness | Player | No previous Predator Defeat or completed Balance action | The defeat is counted once and the chat reports that the wolf was driven off. | implemented |
| TR-forest-crisis-combat-ready | Defeat the second Wolf | No Outcome Readiness → Combat Outcome Readiness | Player | Exactly one other Wolf was defeated and no Balance action was completed | The second defeat qualifies the crisis for the Combat Outcome without concluding it. | implemented |
| TR-forest-crisis-third-wolf | Defeat the third Wolf | Combat Outcome Readiness → Combat Outcome Readiness | Player | Two other Wolves were defeated and no Balance action was completed | The third defeat is counted without creating another outcome. | implemented |
| TR-forest-crisis-mixed-ready | Combine a Predator Defeat with one Balance action | No Outcome Readiness, Combat Outcome Readiness → Mixed Outcome Readiness | Player | At least one Predator Defeat and exactly one completed Balance action |  | discrepancy |
| TR-forest-crisis-balance-ready | Complete the second Balance action | No Outcome Readiness, Mixed Outcome Readiness → Balance Outcome Readiness | Player | The Alternative Logging Area is marked and the Damaged Grove is restored | In the internal calculation this takes priority regardless of Predator Defeats. | discrepancy |
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- **TR-forest-crisis-mixed-ready** Combine a Predator Defeat with one Balance action: The spec requires that “completing only one Balance action plus defeating a Wolf” produce the Mixed Outcome. The rule exists internally, but the game has no interaction that records either Balance action.
- **TR-forest-crisis-balance-ready** Complete the second Balance action: ADR 0001 requires a path where the player can “resolve the local crisis … without defeating any enemy”. The internal rule allows that count, but neither Balance action is reachable by a player in the game.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Flöde: [Conclude Forest Crisis and receive the crisis reward](../flows/forest-crisis-conclusion.md) (`FLOW-forest-crisis-conclusion`)
- Flöde: [Reduce the immediate Wolf threat](../flows/forest-crisis-wolf-defeats.md) (`FLOW-forest-crisis-wolf-defeats`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

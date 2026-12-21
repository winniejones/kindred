# Wolf (`ENT-wolf`)

The encounter lifecycle of one Wolf in the Forest Crisis greybox. Each of the three Wolves has its own home, warning and contact areas.

## Syfte

The encounter gives the Player room to notice danger and choose between retreat and combat.

## Vem använder det

<!-- generated:roles:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Player (`ROLE-player`)
<!-- generated:roles:end -->

## Hur det fungerar

Read the diagram for one Wolf. Encounter states describe that Wolf's immediate behavior; [Forest Crisis](forest-crisis.md) tracks what defeats mean for the scenario as a whole.

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
stateDiagram-v2
  state "Wolf at Home" as ST_wolf_at_home
  state "Warning Wolf" as ST_wolf_warning
  state "Pursuing Wolf" as ST_wolf_pursuing
  state "Returning Wolf" as ST_wolf_returning
  state "Defeated Wolf" as ST_wolf_defeated
  [*] --> ST_wolf_at_home
  ST_wolf_at_home --> ST_wolf_warning: Enter a Wolf's warning area [Player]
  ST_wolf_warning --> ST_wolf_pursuing: Enter or remain in the contact area after the warning [Player]
  ST_wolf_warning --> ST_wolf_returning: Leave the Threat Zone or reach the Safe Place [Player]
  ST_wolf_pursuing --> ST_wolf_returning: Leave the Threat Zone or reach the Safe Place [Player]
  ST_wolf_pursuing --> ST_wolf_returning: Break contact by maintaining distance within the Threat Zone [Player] (avvikelse)
  ST_wolf_returning --> ST_wolf_at_home: Let the Wolf finish returning home [Player]
  ST_wolf_at_home --> ST_wolf_defeated: Defeat the Wolf in combat [Player]
  ST_wolf_warning --> ST_wolf_defeated: Defeat the Wolf in combat [Player]
  ST_wolf_pursuing --> ST_wolf_defeated: Defeat the Wolf in combat [Player]
  ST_wolf_returning --> ST_wolf_defeated: Defeat the Wolf in combat [Player]
  ST_wolf_defeated --> [*]
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
| ID | Åtgärd | Från → Till | Roller | Villkor | Effekter | Status |
|---|---|---|---|---|---|---|
| TR-wolf-warn | Enter a Wolf's warning area | Wolf at Home → Warning Wolf | Player | The Player is inside the Threat Zone and outside the Safe Place. | A warning appears in the chat. The Wolf does not yet pursue or attack.; Leaving only the warning area does not reset the warning while the Player stays in the Threat Zone outside the Safe Place. | implemented |
| TR-wolf-pursue | Enter or remain in the contact area after the warning | Warning Wolf → Pursuing Wolf | Player | The Player is in this Wolf's contact area on a later update and remains inside the Threat Zone and outside the Safe Place. | The chat signals pursuit. The Wolf can pursue beyond its own home, warning and contact areas, but not outside the Threat Zone or into the Safe Place.; The Wolf can attack while pursuing when the Player is within attack range and the cooldown has expired. | implemented |
| TR-wolf-break-contact | Leave the Threat Zone or reach the Safe Place | Warning Wolf, Pursuing Wolf → Returning Wolf | Player | The Player is outside the Threat Zone or inside the Safe Place. | Warned and pursuing Wolves break contact and begin returning. The chat signals that contact broke.; The first return movement puts each returning Wolf inside its own home area, which can move it abruptly if it was pursuing far from home. | implemented |
| TR-wolf-break-contact-by-distance | Break contact by maintaining distance within the Threat Zone | Pursuing Wolf → Returning Wolf | Player |  |  | discrepancy |
| TR-wolf-return-home | Let the Wolf finish returning home | Returning Wolf → Wolf at Home | Player | The Player stays outside the Threat Zone or inside the Safe Place until the Wolf reaches its starting point. | The Wolf is ready to warn again on a new approach. | implemented |
| TR-wolf-defeat | Defeat the Wolf in combat | Wolf at Home, Warning Wolf, Pursuing Wolf, Returning Wolf → Defeated Wolf | Player | A known Wolf is reduced to zero health and has not already been counted. | The Wolf stops taking part in encounters and adds one Predator Defeat to the crisis progress. | implemented |
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- **TR-wolf-break-contact-by-distance** Break contact by maintaining distance within the Threat Zone: The spec includes “maintaining enough distance briefly” as a way to break contact. Inside the Threat Zone outside the Safe Place, a pursuing Wolf keeps pursuing without a distance or time check.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Flöde: [Reduce the immediate Wolf threat](../flows/forest-crisis-wolf-defeats.md) (`FLOW-forest-crisis-wolf-defeats`)
- Flöde: [Recognize and break Wolf contact](../flows/wolf-encounter-retreat.md) (`FLOW-wolf-encounter-retreat`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

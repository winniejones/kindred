# Player (`ENT-player`)

The playable character in Forest Crisis, including movement, melee, Defeat, recovery and progression.

## Syfte

Defeat makes danger matter without making the Player repeat discoveries or start over. Progression gives the Player a longer-term reason to act on those discoveries.

## Vem använder det

<!-- generated:roles:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Player (`ROLE-player`)
<!-- generated:roles:end -->

## Hur det fungerar

Read the recovery loop as a change to the same character within the current session, not as loading a saved game. [Recovery supplies](../flows/player-recovery-supplies.md) are described separately from that loop. The progression arrows describe the engine's behavior when the conditions are met; see the [progression flow](../flows/player-progression.md) for what the current map supports. [Movement](../flows/player-movement.md) and [melee](../flows/player-melee.md) document how the character acts while active.

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
stateDiagram-v2
  state "Active Player" as ST_player_active
  state "Defeat" as ST_player_defeated
  [*] --> ST_player_active
  ST_player_active --> ST_player_active: Start a melee attack with Space [Player]
  ST_player_active --> ST_player_defeated: Take damage that reduces health to zero [Player]
  ST_player_defeated --> ST_player_active: Recover automatically at the Safe Place [Player]
  ST_player_active --> ST_player_active: Contribute damage to a defeated opponent worth XP [Player]
  ST_player_active --> ST_player_active: Reach the next XP threshold [Player]
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
| ID | Åtgärd | Från → Till | Roller | Villkor | Effekter | Status |
|---|---|---|---|---|---|---|
| TR-player-start-melee | Start a melee attack with Space | Active Player → Active Player | Player | The Player is not already attacking; the cooldown has expired and the slash animation is available. | Resolve one attack in the current game update, using positions before ordinary Player movement. Each living opponent in range takes the attack's damage, regardless of facing or intervening tiles.; The slash effect uses the Player's facing. The attack starts a cooldown, and walking input is suppressed on subsequent updates until the effect finishes. | implemented |
| TR-player-defeat | Take damage that reduces health to zero | Active Player → Defeat | Player | Damage reduces remaining health to zero | The character is incapacitated and stops moving until automatic recovery. | implemented |
| TR-player-recover-at-safe-place | Recover automatically at the Safe Place | Defeat → Active Player | Player | The Player has a known position and health value. Health is zero or the Player is already marked as defeated. | The same character returns at 50% of maximum health in the same game update, with movement and attack capabilities restored.; Active Wolf contact breaks and any ongoing healing from Food ends.; Spend one Bandage if available, otherwise one Food if available, otherwise nothing. The chat reports the cost.; Discovered signs, completed actions, Predator Defeat progress, XP, level and essential equipment are not reset.; Returning does not claim or refill the emergency cache. | implemented |
| TR-player-earn-combat-xp | Contribute damage to a defeated opponent worth XP | Active Player → Active Player | Player | The opponent is defeated with a positive XP reward and the Player dealt some of the recorded damage. | The Player receives a share proportional to recorded damage, rounded to the nearest whole XP with a minimum of one.; No XP is granted just for landing a hit or defeating a zero-XP opponent. | implemented |
| TR-player-level-up | Reach the next XP threshold | Active Player → Active Player | Player | Awarded XP brings the total for the current level up to or beyond the threshold. | Level increases automatically, and XP above the threshold carries over. The first threshold is 100 XP and the threshold from Level 2 to Level 3 is 150 XP.; After the level-up is processed, Strength, Dexterity, Intelligence and Vitality increase by one, maximum health is recalculated and health is restored to full.; If a single update crosses multiple thresholds, the level advances for each threshold but the base stat increase is applied once for that update. | implemented |
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Flöde: [Reduce the immediate Wolf threat](../flows/forest-crisis-wolf-defeats.md) (`FLOW-forest-crisis-wolf-defeats`)
- Flöde: [Continue after a Defeat](../flows/player-defeat-recovery.md) (`FLOW-player-defeat-recovery`)
- Flöde: [Attack with the Player's melee swing](../flows/player-melee.md) (`FLOW-player-melee`)
- Flöde: [Earn XP and level up in Forest Crisis](../flows/player-progression.md) (`FLOW-player-progression`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
- Feature: Player movement and melee (`FEAT-player-movement-melee`)
<!-- generated:related:end -->

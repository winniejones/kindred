# Feature map

Feature → flöden → övergångar → roller.

## Översikt

<!-- generated:overview:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart LR
  FEAT_forest_crisis_greybox["Forest Crisis greybox"]
  FLOW_forest_crisis_conclusion("Conclude Forest Crisis and receive the crisis reward")
  FEAT_forest_crisis_greybox --> FLOW_forest_crisis_conclusion
  FLOW_forest_crisis_free_text("Continue a conversation in free text")
  FEAT_forest_crisis_greybox --> FLOW_forest_crisis_free_text
  FLOW_forest_crisis_investigate("Hear the Shepherd's report and examine the trail")
  FEAT_forest_crisis_greybox --> FLOW_forest_crisis_investigate
  FLOW_forest_crisis_wolf_defeats("Reduce the immediate Wolf threat")
  FEAT_forest_crisis_greybox --> FLOW_forest_crisis_wolf_defeats
  FLOW_player_defeat_recovery("Continue after a Defeat")
  FEAT_forest_crisis_greybox --> FLOW_player_defeat_recovery
  FLOW_player_progression("Earn XP and level up in Forest Crisis")
  FEAT_forest_crisis_greybox --> FLOW_player_progression
  FLOW_player_recovery_supplies("Heal and replenish recovery supplies")
  FEAT_forest_crisis_greybox --> FLOW_player_recovery_supplies
  FLOW_wolf_encounter_retreat("Recognize and break Wolf contact")
  FEAT_forest_crisis_greybox --> FLOW_wolf_encounter_retreat
  FEAT_sidebar_minimap["Minimap placeholder"]
  FLOW_sidebar_minimap("View the minimap placeholder")
  FEAT_sidebar_minimap --> FLOW_sidebar_minimap
  FEAT_sidebar_options["Options"]
  FLOW_sidebar_options("Open and close Options")
  FEAT_sidebar_options --> FLOW_sidebar_options
  FEAT_game_chat["Local game chat"]
  FLOW_game_chat("Enter and read local chat")
  FEAT_game_chat --> FLOW_game_chat
  FEAT_player_movement_melee["Player movement and melee"]
  FLOW_player_melee("Attack with the Player's melee swing")
  FEAT_player_movement_melee --> FLOW_player_melee
  FLOW_player_movement("Walk through the Forest Crisis map")
  FEAT_player_movement_melee --> FLOW_player_movement
```
<!-- generated:overview:end -->

## Tabell

<!-- generated:table:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
| Feature | Status | Ingång | Flöden | Övergångar | Roller | Källor |
|---|---|---|---|---|---|---|
| Forest Crisis greybox (`FEAT-forest-crisis-greybox`) | implemented | ./gradlew :game:run | [Conclude Forest Crisis and receive the crisis reward](flows/forest-crisis-conclusion.md) (`FLOW-forest-crisis-conclusion`), [Continue a conversation in free text](flows/forest-crisis-free-text.md) (`FLOW-forest-crisis-free-text`), [Hear the Shepherd's report and examine the trail](flows/forest-crisis-investigate.md) (`FLOW-forest-crisis-investigate`), [Reduce the immediate Wolf threat](flows/forest-crisis-wolf-defeats.md) (`FLOW-forest-crisis-wolf-defeats`), [Continue after a Defeat](flows/player-defeat-recovery.md) (`FLOW-player-defeat-recovery`), [Earn XP and level up in Forest Crisis](flows/player-progression.md) (`FLOW-player-progression`), [Heal and replenish recovery supplies](flows/player-recovery-supplies.md) (`FLOW-player-recovery-supplies`), [Recognize and break Wolf contact](flows/wolf-encounter-retreat.md) (`FLOW-wolf-encounter-retreat`) | `TR-forest-crisis-mixed-ready`, `TR-forest-crisis-balance-ready`, `TR-player-start-melee`, `TR-wolf-defeat`, `TR-forest-crisis-first-wolf`, `TR-forest-crisis-combat-ready`, `TR-forest-crisis-third-wolf`, `TR-player-defeat`, `TR-player-recover-at-safe-place`, `TR-player-earn-combat-xp`, `TR-player-level-up`, `TR-wolf-warn`, `TR-wolf-pursue`, `TR-wolf-break-contact`, `TR-wolf-return-home`, `TR-wolf-break-contact-by-distance` | Player | game/build.gradle:6, game/src/main/java/com/kindred/GameMain.java:123, game/src/main/java/com/kindred/GameMain.java:151 |
| Minimap placeholder (`FEAT-sidebar-minimap`) | implemented | Desktop sidebar, above Player stats | [View the minimap placeholder](flows/sidebar-minimap.md) (`FLOW-sidebar-minimap`) |  | Player | engine/src/main/java/com/kindred/engine/ui/widgets/SidebarWidget.java:57, engine/src/main/java/com/kindred/engine/ui/panels/MinimapPanel.java:10 |
| Options (`FEAT-sidebar-options`) | implemented | Options / Desktop sidebar | [Open and close Options](flows/sidebar-options.md) (`FLOW-sidebar-options`) |  | Player | engine/src/main/java/com/kindred/engine/ui/widgets/SidebarWidget.java:78, engine/src/main/java/com/kindred/engine/ui/widgets/SidebarWidget.java:101, engine/src/main/java/com/kindred/engine/ui/widgets/SidebarWidget.java:170 |
| Local game chat (`FEAT-game-chat`) | implemented | Desktop chat panel; Ctrl+Enter or click the input field | [Enter and read local chat](flows/game-chat.md) (`FLOW-game-chat`) |  | Player | engine/src/main/java/com/kindred/engine/ui/layout/DefaultGameUILayout.java:39, engine/src/main/java/com/kindred/engine/ui/widgets/ChatWidget.java:26, game/src/main/java/com/kindred/GameMain.java:519 |
| Player movement and melee (`FEAT-player-movement-melee`) | implemented | Desktop playfield; WASD, arrows and Space | [Attack with the Player's melee swing](flows/player-melee.md) (`FLOW-player-melee`), [Walk through the Forest Crisis map](flows/player-movement.md) (`FLOW-player-movement`) | `TR-player-start-melee` | Player | engine/src/main/java/com/kindred/engine/entity/systems/PlayerInputSystem.java:52, game/src/main/java/com/kindred/GameMain.java:497 |
<!-- generated:table:end -->

## Spårbarhet

<!-- generated:trace:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
### Forest Crisis greybox (`FEAT-forest-crisis-greybox`)

| Del | Referenser |
|---|---|
| Komponenter | `GameMain`, `ForestCrisisGreybox`, `ForestCrisisWolfEncounter`, `ForestCrisisState`, `ForestCrisisRecoveryResources`, `ForestCrisisResourceInput`, `ExperienceSystem`, `StatCalculationSystem`, `PlayerStatsPanel` |
| Tester | `ForestCrisisGreyboxTest`, `ForestCrisisGreyboxLevelTest`, `ForestCrisisWolfEncounterTest`, `ForestCrisisWolfAttackTest`, `ForestCrisisStateTest`, `ForestCrisisRecoveryResourcesTest`, `ForestCrisisResourceInputTest` |
| Verifiering | `Static source review; listed tests and desktop playtest not run`, `docs/playtests/forest-crisis-greybox.md` |

### Minimap placeholder (`FEAT-sidebar-minimap`)

| Del | Referenser |
|---|---|
| Komponenter | `DefaultGameUILayout`, `SidebarWidget`, `MinimapPanel`, `UIPanel` |
| Verifiering | `Static source review; desktop display not checked in a running game` |

### Options (`FEAT-sidebar-options`)

| Del | Referenser |
|---|---|
| Komponenter | `GameMain`, `DefaultGameUILayout`, `SidebarWidget`, `UIWindowPanel`, `UIButton` |
| Verifiering | `Static source review; Options not opened in a running game` |

### Local game chat (`FEAT-game-chat`)

| Del | Referenser |
|---|---|
| Komponenter | `GameMain`, `DefaultGameUILayout`, `ChatWidget`, `UITextInput`, `UIChatDisplay`, `Keyboard` |
| Verifiering | `Static source review; focus, submission, history and the held-key risk were not exercised in a running game`, `docs/reviews/ui-foundations-review.md` |

### Player movement and melee (`FEAT-player-movement-melee`)

| Del | Referenser |
|---|---|
| Komponenter | `Keyboard`, `PlayerInputSystem`, `CollisionSystem`, `MovementSystem`, `CombatSystem`, `AnimationSystem`, `CameraSystem` |
| Verifiering | `Static source review; movement, collisions and melee were not exercised in a running game` |
<!-- generated:trace:end -->

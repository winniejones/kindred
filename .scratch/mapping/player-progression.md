# Player progression mapping notes

- Scope: `ENT-player` progression. The map uses the same Player as the previously mapped recovery flow.
- `GameMain.java:283`, `ExperienceComponent.java:10–15` and `PlayerStatsPanel.java:174–181` give the initial Level 1 and XP 0 / 100 display.
- `CombatSystem.java:115–135` records actual Player damage and emits a defeat with a reward if configured. `ExperienceSystem.java:39–48,66–94` skips zero XP, splits positive rewards by recorded damage and applies any crossed thresholds, retaining surplus XP.
- `GameMain.java:190–218,384,653` distinguishes the map-marker-only prototype enemy worth 15 XP from the manually spawned zero-XP Wolves. `MapLoader.java:40–53` defines marker colors. The read image `forest_crisis_greybox_map.png` shows a single red spawn marker; `ForestCrisisGreyboxLevelTest.java:21–37` asserts that the current resource contains exactly one spawn and it is a Player. The test was not run.
- The game processes `ExperienceSystem` before `StatCalculationSystem` (`GameMain.java:505–506`). Repeated events for one Player in the same update replace each other by type (`EntityManager.java:55–59`); the stat system therefore applies a single increase (`StatCalculationSystem.java:33–68`) while the XP loop can cross multiple thresholds.
- The level handler recalculates derived stats and restores health; it does not offer a choice. `SidebarWidget.java:85–99` constructs an empty Skills window. The actual melee damage read in `CombatSystem.java:97–98` comes from the attack, not the derived attack-power field.
- Neither the test suite nor the desktop playtest was run for this mapping.

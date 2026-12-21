# Player mapping notes

- Scope: `ENT-player` in the Forest Crisis greybox, limited to Defeat and recovery. No claims about saving between sessions or general inventory equipment.
- `CombatSystem.java:126–179` sets the defeated state and removes attack and collision capabilities. `GameMain.java:501–503` captures the previous essentials and recovers the Player in the same update. `ForestCrisisRecoveryResources.java:77–121` alters the same character without replacing XP, level or crisis progress, and restores the missing capabilities.
- `ForestCrisisRecoveryResources.java:150–165` applies the Bandage/Food/none priority and cancels ongoing Food healing. `GameMain.java:741–746` reports the recovery and recalculates Wolf contact from the new position.
- `ForestCrisisRecoveryResources.java:37–74` has no full-health guard; `HealthComponent.java:64–71` caps actual healing. Treat use at full health as implemented, not a discrepancy, since the spec does not prohibit it.
- The cache is claimed separately via `GameMain.java:595–604` and `ForestCrisisRecoveryResources.java:124–131`. Recovery neither claims it nor clears its claimed flag.
- Test source references: `ForestCrisisRecoveryResourcesTest.java:107–267`, `ForestCrisisResourceInputTest.java:14–24`. Neither tests nor the desktop playtest were run for this mapping.

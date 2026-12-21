# Forest Crisis mapping notes

- Scope: `ENT-forest-crisis`, the greybox entry and outcome readiness; not the Player, Wolf, or recovery-resource lifecycles.
- Runtime entry: `game/build.gradle:6`; the map, state and encounter are wired in `GameMain.java:123–156`. Actual world interaction uses `GameMain.java:588` and `ForestCrisisGreybox.java:125`, not the separate introduction-path methods for hearing the report, reaching the farm or inspecting the trail.
- `ForestCrisisState.java:45` computes readiness on demand. A repository search for `evaluateOutcomeReadiness`, `markAlternativeLoggingArea` and `restoreDamagedGrove` found no callers under production Java sources. `recordPredatorDefeat` does have a runtime caller, via `GameMain.java:719` and `ForestCrisisWolfEncounter.java:79`.
- `GameMain.java:519` echoes submitted chat text; there is no runtime reference to `ElderInterpretationDialogue` and the Shepherd interaction calls only `openingLine()`.
- `ForestCrisisStateTest` and `ForestCrisisWolfEncounterTest` provide source-level examples of the readiness conditions, not evidence that the game finalizes the outcome. Neither tests nor the desktop playtest were run for this mapping.

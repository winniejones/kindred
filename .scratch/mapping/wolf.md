# Wolf mapping notes

- Scope: `ENT-wolf` in the Forest Crisis greybox, not the general combat engine or intended future ecology.
- `ForestCrisisGreybox.java:19–44` authors the shared Threat Zone and the Safe Place plus three sets of per-Wolf areas. `ForestCrisisWolfEncounter.java:33–63` tracks independent states and emits at most one encounter message per update. `GameMain.java:683–717` is the runtime attack gate; the encounter's `canAttackPlayer` is not used by that loop.
- `ForestCrisisWolfEncounter.java:122–127` clamps pursuit to the shared Threat Zone, not to the Wolf's home area. `ForestCrisisWolfEncounterTest.java:84–116` describes pursuit outside its own areas. The expected home-area confinement in `docs/playtests/forest-crisis-greybox.md:39` does not match that rule.
- `ForestCrisisWolfEncounter.java:33–46,106–135` shows that returning advances only while the Player is outside the Threat Zone or in the Safe Place. The first return step clamps to the home area and can move a Wolf farther than one normal step. Re-entry before the return completes pauses it.
- The spec (`docs/specs/forest-crisis-vertical-slice.md:40,43–45,160`) describes sound/movement/environmental cues and a distance-based escape. `GameMain.java:814,834` shows text and outlines; no audio call is wired on warning. Pursuit has no distance-based exit.
- Neither the test suite nor the desktop playtest was run for this mapping.

# Rendering experiment gate

Keep Java2D playable on master. Defer camera projection, four-way rotation, movement granularity, floors, asset pipeline and final style. The [UI plan](ui.md) proceeds independently.

## Ready to branch when

- [ ] A small Forest Crisis fixture contains a path, trees, a building, an NPC, an enemy and an interactable object. Record initial state, seed, tick sequence and a reproducible route.
- [ ] Replay movement, interaction, dialogue and combat without a window. Compare positions, health, progression and relevant world flags with the Java2D run at the same ticks.
- [ ] Gameplay state can be read without loading sprite sheets or creating a graphics context. Presentation resolves visuals from stable IDs and animation state. Document any remaining dependencies.
- [ ] Screen input is translated to world intentions at the client boundary. Round-trip a known position through the camera and verify hits after scaling. UI captures and modal dismissal remain independent of world projection.
- [ ] Archive the baseline commit SHA, fixture, machine, JDK, output size, screenshots, frame-time samples and time spent producing the representative assets.

Do not require a second renderer to meet this gate. A small adapter for the fixture is sufficient. Keep the first map flat. A bridge and an underpass can be an isolated visibility study later, without committing the simulation to a floor model.

## Controlled comparison

Branch from the recorded SHA. Use current Java2D as the control. Start with one alternative, such as a 3D environment with sprite characters. Only add a pixel-rendered 3D character variant if it answers an outstanding question. Use original assets and a comparable on-screen character size near 32 logical pixels.

| Question | Repeatable check |
| --- | --- |
| Can players read the scene? | Compare matched stills and movement clips. Walk behind the house and trees. Check silhouettes, occlusion, jitter and text readability. |
| Does rotation help? | If implemented, try four 90-degree views. Repeat the same world actions and confirm that camera changes do not reveal hidden game data or change action results. |
| What does content cost? | Time one equipment change and one house variation, including export and corrections. Record which assets can be reused. |
| What does it cost at runtime? | Use the same hardware, resolution, warm-up, route, visible population and sampling window. Compare median and p95 frame time, memory and stalls. |
| What needs rewriting? | List touched gameplay, UI, tooling and asset code. Explain differences in the replay before attributing results to rendering. |

Record the evidence and remaining unknowns in a review. Keep Java2D if the alternative has no demonstrated benefit worth its production and maintenance cost. If the result is inconclusive, isolate the next question. Merge useful independent improvements separately from disposable prototypes.

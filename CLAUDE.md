# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
./gradlew build                          # Build all modules
./gradlew :game:run                      # Run the game
./gradlew test                           # Test all modules
./gradlew :game:test                     # Test game module only
./gradlew :game:test --tests 'com.kindred.game.forest.ForestCrisisStateTest'  # Single test
./gradlew visualTest                     # Visual snapshot comparison (ui-playground)
./gradlew updateVisualSnapshots          # Regenerate committed PNG snapshots
```

There is no separate lint, formatter, or CI config. Gradle compile + test is the verification path.

## Architecture

### Module Structure

- **`engine`** — Core ECS framework, 18 systems, 31 components, rendering, input, level loading, and UI framework
- **`game`** — Game logic: `GameMain`, Forest Crisis vertical slice, dialogue, NPC text, and entity spawning
- **`ui-core` / `ui-java2d` / `ui-kindred`** — Layered UI framework (abstractions → Java 2D renderer → game-specific components)
- **`ui-playground`** — Standalone app for developing and visually testing UI components in isolation
- **`networking` / `tools`** — Placeholder modules (no logic)

### Entity-Component-System (ECS)

The engine uses a hand-rolled ECS:
- **`EntityManager`** stores components keyed by `(entityId, componentClass)` and provides `createEntity`, `addComponent`, `getEntitiesWith`, etc.
- **Components** are pure data (`PositionComponent`, `HealthComponent`, `SpriteComponent`, etc.)
- **Systems** implement `com.kindred.engine.entity.core.System#update(float deltaTime)` and are constructed and ordered manually

### GameMain as Orchestrator

`game/src/main/java/com/kindred/GameMain.java` (~1200 lines) is the single wiring point: it creates the Swing window, loads assets, constructs all systems, spawns entities, and runs the fixed-step game loop (60 UPS). **System update order is hard-coded here** — combat, XP, collision, movement, animation, and UI behavior all depend on that order. Any change to game timing or sequence logic must account for it.

### Level and Asset Loading

- Levels are image-driven: `MapLoader` reads `/assets/level/spawn_map.png` and maps ARGB pixel colors to `Tile` types and spawn points
- Assets load from classpath: `/assets/sprites/player.png` via `AssetLoader`
- Runtime assets live under `engine/src/main/resources/assets/`

### Forest Crisis Vertical Slice

The game module's primary content is the Forest Crisis — a 10–15 minute narrative/exploration/combat experience. Key classes:

- `ForestCrisisState` — tracks predator defeats and balance actions; drives `OutcomeReadiness` (NONE, COMBAT, MIXED, BALANCE)
- `ForestCrisisWolfEncounter` — wolf state machine (Home → Warning → Pursuing → Returning → Defeated)
- `ForestCrisisGreybox` — greybox level layout and marker positions
- `IntentClassifier` + `DialogueContext` — maps player free-text input to a `DialogueIntention`

### UI System

`ui-core` provides layout and component abstractions (`UIComponent`, `UIPanel`, `UIButton`, `UIProgressBar`, etc.) independent of renderer. `ui-java2d` provides the Java 2D rendering backend. `ui-kindred` has game-specific components. `UIManager` in `engine` handles component lifecycle and is updated each tick by `GameMain`.

## Repo Quirks

- **Lombok**: used in `engine` and `game` as `compileOnly` + `annotationProcessor`. Do not remove annotation processing in Gradle config changes.
- **Logging**: `engine/src/main/resources/logback.xml` sets root level `DEBUG`, so `:game:run` output is intentionally verbose.
- **Java 21**: toolchain is pinned via `gradle.properties` → `org.gradle.java.home=/usr/lib/jvm/java-21-openjdk-amd64`.

## Domain Language

`CONTEXT.md` defines the authoritative game vocabulary (Wolf, Forest Crisis, Defeat, Dialogue Intention, Outcome Readiness, etc.) and what to avoid for each term. Consult it when working on dialogue, NPC behavior, crisis logic, or naming new concepts to stay consistent with the design language.

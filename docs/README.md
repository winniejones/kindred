# Kindred documentation

Start with the [domain glossary](../CONTEXT.md) for what Kindred is and how the project names its concepts. The [behavior model](model/) is the source of truth for mapped behavior; the [feature map](feature-map.md) links to generated flows and code references.

## What is mapped

| Area | Read first |
|---|---|
| Forest Crisis (`ENT-forest-crisis`) | [Scenario rules](domain/forest-crisis.md), [opening and trail](flows/forest-crisis-investigate.md), [free-text responses](flows/forest-crisis-free-text.md), [crisis conclusion](flows/forest-crisis-conclusion.md) |
| Player (`ENT-player`) | [Movement and collision](flows/player-movement.md), [melee](flows/player-melee.md), [Defeat and recovery](flows/player-defeat-recovery.md), [supplies](flows/player-recovery-supplies.md), [XP and Level](flows/player-progression.md) |
| Wolves (`ENT-wolf`) | [Encounter states](domain/wolf.md), [warning and retreat](flows/wolf-encounter-retreat.md), [defeats and crisis progress](flows/forest-crisis-wolf-defeats.md) |
| Desktop game UI | [Minimap placeholder](flows/sidebar-minimap.md), [Options](flows/sidebar-options.md), [local chat](flows/game-chat.md) |

This is a static map of the local desktop Forest Crisis greybox and the game UI above. The linked flows distinguish playable behavior from internal rules and discrepancies. It is not a map of the separate UI Playground or every engine path, and it does not replace a live playtest.

## Try it or read why

- [Run and playtest the greybox](playtests/forest-crisis-greybox.md). The playtest describes expected behavior; use the model for source-traced behavior.
- [Read the Forest Crisis specification](specs/forest-crisis-vertical-slice.md) for intended outcomes and scope, and [the ADRs](adr/) for design decisions.
- [Read the UI architecture](architecture/kindred-ui.md), [Playground architecture](architecture/playground.md) and [UI roadmap](roadmap/ui.md) for the UI implementation and future work.

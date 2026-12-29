# Kindred UI delivery plan

Start with the [foundation review](../reviews/ui-foundations-review.md). The goal is to use the same accessible, composable Java view in Playground and the game. Keep world rendering choices open. This plan orders work across modules. The [Playground backlog](../architecture/playground.md) defines catalog features.

## Delivery order

| Step | Scope | Exit check |
| --- | --- | --- |
| 0 · Reviewed | Capture findings and distinguish observed failures from integration risks. | R1–R6 have verification steps. No runtime change. |
| 1a · Complete | Fix R2 in a focused change. Commit failing cases before adjusting focus reconciliation. | Disable, collapse, restore, suspend and update behind a modal. Exactly one eligible control has focus when active and populated. No duplicate activation. |
| 1b · Complete | Resolve R3 and R4 separately. | Verify constrained bounds, long strings and an open modal across resize. Include pointer and keyboard tests. |
| 2 · Complete | Finish Playground P2 using one button and Skills first. Put usage, owning source, properties, events, keys and accessibility notes alongside examples. Extend to every registered ID. | Build a second consumer from the example. Test missing documentation and ensure help does not leak keys into the preview. |
| 3a · Desktop check pending | Input routing and shared viewport implemented. Run the [desktop checks](../architecture/game-input.md) before enabling Skills by default. | Verify press ownership, scale, modal blocking, chat, focus loss and legacy coexistence in game. |
| 3b · Architecture reviewed, desktop pending | Shared Skills view with sample Tracking and opt-in game XP implemented. R5 verified for the preview. See the [integration checkpoint](../reviews/ui-game-integration.md). Legacy remains the default. | Both hosts render the same view. Real values update without losing focus, scroll or selection. No sample commands reach game state. |
| 3c · Warm desktop performance confirmed | Playground and the [docked game preview](../architecture/game-input.md#docked-sidebar-preview) share PanelStack. Desktop feedback confirmed the interactions and improved performance after the terrain optimization. Keep the default rollout gated on the remaining parity checks. See the [performance comparison](../reviews/sidebar-performance.md). | Verify settings changes, player reassignment and reopening. Remove the legacy equivalent only after parity. |
| 3d · Player stats in preview | Shared HP, XP and level view in Playground and the docked preview. [Desktop checklist](../architecture/game-input.md#docked-sidebar-preview). | Confirm damage, healing, level changes, XP units, keyboard focus and warm frame times. Decide on the default before removing legacy widgets. |
| 4 | Trace dependencies between simulation, input, camera, assets and drawing. Isolate only what prevents a headless scenario. | Run the same scripted scenario without creating a window and with the current renderer. |
| 5 | Record the playable reference scene and baseline. | Meet the [experiment gate](rendering-experiments.md) before branching. |

A P0 finding gates the first game change. It need not block isolated UI work. If the held-key issue disrupts current play, address it separately before step 2.

## State and accessibility contract

- UI owns hover, focus, selection, scroll and pending gestures. Keep the stage and controls alive across value updates. Recompute bounds when text metrics or geometry change.
- The presenter maps current data to display values and forwards intentions. The game validates actions locally today. A future server can validate them without owning the UI. Do not add a transport dependency to views.
- In Playground exercise pending, accepted, rejected and late responses. Close and reopen for another player before a response arrives. Ignore stale results, prevent duplicate submissions and preserve focus on rejection. No live network required.
- Keep ECS access, command validation and localization lookup outside ui-core. Use [stable text keys](../adr/0002-localizable-player-facing-text.md). Preserve [typed dialogue](../adr/0003-intent-based-free-text-dialogue.md) when migrating chat.
- Verify names, roles, values, disabled states, visible focus, traversal, restoration and pointer parity. Keep platform accessibility and screen reader verification explicit follow-up work.

## Review cadence

After focus fixes, the first shared view and each subsequent migration, record what broke, what can be simplified, what has two consumers and what still lacks evidence. Link tests and before/after images for visual changes. Include R6 measurements if proposing optimization. Update the backlog and record durable decisions in an ADR once agreed.

Keep the existing Java composition style while testing small convenience methods against a real view. Defer a general DSL, new layers of bindings and speculative backends. Drive new primitives from the next consumer.

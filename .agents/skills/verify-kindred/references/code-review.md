# Reviewing game code

Look for these in the diff, then try to reproduce with `probe.py -c`:

- **Update order.** `GameMain.update` fixes the order: input, AI, wolves, interaction, combat, recovery, XP, stats, food, collision, movement, cleanup, camera, animation, UI. A moved or new system reads values from this tick or the previous one depending on its place.
- **Time.** Durations use `deltaTime`. Movement speed is whole pixels per tick. Mixing them changes the speed.
- **Two threads.** Key and mouse listeners run on the event thread and the game loop on `GameThread`. State that both touch can race; the probe cannot show it, so report it as `risk`.
- **Focus.** New keys must be ignored while the chat has focus and while the player is dead. A key that is released during focus must not stay held.
- **Once-only effects.** Defeats, the emergency cache and discovered signs must not count twice when a key repeats (`hold E 60 repeat`) or when a dead entity stays for several ticks.
- **Entity lifetime.** `getComponent` returns null after an entity is destroyed. `getEntitiesWith` has no stable order.
- **Distances.** The game measures from the hitbox centre, not from `PositionComponent`. Mixing them shifts ranges by about 15 to 22 pixels.
- **Text.** Player-facing strings go through `PlayerTextKey`, not literals (ADR 0002).
- **Outcome rules.** Nonviolent outcomes stay possible (ADR 0001).

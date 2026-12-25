# Game input and desktop verification

[GameInput](../../game/src/main/java/com/kindred/GameInput.java) queues immutable event values from AWT. The game loop drains them before Keyboard.update and player actions. The game thread owns the retained stage and legacy panels after startup. The optional input check is installed before the loop starts.

A visible retained panel owns keyboard input. Escape dismisses one modal or closes the panel. Outside presses are blocked by a modal. Outside a non-modal diagnostic panel the press dismisses the panel and reaches the legacy UI. The Skills preview consumes the dismissal press and release. A subsequent click can activate the underlying control. Backgrounds and disabled controls inside the panel block clicks. Primary presses keep their owner through release. Legacy edges are dispatched separately with zero elapsed time so a quick click cannot collapse into one polling frame. The usual simulation update still advances the legacy UI once per tick.

Chat cancels held world keys on entry. Repeats cannot transfer a held key between owners. Typing can repeat within chat, except Enter. The game processes each submission before the next queued key. Losing window focus cancels pending gestures. The window continues simulating while input is captured.

[GameViewport](../../game/src/main/java/com/kindred/GameViewport.java) draws the logical buffer over the canvas and maps pointer positions back using independent horizontal and vertical ratios. Coordinates outside the surface map to -1. Camera transforms belong downstream of this mapping.

## Desktop checks before enabling Skills by default

Use JDK 21. Run the following from the repository root.

```sh
./gradlew :game:test :engine:test :ui-core:test :ui-playground:check
./gradlew :game:run --args="--ui-input-check"
```

1. Try the sidebar through the open dialog. No legacy control should react. Tab to Advance and press Enter. The dialog closes and the counter reaches one.
2. Hold Space on Advance, switch applications and release. On return the counter must be unchanged. Drag a press outside and release over chat. Neither control should activate.
3. Restart with the flag. Hold Escape. The first press closes only the dialog. Release and press again to dismiss the panel. Confirm Skills and Options still toggle.
4. Hold W and focus chat with Ctrl+Enter. Release W, submit a line and return using Escape. Check for one echo and no movement. Repeat with Space and mouse focus. Check that E, B and F type without using resources or interacting.
5. Launch normally without the flag. Check the edges of chat and sidebar controls at the configured display scale. The diagnostic panel must be absent.

The input check uses developer-only local data. The default game uses the legacy Skills window. Test the [Skills preview](../reviews/ui-game-integration.md) in a separate run. The diagnostic panel is excluded from gameplay and localization content.

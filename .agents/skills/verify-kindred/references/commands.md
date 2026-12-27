# Probe commands

One command per line in a scenario file, or separated by `;` with `-c`. `#` starts a comment line. Coordinates are game pixels: the window is 900x500, shown at double size.

| Command | Does |
|---|---|
| `press E`, `press CTRL+ENTER` | Tap a key. Names are the `KeyEvent.VK_` names: `SPACE`, `ESCAPE`, `BACK_SPACE`, `LEFT` |
| `hold D 60` | Hold for 60 ticks. Add `repeat` to imitate the operating system's key repeat |
| `down D`, `up D` | Press and release separately, for overlapping keys |
| `type hello` | Type characters. Focus the chat first |
| `click "Options"`, `click "X" in "Options"`, `click chat-input`, `click 300 100` | Mouse click |
| `mouse 740 235` | Move the pointer, for hover |
| `tick 60`, `wait 5` | Let the game run for ticks or seconds |
| `walk trail`, `walk 560 440`, `walk wolf-1 within 40` | Walk there with the arrow keys around solid tiles. It does not avoid wolves. Places: `start`, `shepherd`, `farm`, `aftermath`, `trail`, `safe-place`, `wolf-1` to `wolf-3` |
| `until wolf-1.state == PURSUING within 600` | Run until true. Stops the script if it never happens |
| `expect player.hp below 110` | Check. Operators: `== != above below contains lacks`, and in scenario files also `< <= > >=`. With `-c`, use the words: the review roles may not run a command that contains ` > ` |
| `save hp0 player.hp`, then `expect player.hp below $hp0` | Compare with an earlier value |
| `state`, `state wolf-1` | Print all state, or the keys with that prefix |
| `shot name` | Save a screenshot |
| `ui` | Print the visible UI components with position and size |
| `check-ui` | Measure containment, overlap, clipped text, target size and contrast. `expect ui.issues == 0` makes it a check |
| `teleport trail`, `set hp 20` | Setup shortcuts, listed in the report |

State keys: `player.*` (position is the hitbox centre, which the game measures from), `wolf-N.*`, `supplies.*`, `crisis.*`, `chat`, `chat.*`, `window.<title>.open`, `button.<text>.toggled`. Run `state` to see them all.

A click or key needs a tick before the effect shows; `press`, `click` and `type` already include it.

If the probe reports a missing field, `GameMain` was refactored: update the names in `scripts/KindredProbe.java`. That is a probe problem, not a game bug.

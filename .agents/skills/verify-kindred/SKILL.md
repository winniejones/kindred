---
name: verify-kindred
description: Use when verifying, reviewing or reproducing anything in the Kindred game client - gameplay, combat, wolves, supplies, chat, sidebar, HUD, screenshots, or a bug report. Runs the real game without a window, plays scripted input, checks game state and saves screenshots. For verifier, ui-reviewer and reviewer; there is no web frontend or browser here.
---

# Verify Kindred

Kindred is a Java 2D desktop game. Do not look for a browser, a dev server or pnpm. Run every command from the root of the checkout under test.

| Question | Command |
|---|---|
| Do the unit tests pass? | `./gradlew test` |
| Did a Playground component change visually? | `./gradlew visualTest`; differences land in `ui-playground/build/reports/visual/` |
| Does the game behave as before? | `python3 .agents/skills/verify-kindred/scripts/probe.py all` |
| Does one flow work? | `python3 .agents/skills/verify-kindred/scripts/probe.py wolf-retreat chat` |
| What happens if I do this? | `python3 .agents/skills/verify-kindred/scripts/probe.py -c "walk shepherd; press E; state chat; shot shepherd"` |
| Does the real window start and keep 60 updates per second? | `python3 .agents/skills/verify-kindred/scripts/probe.py window` (opens a window for a few seconds, needs a display) |

Never run `updateVisualSnapshots` to make a check pass. It overwrites the approved images.

## The probe
`probe.py` compiles the current code and drives the unmodified `GameMain` through its own key and mouse listeners, one tick (1/60 s) at a time. The same script gives the same result every run. Commands and state keys: `references/commands.md`.

- Exit 0 is `PASS`. Exit 1 is `FAIL`: an expectation failed, or the game threw or logged an error. Exit 2 is `ERROR`: nothing was verified, so report `blocked`, never `done`.
- Screenshots, transcript and game log are in the `out=` directory under `build/playtest/`. Open the PNG files with the read tool. A passing state check does not show that the screen looks right.
- Quote the `RESULT` line and the failing lines as evidence.
- `teleport` and `set hp` are shortcuts for setup. The report lists them. They never prove that a player can reach that situation.

## Verify a change
1. Find the affected flows in `docs/feature-map.md`, and read their `docs/model/flows/*.yaml`. `status: discrepancy` and `errors:` describe known differences; do not report them as new.
2. Run `./gradlew test` and `probe.py all`.
3. Turn each acceptance criterion into a `-c` command that would fail if the change were missing. Include one step where the action should not work: out of range, no supplies, chat focused.
4. Look at a screenshot for everything the player sees.
5. Run `window` when the change touches the game loop, threads, input listeners or rendering. Run it alone; other load lowers its frame rate.

## By role
- `verifier`: the steps above. Compare every criterion with evidence.
- `ui-reviewer`: read `references/ui-review.md`.
- `reviewer`: read `references/code-review.md`. Use the probe to turn a suspicion into a `reproduced` finding.

## Scenarios
`probe.py list` shows them; each names the flow it covers. `scenarios/known/` holds confirmed open bugs, which fail until they are fixed; run one by its path. When a bug there is fixed, move the file up one level so `all` guards it.
Read-only roles propose a new scenario in their report instead of writing the file.

## Not covered
Sound, feel, difficulty and fun need a person: list them for a manual playtest with `docs/playtests/forest-crisis-greybox.md`. The offscreen run is single-threaded, so it does not find race conditions between input and the game loop. The Elder dialogue and the Balance actions are not reachable in the game yet; only unit tests cover them.

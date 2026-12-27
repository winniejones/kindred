# Reviewing the game UI

Kindred has two UI layers. The game's HUD (sidebar, chat) is in `engine/.../ui` and is seen with the probe. The new components are in `ui-core`, `ui-java2d` and `ui-kindred`, and are seen in the Playground images under `ui-playground/src/test/visual/expected/<theme>/`. Say which layer a finding concerns.

## Capture
Take a screenshot of each state the change can reach: start, during contact with a wolf, low HP, after a Defeat, chat focused with a draft, chat full of long lines, Skills and Options both open. Start from:

    python3 .agents/skills/verify-kindred/scripts/probe.py -c "shot start; check-ui; click \"Skills\"; click \"Options\"; tick 5; check-ui; shot panels; mouse 744 237; tick 2; shot hover"

## Judge
Measured by `check-ui`: text outside or wider than its container, overlapping controls, click targets under 24x24 screen pixels, contrast under WCAG AA. Confirm each in the screenshot before you report it.

Judge from the screenshots and the play-through:
- **Feedback:** every action gives a visible answer, also when it is refused (no bandages, out of range, already eating).
- **Reading the danger:** HP, wolf state and the Safe Place can be told apart quickly, and not by colour alone.
- **Text:** the whole message is visible, in the chat and on buttons, and stays long enough to read during a fight.
- **Input:** the player can always tell whether keys go to the chat or the character. Escape leaves the chat. Everything reachable by mouse either has a key or is reported as mouse-only.
- **Words:** player-facing text comes from `player_text_en.properties` and uses the terms in `CONTEXT.md`.

Greybox outlines, plain coloured markers and the black minimap are placeholders. Do not report them unless the change was meant to replace them.

## Report
Each finding has the flow or screenshot, what the player experiences, and `reproduced` (with the command), `static` or `risk`. Separate measured problems from taste.

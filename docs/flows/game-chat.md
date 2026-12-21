# Enter and read local chat (`FLOW-game-chat`)

## Syfte

The chat is a shared place for world feedback and text input. See [free-text dialogue](forest-crisis-free-text.md) for the separate question of whether an NPC responds.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Enter a line, return to game controls and understand which recent lines can be read. Status: implemented
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. Type one line. The input appends characters at the end and accepts up to 50; Backspace removes the last character.
2. Press Enter. The game echoes the text as the Player's line (You: in English), clears the field when it processes the submission and leaves focus in the chat.
3. Press Escape or Ctrl+Enter again, or click outside the field, to return keyboard input to the game. Losing focus does not clear an unsubmitted draft.
4. Read the newest lines at the bottom of the chat. It retains at most 15 entries for the session, shared by Player lines and world feedback.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Focus the chat input with Ctrl+Enter or click in the input field."])
  s1["Type one line. The input appends characters at the end and accepts up to 50; Backspace removes the last character."]
  start --> s1
  s2["Press Enter. The game echoes the text as the Player's line (You - in English), clears the field when it processes the submission and leaves focus in the chat."]
  s1 --> s2
  s3["Press Escape or Ctrl+Enter again, or click outside the field, to return keyboard input to the game. Losing focus does not clear an unsubmitted draft."]
  s2 --> s3
  s4["Read the newest lines at the bottom of the chat. It retains at most 15 entries for the session, shared by Player lines and world feedback."]
  s3 --> s4
  goal(["Mål - Enter a line, return to game controls and understand which recent lines can be read"])
  s4 --> goal
  x1["Submitting an empty line still adds the Player prefix to the chat."]
  s4 -.-> x1
  x2["Only entries that fit vertically are shown. Long lines are clipped rather than wrapped, and there is no scrolling back to older entries."]
  s4 -.-> x2
  x3["While focused, new movement and attack key presses go to chat rather than to the Player controls. E, B and F do not perform their world actions. The world simulation keeps running."]
  s4 -.-> x3
  x4["A movement or attack key pressed before focusing chat may stay active if released while chat has focus. The release is not passed to the game controls in this case."]
  s4 -.-> x4
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: Submitting an empty line still adds the Player prefix to the chat.
- Alternativ: Only entries that fit vertically are shown. Long lines are clipped rather than wrapped, and there is no scrolling back to older entries.
- Alternativ: While focused, new movement and attack key presses go to chat rather than to the Player controls. E, B and F do not perform their world actions. The world simulation keeps running.
- Fel: A movement or attack key pressed before focusing chat may stay active if released while chat has focus. The release is not passed to the game controls in this case.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga kända avvikelser.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Feature: Local game chat (`FEAT-game-chat`)
<!-- generated:related:end -->

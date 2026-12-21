# Continue a conversation in free text (`FLOW-forest-crisis-free-text`)

## Syfte

[ADR 0003](../adr/0003-intent-based-free-text-dialogue.md) explains why conversations should respond to what the Player means rather than to fixed dialogue choices.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Receive an NPC response that matches the intent of the entered text. Status: discrepancy
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. Type and submit a chat message.
2. The message is echoed in the chat as the Player's text, without an NPC response.
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Open chat input with Ctrl+Enter during play."])
  s1["Type and submit a chat message."]
  start --> s1
  s2["The message is echoed in the chat as the Player's text, without an NPC response."]
  s1 --> s2
  goal(["Mål - Receive an NPC response that matches the intent of the entered text"])
  s2 --> goal
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Inga särskilda regler.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- **FLOW-forest-crisis-free-text** Continue a conversation in free text: ADR 0003 says that “the game maps the wording to controlled dialogue intentions and dialogue nodes”. The Shepherd and Elder have response logic, but the running game only calls the Shepherd opening line and echoes submitted text without invoking either response handler.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

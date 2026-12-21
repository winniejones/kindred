# Game chat mapping notes

- Scope: the chat in the running desktop game, not a network chat or the separate NPC dialogue classifier.
- `GameMain.java:949–989` toggles focus and routes focused key presses; `UITextInput.java:214–223` handles click focus and blur. `UITextInput.java:107–153` handles append-only input, Backspace, Enter, Escape and retrieval-time clearing. `GameMain.java:519–524` appends the local echo and does not clear focus, despite the comment at line 965.
- Enter reaches two handler calls in `GameMain.java:961–988`. Both write the same pending submission field in `UITextInput.java:118–121`; no claim about interleavings on the running desktop has been made. Changing focus before the game consumes a pending line defers consumption until focus returns (`GameMain.java:519–520`).
- `ChatWidget.java:38–45` configures a capacity of 15 messages. `UIChatDisplay.java:69–83,100–125,136–139` drops the oldest above capacity, draws only the newest entries that fit and has no scrolling or wrapping. The in-game backlog is separate from application logging; `UITextInput.java:121` and `GameMain.java:522` also log submitted text.
- The held-key risk noted in `docs/reviews/ui-foundations-review.md:13–17` is still present in `GameMain.java:998–1003`; `Keyboard.java:21–30,65–79` retains a key until it receives release. This is static evidence, not a reproduced movement session.
- The playback and focus review was static. No desktop session or tests were run for this mapping.

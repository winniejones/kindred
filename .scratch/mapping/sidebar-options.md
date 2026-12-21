# Sidebar Options mapping notes

- Scope: the Options entry in the desktop game (`game/build.gradle:6`; `GameMain.java:180`). The Playground has a different entry point (`ui-playground/build.gradle:8`) and its theme switches do not describe the game panel.
- `DefaultGameUILayout.java:39–56` wires the sidebar toggle. `SidebarWidget.java:101–122,170–192` creates an initially hidden window and rearranges visible panels after toggles. The last panel opened goes below the other one.
- `UIWindowPanel.java:59–81` adds the X and closes the panel. For Options, its callback only clears the launcher toggle (`SidebarWidget.java:102–105`). It does not lay out the remaining stack. If Options was above Skills, Skills remains in its old position until a sidebar toggle runs layout again.
- The Options construction adds no setting controls, and `GameMain.java:492–517` continues to run the simulation before the normal UI update. `docs/roadmap/ui.md:15` describes a future migration check, not an available setting or a stable requirement for empty-window behavior.
- Static review only; the display and click flow were not exercised in a running game.

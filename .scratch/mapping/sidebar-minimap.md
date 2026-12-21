# Sidebar minimap mapping notes

- `DefaultGameUILayout.java:39–51` adds the game sidebar. `SidebarWidget.java:47–65` positions the square above the Player stats.
- `MinimapPanel.java:10–24` supplies only a background; `Const.java:94` makes it black. The inherited update and render paths (`UIPanel.java:73–114`) operate on child components, but no children, map data, marker renderer or minimap interaction are attached.
- `GameMain.java:535–551,834–846` draws Forest Crisis area outlines in the world pass separately from the sidebar UI.
- `README.md:20` mentions a minimap without qualifying it as a placeholder. The spec explicitly excludes minimap markers (`docs/specs/forest-crisis-vertical-slice.md:239`), and HUD migration is proposed in `docs/architecture/kindred-ui.md:111–124`. Record the current placeholder, not a feature discrepancy about missing markers.
- Static review only; the desktop game was not started for this mapping.

# Player movement and melee mapping notes

- Scope: `ENT-player` in the desktop Forest Crisis greybox, not the general-purpose engine or the separate UI Playground.
- `Keyboard.java:21–30` maps WASD, arrows and Space. `PlayerInputSystem.java:52–76` grants two world steps per update on each active axis without normalization. Tile checks run before ordinary movement and reduce the obstructed axis (`CollisionSystem.java:168–245`, `GameMain.java:509–510`).
- Entity collision requires position, velocity and collider and excludes dead entities (`CollisionSystem.java:247–257`). The greybox Shepherd and trail are interaction markers without colliders, and Wolves have colliders for combat but no velocity for this collision pass (`GameMain.java:644–704`). The colored zone outlines are separate world rendering (`GameMain.java:834–846`).
- `PlayerInputSystem.java:79–118` starts a single attack action and a directional slash. `GameMain.java:497–515` runs combat before ordinary Player movement and finishes the slash in animation processing. Walking input can still supply movement in the starting update, because it was handled before the attack state changed. Later updates suppress walking until the effect clears.
- `CombatSystem.java:65–101,183–187` checks radius and eligible targets, not the slash's frame hitboxes or intervening tiles, and removes the attack action after handling it. Starting defaults are 10 damage, 45 world pixels and a 0.5-second cooldown (`GameMain.java:282`).
- `CameraSystem.java:33–66` centers on the Player subject to level bounds. `ForestCrisisGreyboxLevelTest.java:41–87` expresses route and map expectations, not observed keyboard movement, collision or hit outcomes.
- Static review only; no desktop or engine tests were run for this mapping.

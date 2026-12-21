# Behörighetsmatris

Vilka roller som får utföra vilka övergångar.

## Matris

<!-- generated:matrix:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
| Entitet | Övergång | Player | Villkor | Status |
|---|---|:-:|---|---|
| Forest Crisis | Defeat the first Wolf (`TR-forest-crisis-first-wolf`) | ✅ | No previous Predator Defeat or completed Balance action | implemented |
| Forest Crisis | Defeat the second Wolf (`TR-forest-crisis-combat-ready`) | ✅ | Exactly one other Wolf was defeated and no Balance action was completed | implemented |
| Forest Crisis | Defeat the third Wolf (`TR-forest-crisis-third-wolf`) | ✅ | Two other Wolves were defeated and no Balance action was completed | implemented |
| Forest Crisis | Combine a Predator Defeat with one Balance action (`TR-forest-crisis-mixed-ready`) | ✅ | At least one Predator Defeat and exactly one completed Balance action | discrepancy |
| Forest Crisis | Complete the second Balance action (`TR-forest-crisis-balance-ready`) | ✅ | The Alternative Logging Area is marked and the Damaged Grove is restored | discrepancy |
| Player | Start a melee attack with Space (`TR-player-start-melee`) | ✅ | The Player is not already attacking; the cooldown has expired and the slash animation is available. | implemented |
| Player | Take damage that reduces health to zero (`TR-player-defeat`) | ✅ | Damage reduces remaining health to zero | implemented |
| Player | Recover automatically at the Safe Place (`TR-player-recover-at-safe-place`) | ✅ | The Player has a known position and health value. Health is zero or the Player is already marked as defeated. | implemented |
| Player | Contribute damage to a defeated opponent worth XP (`TR-player-earn-combat-xp`) | ✅ | The opponent is defeated with a positive XP reward and the Player dealt some of the recorded damage. | implemented |
| Player | Reach the next XP threshold (`TR-player-level-up`) | ✅ | Awarded XP brings the total for the current level up to or beyond the threshold. | implemented |
| Wolf | Enter a Wolf's warning area (`TR-wolf-warn`) | ✅ | The Player is inside the Threat Zone and outside the Safe Place. | implemented |
| Wolf | Enter or remain in the contact area after the warning (`TR-wolf-pursue`) | ✅ | The Player is in this Wolf's contact area on a later update and remains inside the Threat Zone and outside the Safe Place. | implemented |
| Wolf | Leave the Threat Zone or reach the Safe Place (`TR-wolf-break-contact`) | ✅ | The Player is outside the Threat Zone or inside the Safe Place. | implemented |
| Wolf | Break contact by maintaining distance within the Threat Zone (`TR-wolf-break-contact-by-distance`) | ✅ |  | discrepancy |
| Wolf | Let the Wolf finish returning home (`TR-wolf-return-home`) | ✅ | The Player stays outside the Threat Zone or inside the Safe Place until the Wolf reaches its starting point. | implemented |
| Wolf | Defeat the Wolf in combat (`TR-wolf-defeat`) | ✅ | A known Wolf is reduced to zero health and has not already been counted. | implemented |
<!-- generated:matrix:end -->

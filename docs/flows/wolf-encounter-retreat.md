# Recognize and break Wolf contact (`FLOW-wolf-encounter-retreat`)

## Syfte

Retreat is a way to continue exploring, not a failed fight. This flow shows which boundaries matter when making that choice.

## Vem använder det

<!-- generated:actor:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
Player (`ROLE-player`). Mål: Read the warning, escape pursuit without fighting and let the Wolf return home. Status: discrepancy
<!-- generated:actor:end -->

## Hur det fungerar

<!-- generated:steps:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
1. Enter the yellow warning area. A line appears in the chat before the Wolf pursues → TR-wolf-warn
2. Go into the orange contact area after the warning. The Wolf starts pursuing and can attack if it gets close enough → TR-wolf-pursue
3. Leave the red Threat Zone or reach the green Safe Place. The chat reports that the wolf fell back → TR-wolf-break-contact
4. Stay outside the Threat Zone or inside the Safe Place until the Wolf is back at its starting point → TR-wolf-return-home
<!-- generated:steps:end -->

## Diagram

<!-- generated:diagram:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
```mermaid
flowchart TD
  start(["Approach one of the three Wolves inside the Threat Zone."])
  s1["Enter the yellow warning area. A line appears in the chat before the Wolf pursues - Enter a Wolf's warning area"]
  start --> s1
  s2["Go into the orange contact area after the warning. The Wolf starts pursuing and can attack if it gets close enough - Enter or remain in the contact area after the warning"]
  s1 --> s2
  s3["Leave the red Threat Zone or reach the green Safe Place. The chat reports that the wolf fell back - Leave the Threat Zone or reach the Safe Place"]
  s2 --> s3
  s4["Stay outside the Threat Zone or inside the Safe Place until the Wolf is back at its starting point - Let the Wolf finish returning home"]
  s3 --> s4
  goal(["Mål - Read the warning, escape pursuit without fighting and let the Wolf return home"])
  s4 --> goal
  x1["If the Player goes directly into the orange area, warning still comes first, but pursuit can begin on the next update. There is no separate grace period."]
  s4 -.-> x1
  x2["The Player can leave while still in the warning phase and avoid being pursued."]
  s4 -.-> x2
  x3["Re-entering the Threat Zone outside the Safe Place before the return completes pauses the return. The returning Wolf does not resume pursuit."]
  s4 -.-> x3
  x4["Recovering from a Defeat puts the Player at the Safe Place and breaks active contact."]
  s4 -.-> x4
```
<!-- generated:diagram:end -->

## Regler och undantag

<!-- generated:rules:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Alternativ: If the Player goes directly into the orange area, warning still comes first, but pursuit can begin on the next update. There is no separate grace period.
- Alternativ: The Player can leave while still in the warning phase and avoid being pursued.
- Alternativ: Re-entering the Threat Zone outside the Safe Place before the return completes pauses the return. The returning Wolf does not resume pursuit.
- Alternativ: Recovering from a Defeat puts the Player at the Safe Place and breaks active contact.
<!-- generated:rules:end -->

## Kända avvikelser

<!-- generated:discrepancies:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- **FLOW-wolf-encounter-retreat** Recognize and break Wolf contact: The spec calls for “sound, movement, and warning behavior” at the first encounter and for environmental cues without relying on “heavy UI markers”. The greybox uses colored outlines and chat text for the warning, with no warning sound or Wolf movement at the warning stage.
- **TR-wolf-break-contact-by-distance** Break contact by maintaining distance within the Threat Zone: The spec includes “maintaining enough distance briefly” as a way to break contact. Inside the Threat Zone outside the Safe Place, a pursuing Wolf keeps pursuing without a distance or time check.
<!-- generated:discrepancies:end -->

## Relaterat

<!-- generated:related:start -->
<!-- Genereras från docs/model. Redigera inte för hand. -->
- Övergång: Enter a Wolf's warning area (`TR-wolf-warn`) i [Wolf](../domain/wolf.md) (`ENT-wolf`)
- Övergång: Enter or remain in the contact area after the warning (`TR-wolf-pursue`) i [Wolf](../domain/wolf.md) (`ENT-wolf`)
- Övergång: Leave the Threat Zone or reach the Safe Place (`TR-wolf-break-contact`) i [Wolf](../domain/wolf.md) (`ENT-wolf`)
- Övergång: Let the Wolf finish returning home (`TR-wolf-return-home`) i [Wolf](../domain/wolf.md) (`ENT-wolf`)
- Övergång: Break contact by maintaining distance within the Threat Zone (`TR-wolf-break-contact-by-distance`) i [Wolf](../domain/wolf.md) (`ENT-wolf`)
- Feature: Forest Crisis greybox (`FEAT-forest-crisis-greybox`)
<!-- generated:related:end -->

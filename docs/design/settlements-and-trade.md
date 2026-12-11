# Kindred • Yrkesroller, tillhörighet och handel

**Diskussionsunderlag 0.1 · 11 december 2026**  
Granskad version [94b1f8d](https://github.com/winniejones/kindred/tree/94b1f8d1c7019eadaed838e111fc569e2b08ad24). Förslag för en framtida spelvärld. Inga nya krav på Forest Crisis.

**Kan en spelare känna sig hemma i en by genom det arbete hen gör där, även när världen fortsätter utan spelaren?** Det går att pröva med två byar, ett yrke och en återkommande leverans. Det avgörande är om spelaren vid återkomst förstår vad byn behövde, vad det egna arbetet ändrade och vilket beslut som återstår.

## Utgångspunkter från diskussionen

- Spelare kan ta praktiska yrkesroller. Erfarenhet i yrket kan ge status. Institutionella roller som Elder förblir hos världens egna karaktärer.
- När spelaren loggar ut fortsätter AI:n med yrkets uppgifter. Hur långt mandatet sträcker sig är öppet.
- Tillhörighet växer genom bidrag till en viss plats. Varje samhälle behöver en grundförsörjning. Platsens ekosystem påverkar vilka överskott som kan försörja andra.
- Återkommande utbyte knyter ihop samhällen. Etablerade handelsvägar påverkar var verksamheter och så småningom städer växer fram.

Alla regler och siffror nedan är förslag att pröva.

## Vad dagens spel ger oss

| Iakttagelse | Konsekvens för designen |
| --- | --- |
| [CONTEXT.md](../../CONTEXT.md) beskriver byns virkesbehov, skyddet av lunden och en alternativ avverkningsplats. | Det finns redan en begriplig konflikt mellan försörjning och återhämtning. Använd den som exempel på vad ett yrke måste ta hänsyn till. |
| [ForestCrisisState](../../game/src/main/java/com/kindred/game/forest/ForestCrisisState.java) håller reda på åtgärder och bedömer vilket utfall som är möjligt. Två åtgärder ger BALANCE även efter rovdjursbesegringar. | Ett möjligt utfall bekräftar varken ett ingånget avtal eller en virkesleverans. En framtida simulering behöver ett uttryckligt besked om vilka områden som får brukas. |
| [ElderInterpretationDialogue](../../game/src/main/java/com/kindred/game/dialogue/ElderInterpretationDialogue.java) skiljer upptäckta tecken från spelarens tolkning. [ADR 0001](../adr/0001-nonviolent-main-outcome.md) skyddar en väg till nivå 2 utan strid. | Delegerat arbete får varken tolka tecknen åt spelaren eller göra yrkesstatus till ett krav för att lösa krisen. |
| [Specifikation #2](https://github.com/winniejones/kindred/issues/2) avgränsar bort ekonomi, långtidssimulering och multiplayer. [Networking](../../networking/src/main/java/com/kindred/Main.java) skriver bara ut en hälsning. | Börja med ett fristående räkneexempel. En beständig gemensam värld kräver ett separat beslut om vem som driver tiden och lagrar resultatet. |

## Ett arbetspass i skogsbyn

Spelaren har lovat att leverera virke till en grannby vid älven. Den byn har goda fiskevatten men ont om byggvirke. Skogsbyn behöver reparera tak inför vintern. Lunden är skyddad. Spelaren anvisar den alternativa platsen och lämnar ett uppdrag som gäller ett arbetspass.

| Virke i skogsbyn | Ordinarie pass | Lägre tillåtet uttag |
| --- | ---: | ---: |
| Ingående lager | 8 | 8 |
| Hållbart uttag under passet | +6 | +2 |
| Lokala reparationer | −5 | −5 |
| Lager före export | 9 | 5 |
| Reserv som ska finnas kvar | 4 | 4 |
| Skickat av 5 utlovade | 5 | 1 |
| Utgående lager | 4 | 4 |
| Kvar att leverera | 0 | 4 |

Tillgänglig export är det minsta av utestående order, ledig fraktkapacitet och lager över reserven. Fraktkapaciteten är fem här. Reserven är ett golv för export och dras aldrig av som förbrukning. Virket lämnar lagret vid avfärd och blir tillgängligt i grannbyn först vid ankomst.

**Vad spelaren får veta vid återkomst**  
”Vi lagade taken. Marken vid den nya avverkningen tålde bara två lass. Ett gick till älvbyn. Fyra återstår. Vill du be om mer tid eller köpa in virke från en tredje by?”

Den frågan ger spelaren ett verkligt ansvar. Om AI:n på egen hand kunde belåna byn, bryta skyddet av lunden eller omförhandla avtalet skulle spelaren förlora just det beslut som gör rollen intressant.

## Vem får göra vad?

| Situation | Föreslagen regel | Skäl |
| --- | --- | --- |
| Spelaren är aktiv | Spelaren väljer uppdrag, område och gränser. | Ger ett begripligt mandat som kan följas upp. |
| Spelaren loggar ut | AI:n fortsätter godkänt arbete inom tid, mängd och plats. När mandatet tar slut återgår rollen till byns normala bemanning. | Byn ska kunna fungera även när få spelare är online. |
| Spelaren återvänder mitt i passet | Visa pågående arbete. Byt utförare vid nästa arbetsmoment och behåll samma uppdragsidentitet. | Samma lass ska aldrig bokföras två gånger. |
| En uppgift kräver ett nytt löfte eller ett berättelsebeslut | Avbryt den delen och redovisa orsaken. Elder förblir självständig. | Yrkeserfarenhet ger inget mandat att tala för hela byn. |

Två modeller är möjliga. AI:n kan gestalta spelarens figur i världen eller sköta uppdraget genom en lokal ersättare. **Pröva ersättaren först.** Det bevarar kontinuiteten utan att andra spelare behöver gissa vem de talar med. Det lämnar frågan om den egna figurens synlighet öppen.

## Hur tillhörighet och städer kan växa

Skilj på **yrkesskicklighet**, som följer personen mellan orter, och **lokalt förtroende**, som hör till relationen med en viss by. En skicklig nykomling kan utföra avancerat arbete direkt. Byn kan ändå vilja se en fullföljd leverans innan den anförtror personen sitt förråd.

Ett första försök kan låta aktivt arbete ge erfarenhet och låta delegerade leveranser uppfylla löften utan att ge obegränsad personlig XP. Erkänn även bidrag som skyddar en resurs. Annars belönar systemet den som avverkar mest även när byn behöver återhämtning.

En möjlig utveckling för älvbyn är att regelbundna virkesleveranser gör en brygga värd att underhålla. Bryggan ökar fraktkapaciteten. När flera byar börjar använda den uppstår behov av lager och fler arbetstillfällen. Om fisket sviktar minskar returlasten och leden kan tappa betydelse. På så sätt får platsens läge, resurser och grannar en synlig roll i stadens utveckling.

En enstaka order bör inte skapa en permanent handelsväg. Pröva först om återkommande leveranser i båda riktningarna kan bära transport och underhåll. Följ även vad som händer om leden stängs. En by som tappar sin enda leverantör behöver en väg tillbaka, exempelvis lokal basproduktion med lägre utbyte.

## Teknisk avgränsning för ett möjligt experiment

Låt en fristående modell i `game` räkna ett arbetspass i taget. Håll modellens tid skild från bildrutorna i [GameMain](../../game/src/main/java/com/kindred/GameMain.java). ECS kan visa en arbetare eller en transport när spelaren är i närheten. Låt samma lagerbokföring gälla oavsett vad som syns på skärmen.

1. Läs platsens tillåtna uttag, lager, lokala behov, arbetsmandat och väntande order vid passets början.
2. Fördela tillgängligt arbete och resurser en gång per plats. Vid konkurrerande order behövs en stabil prioritering, exempelvis äldsta löfte först.
3. Registrera lokalt bruk, försändelser och återstående behov. Identifiera varje arbetsmoment med uppdrag och pass så att en upprepad körning inte ger dubbel utdelning.
4. Redovisa vad som ändrades och varför. Använd stabila orsakskoder med [lokaliserbar text](../adr/0002-localizable-player-facing-text.md). Låt spelaren fatta nya beslut.

**Första prövningen kan göras på papper.** Kör tabellens båda fall med samma order. Upprepa sedan det svaga passet med stängd led. Då ska fem lass ligga kvar i skogsbyn, inget vara på väg och hela ordern återstå. Kör även med två utförare som försöker ta sista lasset. Summan av lager och gods under transport ska alltid gå att förklara med produktion och förbrukning.

## Frågor inför nästa designbeslut

1. Ska andra spelare kunna möta min figur medan jag är utloggad? Svaret avgör om yrket behöver en synlig AI-styrd spelarkaraktär.
2. Ska en fullföljd order ge personligt förtroende även när en ersättare gjorde allt arbete? Jämför två lika aktiva spelare med olika lång frånvaro.
3. Ska en by kunna växa till stad utan spelare? Det avgör om spelaren är en förutsättning för utveckling eller kan påverka en redan levande värld.
4. Vad gör en led etablerad i spelarens ögon? Pröva om en fast avgång, en fysisk brygga eller ett återkommande avtal tydligast visar förändringen.

**Bedömningsgrund:** Be en spelare förklara varför leveransen blev mindre, vem som fattade besluten och vad hen själv kan påverka vid nästa pass. Om svaren är otydliga behöver återkopplingen och mandatet förtydligas innan fler varor och yrken tillförs.

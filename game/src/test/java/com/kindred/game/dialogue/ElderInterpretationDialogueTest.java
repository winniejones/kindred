package com.kindred.game.dialogue;

import com.kindred.game.forest.EnvironmentalSign;
import com.kindred.game.forest.ForestCrisisState;
import com.kindred.game.forest.OutcomeReadiness;
import com.kindred.game.text.PlayerTextKey;
import com.kindred.game.text.PlayerTextResolver;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ElderInterpretationDialogueTest {

    private final PlayerTextResolver resolver = PlayerTextResolver.forLocale(Locale.ENGLISH);

    @Test
    void explainEcologicalLinkHandlesAllDiscoveredSignSubsetsDeterministically() {
        assertInterpretation(Set.of(), PlayerTextKey.ELDER_INTERPRETATION_NO_SIGNS);
        assertInterpretation(Set.of(EnvironmentalSign.PREDATOR_TRAIL), PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_ONLY);
        assertInterpretation(Set.of(EnvironmentalSign.ABANDONED_GRAZING_SITE), PlayerTextKey.ELDER_INTERPRETATION_GRAZING_SITE_ONLY);
        assertInterpretation(Set.of(EnvironmentalSign.CLEARED_SHELTER), PlayerTextKey.ELDER_INTERPRETATION_CLEARED_SHELTER_ONLY);
        assertInterpretation(Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.ABANDONED_GRAZING_SITE), PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_GRAZING_SITE);
        assertInterpretation(Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.CLEARED_SHELTER), PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_CLEARED_SHELTER);
        assertInterpretation(Set.of(EnvironmentalSign.ABANDONED_GRAZING_SITE, EnvironmentalSign.CLEARED_SHELTER), PlayerTextKey.ELDER_INTERPRETATION_GRAZING_SITE_AND_CLEARED_SHELTER);
        assertInterpretation(Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.ABANDONED_GRAZING_SITE, EnvironmentalSign.CLEARED_SHELTER), PlayerTextKey.ELDER_INTERPRETATION_ALL_SIGNS);
    }

    @Test
    void noDiscoveredSignsCausesNoEvidenceToBeInvented() {
        ForestCrisisState crisis = new ForestCrisisState();
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        PlayerTextKey response = dialogue.respond("how is this connected");
        String text = resolver.resolve(response).toLowerCase(Locale.ROOT);

        assertEquals(PlayerTextKey.ELDER_INTERPRETATION_NO_SIGNS, response);
        assertDoesNotReferenceEvidence(text, EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.ABANDONED_GRAZING_SITE, EnvironmentalSign.CLEARED_SHELTER);
        assertStateUnchanged(crisis);
    }

    @Test
    void singleSignInterpretationsReferenceOnlyThatEvidence() {
        assertReferencesOnly(
                Set.of(EnvironmentalSign.PREDATOR_TRAIL),
                PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_ONLY,
                EnvironmentalSign.PREDATOR_TRAIL);
        assertReferencesOnly(
                Set.of(EnvironmentalSign.ABANDONED_GRAZING_SITE),
                PlayerTextKey.ELDER_INTERPRETATION_GRAZING_SITE_ONLY,
                EnvironmentalSign.ABANDONED_GRAZING_SITE);
        assertReferencesOnly(
                Set.of(EnvironmentalSign.CLEARED_SHELTER),
                PlayerTextKey.ELDER_INTERPRETATION_CLEARED_SHELTER_ONLY,
                EnvironmentalSign.CLEARED_SHELTER);
    }

    @Test
    void twoSignInterpretationsReferenceOnlyDiscoveredEvidence() {
        assertReferencesOnly(
                Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.ABANDONED_GRAZING_SITE),
                PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_GRAZING_SITE,
                EnvironmentalSign.PREDATOR_TRAIL,
                EnvironmentalSign.ABANDONED_GRAZING_SITE);
        assertReferencesOnly(
                Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.CLEARED_SHELTER),
                PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_CLEARED_SHELTER,
                EnvironmentalSign.PREDATOR_TRAIL,
                EnvironmentalSign.CLEARED_SHELTER);
        assertReferencesOnly(
                Set.of(EnvironmentalSign.ABANDONED_GRAZING_SITE, EnvironmentalSign.CLEARED_SHELTER),
                PlayerTextKey.ELDER_INTERPRETATION_GRAZING_SITE_AND_CLEARED_SHELTER,
                EnvironmentalSign.ABANDONED_GRAZING_SITE,
                EnvironmentalSign.CLEARED_SHELTER);
    }

    @Test
    void allThreeSignsSupportFullInterpretationAndCompleteOnlyForEcologicalLinkExplanation() {
        ForestCrisisState crisis = crisisWith(
                EnvironmentalSign.PREDATOR_TRAIL,
                EnvironmentalSign.ABANDONED_GRAZING_SITE,
                EnvironmentalSign.CLEARED_SHELTER);
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        assertEquals(PlayerTextKey.ELDER_PREDATOR_TRAIL_ACKNOWLEDGED, dialogue.respond("wolf tracks"));
        assertFalse(crisis.hasCompletedElderInterpretation());
        assertEquals(PlayerTextKey.ELDER_LOGGING_EVIDENCE_ACKNOWLEDGED, dialogue.respond("what about logging"));
        assertFalse(crisis.hasCompletedElderInterpretation());
        assertEquals(PlayerTextKey.ELDER_CLARIFY, dialogue.respond("what do you mean"));
        assertFalse(crisis.hasCompletedElderInterpretation());

        assertEquals(PlayerTextKey.ELDER_INTERPRETATION_ALL_SIGNS, dialogue.respond("the cause is connected"));

        assertTrue(crisis.hasCompletedElderInterpretation());
        assertEquals(OutcomeReadiness.NONE, crisis.evaluateOutcomeReadiness());
    }

    @Test
    void interpretationCompletionIsIdempotent() {
        ForestCrisisState crisis = crisisWith(
                EnvironmentalSign.PREDATOR_TRAIL,
                EnvironmentalSign.ABANDONED_GRAZING_SITE,
                EnvironmentalSign.CLEARED_SHELTER);
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        assertEquals(PlayerTextKey.ELDER_INTERPRETATION_ALL_SIGNS, dialogue.respond("how is this connected"));
        assertEquals(PlayerTextKey.ELDER_INTERPRETATION_ALL_SIGNS, dialogue.respond("how is this connected"));

        assertTrue(crisis.hasCompletedElderInterpretation());
        assertEquals(OutcomeReadiness.NONE, crisis.evaluateOutcomeReadiness());
    }

    @Test
    void partialEcologicalLinkDoesNotCompleteInterpretation() {
        for (Set<EnvironmentalSign> signs : Set.of(
                Set.<EnvironmentalSign>of(),
                Set.of(EnvironmentalSign.PREDATOR_TRAIL),
                Set.of(EnvironmentalSign.ABANDONED_GRAZING_SITE),
                Set.of(EnvironmentalSign.CLEARED_SHELTER),
                Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.ABANDONED_GRAZING_SITE),
                Set.of(EnvironmentalSign.PREDATOR_TRAIL, EnvironmentalSign.CLEARED_SHELTER),
                Set.of(EnvironmentalSign.ABANDONED_GRAZING_SITE, EnvironmentalSign.CLEARED_SHELTER))) {
            ForestCrisisState crisis = crisisWith(signs.toArray(EnvironmentalSign[]::new));
            ElderInterpretationDialogue.createDefault(crisis).respond("how is this connected");

            assertFalse(crisis.hasCompletedElderInterpretation());
        }
    }

    @Test
    void utilityIntentionsDoNotCompleteInterpretation() {
        ForestCrisisState crisis = crisisWith(
                EnvironmentalSign.PREDATOR_TRAIL,
                EnvironmentalSign.ABANDONED_GRAZING_SITE,
                EnvironmentalSign.CLEARED_SHELTER);
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        assertEquals(PlayerTextKey.ELDER_GREETING, dialogue.respond("hello"));
        assertEquals(PlayerTextKey.ELDER_CAPABILITIES, dialogue.respond("what can I say"));
        assertEquals(PlayerTextKey.ELDER_GOODBYE, dialogue.respond("goodbye"));

        assertFalse(crisis.hasCompletedElderInterpretation());
    }

    @Test
    void evidenceReportingIntentionsRequireRecordedEvidence() {
        ForestCrisisState crisis = new ForestCrisisState();
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        assertEquals(PlayerTextKey.ELDER_FALLBACK_EVIDENCE_MISSING, dialogue.respond("I found wolf tracks"));
        assertEquals(PlayerTextKey.ELDER_FALLBACK_EVIDENCE_MISSING, dialogue.respond("what about logging"));

        assertStateUnchanged(crisis);
    }

    @Test
    void predatorTrailAndLoggingResponsesAcknowledgeOnlyDiscoveredEvidence() {
        ForestCrisisState predatorTrail = crisisWith(EnvironmentalSign.PREDATOR_TRAIL);
        ForestCrisisState shelter = crisisWith(EnvironmentalSign.CLEARED_SHELTER);

        assertEquals(PlayerTextKey.ELDER_PREDATOR_TRAIL_ACKNOWLEDGED, ElderInterpretationDialogue.createDefault(predatorTrail).respond("predator tracks"));
        assertEquals(PlayerTextKey.ELDER_LOGGING_EVIDENCE_ACKNOWLEDGED, ElderInterpretationDialogue.createDefault(shelter).respond("what about logging"));
        assertFalse(predatorTrail.hasCompletedElderInterpretation());
        assertFalse(shelter.hasCompletedElderInterpretation());
    }

    @Test
    void fallbackPathsAreElderSpecificAndDoNotMutateState() {
        ForestCrisisState crisis = new ForestCrisisState();
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        assertEquals(PlayerTextKey.ELDER_FALLBACK_UNKNOWN_INPUT, dialogue.respond("tell me about the moon temple"));
        assertStateUnchanged(crisis);
        assertEquals(PlayerTextKey.ELDER_FALLBACK_AMBIGUOUS, dialogue.respond("help logging"));
        assertStateUnchanged(crisis);
        assertEquals(PlayerTextKey.ELDER_FALLBACK_OUT_OF_CONTEXT, dialogue.respond("move the logging elsewhere"));
        assertStateUnchanged(crisis);
    }

    @Test
    void dialogueNeverDiscoversSignsPerformsActionsRecordsDefeatsOrChangesReadiness() {
        ForestCrisisState crisis = new ForestCrisisState();
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        dialogue.respond("I found wolf tracks");
        dialogue.respond("what about logging");
        dialogue.respond("move the logging elsewhere");
        dialogue.respond("how is this connected");

        assertStateUnchanged(crisis);
    }

    @Test
    void everyReturnedTextKeyResolvesAndVisibleTextIsNotLogic() {
        ForestCrisisState crisis = crisisWith(
                EnvironmentalSign.PREDATOR_TRAIL,
                EnvironmentalSign.ABANDONED_GRAZING_SITE,
                EnvironmentalSign.CLEARED_SHELTER);
        ElderInterpretationDialogue dialogue = ElderInterpretationDialogue.createDefault(crisis);

        for (PlayerTextKey key : new PlayerTextKey[]{
                dialogue.respond("hello"),
                dialogue.respond("what can I say"),
                dialogue.respond("what do you mean"),
                dialogue.respond("wolf tracks"),
                dialogue.respond("what about logging"),
                dialogue.respond("how is this connected"),
                dialogue.respond("goodbye"),
                ElderInterpretationDialogue.createDefault(new ForestCrisisState()).respond("tell me about the moon temple"),
                ElderInterpretationDialogue.createDefault(new ForestCrisisState()).respond("help logging"),
                ElderInterpretationDialogue.createDefault(new ForestCrisisState()).respond("move the logging elsewhere")}) {
            String visibleText = resolver.resolve(key);

            assertTrue(!visibleText.isBlank());
            assertNotEquals(key.key(), visibleText);
        }
    }

    private void assertInterpretation(Set<EnvironmentalSign> signs, PlayerTextKey expected) {
        ForestCrisisState crisis = crisisWith(signs.toArray(EnvironmentalSign[]::new));

        PlayerTextKey first = ElderInterpretationDialogue.createDefault(crisis).respond("how is this connected");
        PlayerTextKey second = ElderInterpretationDialogue.createDefault(crisis).respond("how is this connected");

        assertEquals(expected, first);
        assertEquals(expected, second);
    }

    private void assertReferencesOnly(Set<EnvironmentalSign> signs, PlayerTextKey expected, EnvironmentalSign... referenced) {
        ForestCrisisState crisis = crisisWith(signs.toArray(EnvironmentalSign[]::new));
        PlayerTextKey response = ElderInterpretationDialogue.createDefault(crisis).respond("how is this connected");
        String text = resolver.resolve(response).toLowerCase(Locale.ROOT);
        Set<EnvironmentalSign> expectedReferences = referenced.length == 0
                ? EnumSet.noneOf(EnvironmentalSign.class)
                : EnumSet.copyOf(Set.of(referenced));

        assertEquals(expected, response);
        for (EnvironmentalSign sign : EnvironmentalSign.values()) {
            if (expectedReferences.contains(sign)) {
                assertReferencesEvidence(text, sign);
            } else {
                assertDoesNotReferenceEvidence(text, sign);
            }
        }
    }

    private ForestCrisisState crisisWith(EnvironmentalSign... signs) {
        ForestCrisisState crisis = new ForestCrisisState();
        for (EnvironmentalSign sign : signs) {
            crisis.discoverSign(sign);
        }
        return crisis;
    }

    private void assertStateUnchanged(ForestCrisisState crisis) {
        assertFalse(crisis.hasDiscovered(EnvironmentalSign.PREDATOR_TRAIL));
        assertFalse(crisis.hasDiscovered(EnvironmentalSign.ABANDONED_GRAZING_SITE));
        assertFalse(crisis.hasDiscovered(EnvironmentalSign.CLEARED_SHELTER));
        assertFalse(crisis.hasCompletedElderInterpretation());
        assertEquals(0, crisis.predatorDefeats());
        assertEquals(OutcomeReadiness.NONE, crisis.evaluateOutcomeReadiness());
    }

    private void assertReferencesEvidence(String text, EnvironmentalSign sign) {
        assertTrue(referencesEvidence(text, sign), "Expected text to reference " + sign + ": " + text);
    }

    private void assertDoesNotReferenceEvidence(String text, EnvironmentalSign... signs) {
        for (EnvironmentalSign sign : signs) {
            assertFalse(referencesEvidence(text, sign), "Expected text not to reference " + sign + ": " + text);
        }
    }

    private boolean referencesEvidence(String text, EnvironmentalSign sign) {
        return switch (sign) {
            case PREDATOR_TRAIL -> text.contains("track") || text.contains("paw");
            case ABANDONED_GRAZING_SITE -> text.contains("grazing") || text.contains("graze");
            case CLEARED_SHELTER -> text.contains("shelter") || text.contains("cleared");
        };
    }
}

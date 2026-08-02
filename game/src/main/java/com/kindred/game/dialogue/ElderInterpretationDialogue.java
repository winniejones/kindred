package com.kindred.game.dialogue;

import com.kindred.game.forest.EnvironmentalSign;
import com.kindred.game.forest.ForestCrisisState;
import com.kindred.game.text.PlayerTextKey;

public class ElderInterpretationDialogue {
    private final ForestCrisisState crisis;
    private final IntentClassifier classifier;
    private final DialogueContext context;

    private ElderInterpretationDialogue(ForestCrisisState crisis, IntentClassifier classifier) {
        this.crisis = crisis;
        this.classifier = classifier;
        this.context = DialogueContext.allowing(
                DialogueIntention.GREET,
                DialogueIntention.ASK_CAPABILITIES,
                DialogueIntention.CLARIFY,
                DialogueIntention.REPORT_PREDATOR_TRACKS,
                DialogueIntention.ASK_ABOUT_LOGGING,
                DialogueIntention.EXPLAIN_ECOLOGICAL_LINK,
                DialogueIntention.GOODBYE);
    }

    public static ElderInterpretationDialogue createDefault(ForestCrisisState crisis) {
        return new ElderInterpretationDialogue(crisis, IntentClassifier.createDefault());
    }

    public PlayerTextKey respond(String playerInput) {
        IntentClassification classification = classifier.classify(playerInput, context);
        if (classification.status() == IntentClassification.Status.FALLBACK) {
            return elderFallbackFor(classification.fallbackKey());
        }

        return switch (classification.intention().orElseThrow()) {
            case GREET -> PlayerTextKey.ELDER_GREETING;
            case ASK_CAPABILITIES -> PlayerTextKey.ELDER_CAPABILITIES;
            case CLARIFY -> PlayerTextKey.ELDER_CLARIFY;
            case REPORT_PREDATOR_TRACKS -> respondToPredatorTrailReport();
            case ASK_ABOUT_LOGGING -> respondToLoggingQuestion();
            case EXPLAIN_ECOLOGICAL_LINK -> interpretDiscoveredSigns();
            case GOODBYE -> PlayerTextKey.ELDER_GOODBYE;
            default -> PlayerTextKey.ELDER_FALLBACK_OUT_OF_CONTEXT;
        };
    }

    private PlayerTextKey respondToPredatorTrailReport() {
        if (!crisis.hasDiscovered(EnvironmentalSign.PREDATOR_TRAIL)) {
            return PlayerTextKey.ELDER_FALLBACK_EVIDENCE_MISSING;
        }
        return PlayerTextKey.ELDER_PREDATOR_TRAIL_ACKNOWLEDGED;
    }

    private PlayerTextKey respondToLoggingQuestion() {
        if (!crisis.hasDiscovered(EnvironmentalSign.CLEARED_SHELTER)) {
            return PlayerTextKey.ELDER_FALLBACK_EVIDENCE_MISSING;
        }
        return PlayerTextKey.ELDER_LOGGING_EVIDENCE_ACKNOWLEDGED;
    }

    private PlayerTextKey interpretDiscoveredSigns() {
        boolean predatorTrail = crisis.hasDiscovered(EnvironmentalSign.PREDATOR_TRAIL);
        boolean grazingSite = crisis.hasDiscovered(EnvironmentalSign.ABANDONED_GRAZING_SITE);
        boolean clearedShelter = crisis.hasDiscovered(EnvironmentalSign.CLEARED_SHELTER);

        if (predatorTrail && grazingSite && clearedShelter) {
            crisis.completeElderInterpretation();
            return PlayerTextKey.ELDER_INTERPRETATION_ALL_SIGNS;
        }
        if (predatorTrail && grazingSite) {
            return PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_GRAZING_SITE;
        }
        if (predatorTrail && clearedShelter) {
            return PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_CLEARED_SHELTER;
        }
        if (grazingSite && clearedShelter) {
            return PlayerTextKey.ELDER_INTERPRETATION_GRAZING_SITE_AND_CLEARED_SHELTER;
        }
        if (predatorTrail) {
            return PlayerTextKey.ELDER_INTERPRETATION_PREDATOR_TRAIL_ONLY;
        }
        if (grazingSite) {
            return PlayerTextKey.ELDER_INTERPRETATION_GRAZING_SITE_ONLY;
        }
        if (clearedShelter) {
            return PlayerTextKey.ELDER_INTERPRETATION_CLEARED_SHELTER_ONLY;
        }
        return PlayerTextKey.ELDER_INTERPRETATION_NO_SIGNS;
    }

    private PlayerTextKey elderFallbackFor(PlayerTextKey fallbackKey) {
        if (fallbackKey == PlayerTextKey.FALLBACK_UNKNOWN_INPUT) {
            return PlayerTextKey.ELDER_FALLBACK_UNKNOWN_INPUT;
        }
        if (fallbackKey == PlayerTextKey.FALLBACK_AMBIGUOUS_INPUT) {
            return PlayerTextKey.ELDER_FALLBACK_AMBIGUOUS;
        }
        return PlayerTextKey.ELDER_FALLBACK_OUT_OF_CONTEXT;
    }
}

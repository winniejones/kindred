package com.kindred.game.text;

public enum PlayerTextKey {
    DIALOGUE_EXAMPLE("dialogue.example"),
    OBSERVATION_EXAMPLE("observation.example"),
    PROMPT_EXAMPLE("prompt.example"),
    FALLBACK_EXAMPLE("fallback.example"),
    FALLBACK_UNKNOWN_INPUT("fallback.unknownInput"),
    FALLBACK_AMBIGUOUS_INPUT("fallback.ambiguousInput"),
    FALLBACK_INTENTION_NOT_ALLOWED("fallback.intentionNotAllowed"),
    SHEPHERD_INTRO_ATTACK_REPORT("shepherd.intro.attackReport"),
    SHEPHERD_INTRO_GREETING("shepherd.intro.greeting"),
    SHEPHERD_INTRO_CAPABILITIES("shepherd.intro.capabilities"),
    SHEPHERD_INTRO_HELP("shepherd.intro.help"),
    SHEPHERD_INTRO_CLARIFY("shepherd.intro.clarify"),
    SHEPHERD_INTRO_GOODBYE("shepherd.intro.goodbye"),
    INTRO_VILLAGE_SAFE_MOMENT("intro.village.safeMoment"),
    SHEPHERD_INTRO_INTERACTION_HINT("shepherd.intro.interactionHint"),
    SHEPHERD_FARM_ATTACK_AFTERMATH("shepherdFarm.attackAftermath"),
    OBSERVATION_PREDATOR_TRAIL_FIRST("observation.predatorTrail.first"),
    WOLF_ENCOUNTER_WARNING("wolf.encounter.warning"),
    WOLF_ENCOUNTER_HOSTILE_CONTACT("wolf.encounter.hostileContact"),
    WOLF_ENCOUNTER_CONTACT_BROKEN("wolf.encounter.contactBroken"),
    WOLF_ENCOUNTER_DEFEATED("wolf.encounter.defeated"),
    RECOVERY_STARTING_RESOURCES("recovery.startingResources"),
    RECOVERY_DEFEAT_RECOVERED("recovery.defeatRecovered"),
    RECOVERY_BANDAGE_USED("recovery.bandageUsed"),
    RECOVERY_FOOD_STARTED("recovery.foodStarted"),
    RECOVERY_NO_BANDAGES("recovery.noBandages"),
    RECOVERY_NO_FOOD("recovery.noFood"),
    RECOVERY_FOOD_ALREADY_ACTIVE("recovery.foodAlreadyActive"),
    RECOVERY_DEFEAT_COST_BANDAGE("recovery.defeatCostBandage"),
    RECOVERY_DEFEAT_COST_FOOD("recovery.defeatCostFood"),
    RECOVERY_DEFEAT_COST_NONE("recovery.defeatCostNone"),
    RECOVERY_EMERGENCY_CACHE_CLAIMED("recovery.emergencyCacheClaimed"),
    RECOVERY_EMERGENCY_CACHE_EXHAUSTED("recovery.emergencyCacheExhausted"),
    ELDER_GREETING("elder.greeting"),
    ELDER_CAPABILITIES("elder.capabilities"),
    ELDER_CLARIFY("elder.clarify"),
    ELDER_GOODBYE("elder.goodbye"),
    ELDER_PREDATOR_TRAIL_ACKNOWLEDGED("elder.predatorTrailAcknowledged"),
    ELDER_LOGGING_EVIDENCE_ACKNOWLEDGED("elder.loggingEvidenceAcknowledged"),
    ELDER_INTERPRETATION_NO_SIGNS("elder.interpretation.noSigns"),
    ELDER_INTERPRETATION_PREDATOR_TRAIL_ONLY("elder.interpretation.predatorTrailOnly"),
    ELDER_INTERPRETATION_GRAZING_SITE_ONLY("elder.interpretation.grazingSiteOnly"),
    ELDER_INTERPRETATION_CLEARED_SHELTER_ONLY("elder.interpretation.clearedShelterOnly"),
    ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_GRAZING_SITE("elder.interpretation.predatorTrailAndGrazingSite"),
    ELDER_INTERPRETATION_PREDATOR_TRAIL_AND_CLEARED_SHELTER("elder.interpretation.predatorTrailAndClearedShelter"),
    ELDER_INTERPRETATION_GRAZING_SITE_AND_CLEARED_SHELTER("elder.interpretation.grazingSiteAndClearedShelter"),
    ELDER_INTERPRETATION_ALL_SIGNS("elder.interpretation.allSigns"),
    ELDER_FALLBACK_UNKNOWN_INPUT("elder.fallback.unknownInput"),
    ELDER_FALLBACK_AMBIGUOUS("elder.fallback.ambiguous"),
    ELDER_FALLBACK_OUT_OF_CONTEXT("elder.fallback.outOfContext"),
    ELDER_FALLBACK_EVIDENCE_MISSING("elder.fallback.evidenceMissing"),
    FINAL_LINE_EXAMPLE("finalLine.example"),
    CHAT_PLAYER_PREFIX("chat.playerPrefix"),
    SIDEBAR_OPTIONS("sidebar.options"),
    SIDEBAR_DETAILS("sidebar.details"),
    SIDEBAR_XP("sidebar.xp"),
    SIDEBAR_PERCENT("sidebar.percent"),
    SIDEBAR_CLOSE_OPTIONS("sidebar.closeOptions"),
    SKILLS_TITLE("skills.title"),
    SKILLS_PROGRESS("skills.progress"),
    SKILLS_PERCENTAGE("skills.percentage"),
    SKILLS_CLOSE("skills.close"),
    SKILLS_HINT("skills.hint"),
    TITLE_KINDRED("title.kindred"),
    END_CONTINUE_EXPLORING("end.continueExploring");

    private final String key;

    PlayerTextKey(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}

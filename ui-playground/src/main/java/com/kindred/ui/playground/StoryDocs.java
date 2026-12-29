package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;

record StoryDocs(String usage, String code, String properties, String events, String keyboard,
                 String accessibility, Class<?> owner, Class<?> example) {
    private static final String ACTIVATE = "Tab or Shift+Tab moves focus. Space or Enter activates on release.";
    private static final String STATIC = "No keyboard input. This example has no tab stops.";

    StoryDocs {
        if (List.of(usage, code, properties, events, keyboard, accessibility).stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Incomplete story documentation");
    }

    static StoryDocs forEntry(Story.Entry entry) {
        return switch (entry) {
            case BUTTONS, DISABLED -> button(entry == Story.Entry.DISABLED);
            case CHECKBOX, CHECKED, LOCKED -> checkbox(entry != Story.Entry.CHECKBOX, entry == Story.Entry.LOCKED);
            case EMPTY -> progress(0);
            case PARTIAL -> progress(60);
            case COMPLETE -> progress(100);
            case DIALOG, CONFIRM -> dialog(entry == Story.Entry.CONFIRM);
            case PLAYER_STATS -> new StoryDocs("Inspect health, experience and level in the 176 × 50 sidebar slot.",
                    """
                    var labels = new PlayerStatsView.Labels("HP", "XP", "Lv", "-");
                    var stats = new PlayerStatsView(theme, labels, metrics);
                    stats.setHealth(82, 110);
                    stats.setExperience(2, 65, 150);""",
                    "Adjust HP, XP, level, percentage or player availability in the inspector.",
                    "Changes affect only this fixture.", STATIC,
                    "Both meters expose exact totals even in percentage mode. Missing values are distinct from zero.",
                    com.kindred.ui.game.PlayerStatsView.class, PlayerStatsStory.class);
            case SIDEBAR -> new StoryDocs("Walk with both panels open. Close Skills, reopen it and inspect Details.",
                    """
                    var actions = new UiRow(4, List.of(
                        new KindredButton("Details", open),
                        new KindredButton("Close", close)));""",
                    "Two 176 × 100 slots share a sidebar. XP wraps at 100 on this demo path.",
                    "Walk adds five XP. Trail highlights completed steps. Details and summary share units.",
                    ACTIVATE + " Escape closes Details.",
                    "Opening moves focus into the slot. Closing restores its launcher.",
                    com.kindred.ui.game.SkillsView.class, SidebarStory.class);
            case SKILLS -> new StoryDocs("Practice adds five points. At 40, focus moves to Reset progress.",
                    """
                    var bar = new KindredProgressBar(
                        "Tracking", 40);
                    bar.setValue(15);
                    var units = new KindredCheckbox(
                        "Show percentage", false,
                        bar::setPercentage);
                    var view = new UiColumn(12,
                        List.of(bar, units));""",
                    "Points range from 0 to 40. The example uses local data.",
                    "Changing units preserves points. Confirming Reset clears them.",
                    ACTIVATE + " Escape cancels the dialog.",
                    "Cancel gets focus first. Disabled actions leave the tab order.",
                    com.kindred.ui.game.SkillsView.class, SkillsStory.class);
            case STATES -> new StoryDocs("Compare five simulated states. Open Buttons for live input.",
                    """
                    var button = new KindredButton("Save", () -> {});
                    button.control().pointerMove(true);""",
                    "The example paints default, hovered, pressed, focused and disabled states.",
                    "The static samples emit no actions.", STATIC,
                    "The focus outline here is illustrative. The samples are decorative.",
                    ButtonBase.class, Samples.class);
            case COLORS -> new StoryDocs("Switch themes to compare the palette.",
                    """
                    var theme = KindredTheme.FOREST;
                    var label = new UiText("Accent", theme::accent, 32);""",
                    "KindredTheme stores packed ARGB colors, gap and padding.",
                    "The theme selector updates the preview in place.", STATIC,
                    "Each swatch shows a name and a color value. Custom swatches are decorative.",
                    KindredTheme.class, Samples.class);
            case LABELS -> new StoryDocs("Resize to compare Swedish and German paragraphs.",
                    """
                    var label = new UiText(
                        "Svenska", KindredTheme.FOREST::text, 24);""",
                    "UiText draws one line. LabelsStory measures words and builds a column of lines.",
                    "Resize triggers layout and line breaks.", STATIC,
                    "Each line exposes its text. Check that long words remain readable.",
                    UiText.class, LabelsStory.class);
            case SIZING -> new StoryDocs("Resize to see how fixed, wrap and fill share space.",
                    """
                    var theme = KindredTheme.FOREST;
                    var text = new UiText("Wrap", theme::text, 24);
                    var row = new UiRow(8, List.of(
                        new UiSpacer(8).sized(UiSize.fixed(112)),
                        text.sized(UiSize.wrap()),
                        new UiSpacer(8).sized(UiSize.fill())));""",
                    "Wrap requires text metrics on UiStage. Fill uses remaining space.",
                    "Resize recalculates bounds.", STATIC,
                    "Zero-area targets drop out of navigation. Text labels carry their own names.",
                    UiSize.class, SizingStory.class);
            case SCROLL -> new StoryDocs("Use the wheel or follow focus through 50 entries.",
                    """
                    var rows = new java.util.ArrayList<UiNode>();
                    for (int i = 1; i <= 50; i++) {
                        rows.add(new KindredButton(
                            "Entry " + i, () -> {}));
                    }
                    var list = new UiScrollArea(
                        240, new UiColumn(6, rows));""",
                    "The viewport height is independent of the content height.",
                    "Activating a row reports its number. The wheel changes the offset.",
                    ACTIVATE + " Shift+Tab on the first row reveals the last.",
                    "Clipped rows stay in tab order. Only visible pixels respond to clicks.",
                    UiScrollArea.class, ScrollStory.class);
        };
    }

    private static StoryDocs button(boolean disabled) {
        String label = disabled ? "Save changes" : "Advance cycle";
        return new StoryDocs(disabled ? "Enable Save changes to try activation." : "Activate the button to advance the cycle.",
                """
                var button = new KindredButton(
                    "%s", () ->
                        System.out.println("Activated"));
                button.control().setEnabled(%s);""".formatted(label, !disabled),
                "Edit Label and Disabled. Use setLabel and control().setEnabled.",
                "One activation runs the callback once. Drag outside before releasing to cancel.",
                ACTIVATE, "The label names the button. Disabled buttons are skipped.",
                KindredButton.class, Samples.class);
    }

    private static StoryDocs checkbox(boolean checked, boolean locked) {
        return new StoryDocs(locked ? "Clear Disabled to toggle the checked box." :
                checked ? "Toggle off to hide details." : "Toggle on to show details.",
                """
                var box = new KindredCheckbox(
                    "Show details", %s, System.out::println);
                box.activation().orElseThrow().setEnabled(%s);""".formatted(checked, !locked),
                "Edit Label, Checked and Disabled. Read the value with checked().",
                "Activation sends the new boolean. setChecked updates silently.", ACTIVATE,
                "The full label and checked state remain available when the label is shortened.",
                KindredCheckbox.class, Samples.class);
    }

    private static StoryDocs progress(int value) {
        return new StoryDocs("Start at " + value + " of 100. Switch between points and percentage.",
                """
                var bar = new KindredProgressBar("Progress", 100);
                bar.setValue(%d);
                bar.setPercentage(true);""".formatted(value),
                "The maximum must be positive. setValue clamps to the range.",
                "The units checkbox changes formatting without changing the value.",
                "Tab to the units checkbox. Press Space to switch.",
                "The bar reports its label and raw value. Only the checkbox takes focus.",
                KindredProgressBar.class, Samples.class);
    }

    private static StoryDocs dialog(boolean open) {
        return new StoryDocs(open ? "The dialog starts open. Reset preview to reopen it." : "Activate Open dialog to ask for confirmation.",
                """
                var stage = new UiStage(new UiSpacer(240));
                stage.arrange(0, 0, 400);
                stage.resume();
                KindredDialog.confirm(stage, KindredTheme.FOREST,
                    "Continue?", "Apply changes?", "Apply",
                    () -> System.out.println("Applied"));""",
                "Supply a title, message, action label and callback.",
                "Confirm runs after closing. The host handles Escape with stage.closeModal().",
                "Tab stays inside the dialog. Escape dismisses it.",
                "Cancel takes initial focus. Closing restores focus to the parent scope.",
                KindredDialog.class, Samples.class);
    }
}

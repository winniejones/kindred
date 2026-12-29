package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.ThemeSource;
import java.util.Map;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.function.ToIntFunction;

interface Story {
    UiStage stage();

    StoryControls controls();

    void arrange(int width, int height);

    enum Entry {
        COLORS("colors", "Colors", "Foundations", Samples::colors),
        SIZING("sizing", "Layout sizing", "Layout", SizingStory::new),
        LABELS("labels", "Localized labels", "Layout", LabelsStory::new),
        SCROLL("scroll", "Scroll area", "Layout", ScrollStory::new),
        BUTTONS("buttons", "Buttons", "Controls", Samples::buttons),
        STATES("button-states", "Button states", "Controls", Samples::states),
        DISABLED("button-disabled", "Button · Disabled", "Controls", Samples::disabled),
        CHECKBOX("checkbox", "Checkbox · Empty", "Controls", Samples.checkbox(false, true)),
        CHECKED("checkbox-checked", "Checkbox · Checked", "Controls", Samples.checkbox(true, true)),
        LOCKED("checkbox-disabled", "Checkbox · Disabled", "Controls", Samples.checkbox(true, false)),
        EMPTY("progress-empty", "Progress · Empty", "Controls", Samples.progress(0)),
        PARTIAL("progress-partial", "Progress · Partial", "Controls", Samples.progress(60)),
        COMPLETE("progress-complete", "Progress · Complete", "Controls", Samples.progress(100)),
        DIALOG("dialog", "Confirmation dialog", "Overlays", Samples::dialog),
        CONFIRM("dialog-open", "Dialog · Open", "Overlays", Samples::confirmation),
        SKILLS("skills", "Skills", "Game examples", SkillsStory::new),
        PLAYER_STATS("player-stats", "Player stats", "Game examples", PlayerStatsStory::new),
        SIDEBAR("sidebar", "Skills · Sidebar", "Game examples", SidebarStory::new);

        final String id;
        final String title;
        final String group;
        final Factory factory;

        Entry(String id, String title, String group, Factory factory) {
            this.id = id;
            this.title = title;
            this.group = group;
            this.factory = factory;
        }

        private static final Map<String, Entry> INDEX = index(values());

        static Map<String, Entry> index(Entry... entries) {
            return Arrays.stream(entries).collect(Collectors.toUnmodifiableMap(e -> e.id, e -> e));
        }

        static Entry find(String id) {
            if (INDEX.containsKey(id)) return INDEX.get(id);
            throw new IllegalArgumentException("Unknown story " + id);
        }
    }

    interface Factory {
        Story create(ThemeSource theme, ToIntFunction<String> metrics);
    }
}

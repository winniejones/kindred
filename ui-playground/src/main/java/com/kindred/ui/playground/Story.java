package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredTheme;
import java.util.function.ToIntFunction;

interface Story {
    UiStage stage();

    void arrange(int width, int height);

    enum Entry {
        COLORS("colors", "Colors", "Foundations", Samples::colors),
        SIZING("sizing", "Layout sizing", "Layout", SizingStory::new),
        SCROLL("scroll", "Scroll area", "Layout", ScrollStory::new),
        BUTTONS("buttons", "Buttons", "Controls", Samples::buttons),
        DIALOG("dialog", "Confirmation dialog", "Overlays", Samples::dialog),
        SKILLS("skills", "Skills", "Game examples", SkillsStory::new);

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

        static Entry find(String id) {
            for (var entry : values()) if (entry.id.equals(id)) return entry;
            throw new IllegalArgumentException("Unknown story " + id);
        }
    }

    interface Factory {
        Story create(KindredTheme theme, ToIntFunction<String> metrics);
    }
}

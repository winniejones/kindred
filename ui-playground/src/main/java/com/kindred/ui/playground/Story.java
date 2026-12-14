package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredTheme;
import java.util.function.ToIntFunction;

interface Story {
    UiStage stage();

    void arrange(int width, int height);

    enum Entry {
        SKILLS("skills", "Skills", SkillsStory::new),
        SIZING("sizing", "Layout sizing", SizingStory::new),
        SCROLL("scroll", "Scroll area", ScrollStory::new);

        final String id;
        final String title;
        final Factory factory;

        Entry(String id, String title, Factory factory) {
            this.id = id;
            this.title = title;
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

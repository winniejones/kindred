package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class ViewportTest {
    private static int pixel(Playground preview, int x, int y) {
        var image = new BufferedImage(560, 530, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        try {
            preview.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image.getRGB(x, y);
    }

    @Test void switchingKeepsValuesLogAndOpenModal() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.FOREST, Story.Entry.SKILLS);
            var view = catalog.preview;
            view.setSize(560, 530);
            view.doLayout();
            var story = view.currentStory();
            var points = (StoryControls.Number) story.controls().fields().getFirst();
            points.write().accept(30);
            story.controls().emit("Test");
            story.stage().openModal(new com.kindred.ui.UiText("Test", 0xffffffff, 25));
            int before = pixel(view, 100, 160);
            view.theme(KindredTheme.DUSK);
            assert pixel(view, 100, 160) != before;
            for (var preset : Viewport.Preset.values()) {
                view.viewport(preset);
                assert view.currentStory() == story;
                assert points.read().getAsInt() == 30;
                assert catalog.inspector.events.size() == 1;
            }
            assert story.stage().closeModal();
        });
    }

    @Test void scaledPointerUsesThePaintTransform() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.FOREST, Story.Entry.CHECKBOX);
            var view = catalog.preview;
            view.setSize(560, 530);
            view.viewport(Viewport.Preset.HD);
            for (int y : new int[]{20, 220, 249}) {
                for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
                    view.dispatchEvent(new MouseEvent(view, id, 0, 0, 280, y, 1, false, MouseEvent.BUTTON1));
                }
            }
            assert catalog.inspector.events.size() == 1;
        });
    }

    @Test void themesAndPresetsRenderEveryStory() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (var entry : Story.Entry.values()) {
                var view = new Playground(KindredTheme.FOREST, entry);
                view.setSize(560, 530);
                for (var preset : Viewport.Preset.values()) {
                    view.viewport(preset);
                    view.theme(KindredTheme.FOREST);
                    int forest = pixel(view, 280, 249);
                    view.theme(KindredTheme.DUSK);
                    assert pixel(view, 280, 249) != forest : entry;
                }
            }
        });
    }
}

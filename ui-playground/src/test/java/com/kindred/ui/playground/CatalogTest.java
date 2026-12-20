package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class CatalogTest {
    private static void press(JComponent host, String key) {
        var binding = host.getInputMap().get(KeyStroke.getKeyStroke(key));
        var action = host.getActionMap().get(binding);
        action.actionPerformed(new ActionEvent(host, ActionEvent.ACTION_PERFORMED, key));
    }

    @Test void filteringAndArrowsOnlyCommitOnEnter() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.FOREST, Story.Entry.SKILLS);
            catalog.search.setText("LAYOUT");
            press(catalog.search, "DOWN");
            press(catalog.search, "DOWN");
            assert catalog.activeEntry() == Story.Entry.SKILLS;
            press(catalog.search, "ENTER");
            assert catalog.activeEntry() == Story.Entry.SCROLL;
            press(catalog.search, "UP");
            press(catalog.search, "UP");
            press(catalog.search, "ENTER");
            assert catalog.activeEntry() == Story.Entry.SIZING;
            catalog.search.setText("missing");
            press(catalog.search, "ENTER");
            assert catalog.activeEntry() == Story.Entry.SIZING;
            press(catalog.search, "ESCAPE");
            assert catalog.search.getText().isEmpty();
            catalog.search.setText("  buttons ");
            press(catalog.search, "ENTER");
            assert catalog.activeEntry() == Story.Entry.BUTTONS;
            press(catalog.preview, "F6");
            press(catalog.search, "F6");
            assert catalog.activeEntry() == Story.Entry.BUTTONS;
        });
    }

    @Test void rendersEveryStoryInBothThemes() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (var entry : Story.Entry.values()) {
                assert Story.Entry.find(entry.id) == entry;
                for (var theme : new KindredTheme[]{KindredTheme.FOREST, KindredTheme.DUSK}) {
                    var view = new Playground(theme, entry);
                    view.setSize(560, 530);
                    view.doLayout();
                    var image = new BufferedImage(560, 530, BufferedImage.TYPE_INT_ARGB);
                    var graphics = image.createGraphics();
                    try {
                        view.paint(graphics);
                    } finally {
                        graphics.dispose();
                    }
                }
            }
        });
    }

    @Test void duplicateIdsAreRejected() {
        try {
            Story.Entry.index(Story.Entry.BUTTONS, Story.Entry.BUTTONS);
            throw new AssertionError("Accepted duplicate story ID");
        } catch (IllegalStateException expected) {
            assert expected.getMessage().contains("buttons");
        }
    }

    @Test void resettingRestoresDialogWithoutClearingSearch() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.DUSK, Story.Entry.CONFIRM);
            catalog.preview.setSize(560, 500);
            catalog.preview.doLayout();
            var initial = catalog.preview.currentStory();
            assert initial.stage().closeModal();
            assert !initial.stage().closeModal();
            catalog.search.setText("progress");
            press(catalog.search, "ctrl R");
            assert catalog.activeEntry() == Story.Entry.CONFIRM;
            assert catalog.search.getText().equals("progress");
            assert catalog.preview.currentStory() != initial;
            assert catalog.preview.currentStory().stage().closeModal();
        });
    }

    @Test void checkboxStateIsLocalToOnePreview() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.FOREST, Story.Entry.CHECKBOX);
            catalog.preview.setSize(560, 500);
            catalog.preview.doLayout();
            var original = pixels(catalog.preview);
            var stage = catalog.preview.currentStory().stage();
            stage.pointerDown(280, 234);
            stage.pointerUp(280, 234);
            stage.suspend();
            assert !java.util.Arrays.equals(original, pixels(catalog.preview));
            press(catalog.preview, "ctrl R");
            assert java.util.Arrays.equals(original, pixels(catalog.preview));
        });
    }

    private static int[] pixels(Playground view) {
        var image = new BufferedImage(560, 500, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        try {
            view.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image.getRGB(0, 0, 560, 500, null, 0, 560);
    }
}

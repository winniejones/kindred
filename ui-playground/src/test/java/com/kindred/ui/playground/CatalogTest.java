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
            assert catalog.activeEntry() == Story.Entry.SKILLS;
            press(catalog.search, "ENTER");
            assert catalog.activeEntry() == Story.Entry.SCROLL;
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
}

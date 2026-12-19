package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import java.util.List;
import javax.swing.*;
import org.junit.jupiter.api.Test;

class AccessibilityTest {
    private static final Bounds CANVAS = new Bounds(0, 0, 560, 500);

    @Test void modalExcludesUnderlyingControls() {
        var story = Story.Entry.CONFIRM.factory.create(KindredTheme.DUSK, String::length);
        story.arrange(560, 500);
        var stage = story.stage();
        stage.resume();
        var modal = stage.inspect(CANVAS);
        assert modal.modalDepth() == 1;
        assert modal.items().getFirst().semantics().role() == UiSemantics.Role.DIALOG;
        var controls = modal.items().stream().filter(i -> i.tabOrder() > 0).toList();
        assert controls.size() == 2;
        assert controls.getFirst().focused() && controls.getFirst().semantics().name().equals("Cancel");
        stage.traverse(false);
        assert stage.inspect(CANVAS).items().stream().anyMatch(i -> i.focused() && i.tabOrder() == 2);
        assert stage.closeModal();
        assert stage.inspect(CANVAS).modalDepth() == 0;
    }

    @Test void inspectorReadsLiveStateAndFlagsBlankNames() {
        var button = new KindredButton("Save", () -> {});
        var check = new KindredCheckbox("Sound", false, value -> {});
        var progress = new KindredProgressBar("Loading", 40);
        var stage = new UiStage(new UiColumn(4, List.of(button, check, progress)));
        stage.arrange(0, 0, 200);
        var before = stage.inspect(CANVAS);
        button.setLabel("  ");
        button.control().setEnabled(false);
        check.setChecked(true);
        progress.setValue(20);
        var items = stage.inspect(CANVAS).items();
        assert !before.items().getFirst().unnamed();
        assert items.getFirst().unnamed() && items.getFirst().disabled();
        assert items.getFirst().tabOrder() == 0;
        assert items.get(1).tabOrder() == 1 && items.get(1).semantics().value().equals("checked");
        assert items.getLast().semantics().value().equals("20 / 40");
    }

    @Test void scrollingRetainsTabOrderWhileClippingBounds() {
        var rows = new UiColumn(0, List.of(new KindredButton("A", () -> {}),
                new KindredButton("B", () -> {}), new KindredButton("C", () -> {})));
        var stage = new UiStage(new UiScrollArea(60, rows));
        stage.arrange(10, 20, 200);
        var items = stage.inspect(CANVAS).items();
        assert items.get(1).visible().equals(new Bounds(10, 64, 200, 16));
        assert items.getLast().offscreen() && items.getLast().tabOrder() == 3;
        stage.traverse(true);
        var focused = stage.inspect(CANVAS).items().getLast();
        assert focused.focused() && focused.visible().equals(focused.bounds());
    }

    @Test void togglePreservesStoryAndLog() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.FOREST, Story.Entry.SKILLS);
            var story = catalog.preview.currentStory();
            story.controls().emit("Practice");
            catalog.getActionMap().get("inspect").actionPerformed(null);
            assert catalog.inspector.inspect.isSelected();
            catalog.preview.viewport(Viewport.Preset.HD);
            catalog.getActionMap().get("inspect").actionPerformed(null);
            assert !catalog.inspector.inspect.isSelected();
            assert catalog.preview.currentStory() == story;
            assert catalog.inspector.events.size() == 1;
        });
    }
}

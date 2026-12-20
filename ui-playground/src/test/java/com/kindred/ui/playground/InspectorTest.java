package com.kindred.ui.playground;

import com.kindred.ui.ButtonBase;
import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import java.awt.Container;
import org.junit.jupiter.api.Test;

class InspectorTest {
    private static <T> T find(Container root, Class<T> type) {
        for (var child : root.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container container) {
                T match = find(container, type);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static Catalog catalog(Story.Entry entry) {
        var catalog = new Catalog(KindredTheme.FOREST, entry);
        catalog.preview.setSize(560, 500);
        catalog.preview.doLayout();
        return catalog;
    }

    @Test void checkedAndDisabledStayInSyncWithoutDuplicateEvents() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = catalog(Story.Entry.CHECKBOX);
            var inspector = catalog.inspector;
            var checked = find(inspector, JCheckBox.class);
            var story = catalog.preview.currentStory();
            var fields = story.controls().fields();
            find(inspector, JTextField.class).setText("Visible");
            assert ((StoryControls.Text) fields.getFirst()).read().get().equals("Visible");
            checked.doClick(0);
            assert ((StoryControls.Flag) fields.get(1)).read().getAsBoolean();
            assert inspector.events.isEmpty();
            var stage = story.stage();
            stage.resume();
            stage.key(ButtonBase.Key.SPACE, true);
            stage.key(ButtonBase.Key.SPACE, true);
            stage.key(ButtonBase.Key.SPACE, false);
            assert !checked.isSelected();
            assert inspector.events.size() == 1;
            ((StoryControls.Flag) fields.get(2)).write().accept(true);
            stage.pointerDown(280, 234);
            stage.pointerUp(280, 234);
            assert inspector.events.size() == 1;
            inspector.clear.doClick(0);
            assert inspector.events.isEmpty();
        });
    }

    @Test void resetDetachesOldActionsAndRestoresValue() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = catalog(Story.Entry.PARTIAL);
            var old = catalog.preview.currentStory();
            var slider = find(catalog.inspector, JSlider.class);
            assert slider.getValue() == 60;
            slider.setValue(88);
            assert ((StoryControls.Number) old.controls().fields().get(1)).read().getAsInt() == 88;
            old.controls().emit("before");
            catalog.preview.getActionMap().get("ctrl R").actionPerformed(null);
            old.controls().emit("after");
            assert catalog.inspector.events.isEmpty();
            assert find(catalog.inspector, JSlider.class).getValue() == 60;
        });
    }

    @Test void skillsRestoresFocusAfterKeyboardPracticeAndPointerConfirmation() {
        var story = Story.Entry.SKILLS.factory.create(KindredTheme.FOREST, String::length);
        story.arrange(560, 420);
        var stage = story.stage();
        var canvas = new com.kindred.ui.Bounds(0, 0, 560, 420);
        stage.resume();
        stage.traverse(false);
        for (int i = 0; i < 5; i++) {
            stage.key(ButtonBase.Key.ENTER, true);
            stage.key(ButtonBase.Key.ENTER, false);
        }
        assert stage.inspect(canvas).items().stream()
                .anyMatch(item -> item.focused() && item.semantics().name().equals("Reset progress"));
        stage.key(ButtonBase.Key.ENTER, true);
        stage.key(ButtonBase.Key.ENTER, false);
        var confirm = stage.inspect(canvas).items().stream()
                .filter(item -> item.tabOrder() == 2).findFirst().orElseThrow().bounds();
        stage.pointerDown(confirm.x() + 2, confirm.y() + 2);
        stage.pointerUp(confirm.x() + 2, confirm.y() + 2);
        assert stage.inspect(canvas).items().stream()
                .anyMatch(item -> item.focused() && item.semantics().name().equals("Show percentage"));
    }

    @Test void practiceUpdatesSliderAndLogOnce() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = catalog(Story.Entry.SKILLS);
            var stage = catalog.preview.currentStory().stage();
            stage.resume();
            stage.traverse(false);
            stage.key(ButtonBase.Key.ENTER, true);
            stage.key(ButtonBase.Key.ENTER, false);
            assert find(catalog.inspector, JSlider.class).getValue() == 20;
            assert catalog.inspector.events.size() == 1;
        });
    }
}

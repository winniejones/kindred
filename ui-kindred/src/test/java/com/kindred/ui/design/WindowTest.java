package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class WindowTest {
    @Test void modalTrapsInputAndRestoresFocus() {
        int[] actions = {0};
        var trigger = new KindredButton("Open", () -> actions[0]++);
        var stage = new UiStage(new UiBox(10, 0, trigger));
        stage.arrange(0, 0, 400);
        stage.resume();
        assert trigger.control().focused();
        var cancel = new KindredButton("Cancel", stage::closeModal);
        var accept = new KindredButton("Confirm", stage::closeModal);
        stage.openModal(new UiRow(12, List.of(cancel, accept)));
        assert cancel.control().focused() && !trigger.control().focused();
        stage.pointerDown(12, 12);
        stage.pointerUp(12, 12);
        assert actions[0] == 0;
        stage.traverse(true);
        assert accept.control().focused();
        stage.traverse(false);
        assert cancel.control().focused();
        stage.key(ButtonBase.Key.ENTER, true);
        stage.key(ButtonBase.Key.ENTER, false);
        assert trigger.control().focused() && !cancel.control().focused();
        assert !stage.closeModal();
    }

    @Test void resizingRecomputesNestedHitTargets() {
        int[] clicks = {0};
        var button = new KindredButton("Right", () -> clicks[0]++);
        var row = new UiRow(10, List.of(new UiSpacer(0), button));
        var root = new UiBox(5, 0, new UiColumn(4, List.of(new UiSpacer(10), row)));
        assert root.measure(200).height() == 68;
        var stage = new UiStage(root);
        stage.arrange(0, 0, 200);
        stage.pointerDown(110, 20);
        stage.pointerUp(110, 20);
        stage.arrange(0, 0, 400);
        stage.pointerDown(110, 20);
        stage.pointerUp(110, 20);
        assert clicks[0] == 1;
    }
}

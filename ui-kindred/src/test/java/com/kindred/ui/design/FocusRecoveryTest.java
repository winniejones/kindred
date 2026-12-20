package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class FocusRecoveryTest {
    private int actions;
    private final KindredButton first = button("First");
    private final KindredButton second = button("Second");
    private final KindredButton third = button("Third");
    private final UiStage stage = new UiStage(new UiColumn(0, List.of(first, second, third)));
    private final Bounds area = new Bounds(0, 0, 160, 132);

    private KindredButton button(String name) {
        return new KindredButton(name, () -> actions++);
    }

    private void start() {
        stage.arrange(area);
        stage.resume();
        stage.traverse(false);
        assert second.control().focused();
    }

    @Test void disabledControlYieldsToSuccessorWithoutForwardingRelease() {
        start();
        stage.key(ButtonBase.Key.SPACE, true);
        second.control().setEnabled(false);
        stage.arrange(area);
        assert third.control().focused();
        stage.key(ButtonBase.Key.SPACE, false);
        assert actions == 0;
        second.control().setEnabled(true);
        stage.arrange(area);
        assert third.control().focused() && !second.control().focused();
    }

    @Test void emptyLayoutRecoversAndCancelsPointerCapture() {
        start();
        stage.pointerDown(10, 55);
        stage.arrange(new Bounds(0, 0, 0, 0));
        assert !second.control().pressed();
        stage.arrange(area);
        assert stage.inspect(area).items().stream().filter(UiInspection.Item::focused).count() == 1;
        stage.pointerUp(10, 55);
        assert actions == 0;
    }

    @Test void suspendedHostKeepsFocusDuringModalChanges() {
        start();
        stage.suspend();
        var dialog = button("Cancel");
        stage.openModal(dialog);
        stage.arrange(area);
        assert !dialog.control().focused();
        stage.closeModal();
        assert !second.control().focused();
        stage.resume();
        assert second.control().focused();
    }

    @Test void underlyingUpdatesWaitForModalDismissal() {
        start();
        var dialog = button("Cancel");
        stage.openModal(dialog);
        second.control().setEnabled(false);
        stage.arrange(area);
        assert dialog.control().focused() && !third.control().focused();
        stage.closeModal();
        assert third.control().focused() && !dialog.control().focused();
    }

    @Test void externalUpdatesRespectHostFocusAndRevealTheSuccessor() {
        var list = new UiStage(new UiScrollArea(44, new UiColumn(0, List.of(first, second))));
        list.arrange(0, 0, 160);
        list.resume();
        first.control().setEnabled(false);
        list.reconcileFocus();
        assert second.control().focused();
        var last = list.inspect(area).items().getLast();
        assert last.visible().equals(last.bounds());
        list.suspend();
        first.control().setEnabled(true);
        list.reconcileFocus();
        assert list.inspect(area).items().stream().noneMatch(UiInspection.Item::focused);
    }

    @Test void allDisabledWaitsForAnEligibleControl() {
        start();
        for (var button : List.of(first, second, third)) button.control().setEnabled(false);
        stage.arrange(area);
        assert stage.inspect(area).items().stream().noneMatch(UiInspection.Item::focused);
        third.control().setEnabled(true);
        stage.arrange(area);
        assert third.control().focused();
    }
}

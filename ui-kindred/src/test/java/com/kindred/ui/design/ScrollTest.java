package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScrollTest {
    private int selected;
    private final UiScrollArea scroll;
    private final UiStage stage;

    ScrollTest() {
        var buttons = new ArrayList<UiNode>();
        for (int i = 1; i <= 50; i++) {
            int index = i;
            buttons.add(new KindredButton("Entry " + i, () -> selected = index));
        }
        scroll = new UiScrollArea(70, new UiColumn(6, buttons));
        stage = new UiStage(new UiColumn(0, List.of(new UiSpacer(20), scroll)));
        stage.arrange(0, 0, 200);
        stage.resume();
    }

    private void click(int y) {
        stage.pointerDown(10, y);
        stage.pointerUp(10, y);
    }

    @Test void onlyVisiblePixelsAcceptClicks() {
        click(90);
        assert selected == 0;
        click(89);
        assert selected == 2;
        assert stage.wheel(10, 40, 20);
        click(19);
        assert selected == 2;
        click(20);
        assert selected == 1;
    }

    @Test void traversingRevealsAndWraps() {
        stage.traverse(false);
        assert scroll.offset() == 24;
        stage.traverse(true);
        assert scroll.offset() == 0;
        stage.traverse(true);
        assert scroll.offset() == scroll.maximum();
        click(89);
        assert selected == 50;
        stage.traverse(false);
        assert scroll.offset() == 0;
    }

    @Test void wheelRespectsViewportAndModal() {
        assert !stage.wheel(10, 19, 50);
        stage.openModal(new UiSpacer(20));
        assert !stage.wheel(10, 30, 50);
        stage.closeModal();
        assert stage.wheel(10, 30, Integer.MAX_VALUE);
        assert scroll.offset() == scroll.maximum();
        assert !stage.wheel(10, 30, 1);
        assert stage.wheel(10, 30, Integer.MIN_VALUE);
        assert scroll.offset() == 0;
    }

    @Test void wheelDuringPressDoesNotActivateAnotherEntry() {
        stage.pointerDown(10, 30);
        stage.wheel(10, 30, 50);
        stage.pointerUp(10, 30);
        assert selected == 0;
    }

    @Test void nestedAreaHandsOffAtBoundary() {
        var inner = new UiScrollArea(60, new UiSpacer(100));
        var outer = new UiScrollArea(80, new UiColumn(0, List.of(inner, new UiSpacer(100))));
        var nested = new UiStage(outer);
        nested.arrange(0, 0, 100);
        assert nested.wheel(5, 5, 50);
        assert inner.offset() == 40 && outer.offset() == 0;
        assert nested.wheel(5, 5, 50);
        assert outer.offset() == 50;
    }
}

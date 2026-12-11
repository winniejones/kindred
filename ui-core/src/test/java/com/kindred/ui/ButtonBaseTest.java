package com.kindred.ui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ButtonBaseTest {
    private int actions;
    private final ButtonBase button = new ButtonBase(() -> actions++);

    @Test void releaseMustMatchPressInside() {
        button.pointerUp(true);
        button.pointerDown(true);
        button.pointerUp(false);
        assertEquals(0, actions);
        button.pointerDown(true);
        assertTrue(button.pressed());
        button.pointerUp(true);
        button.pointerUp(true);
        assertEquals(1, actions);
    }

    @Test void focusLossAndDisablingCancelActivation() {
        button.pointerDown(true);
        button.focus(false);
        button.pointerUp(true);
        button.focus(true);
        button.keyDown(ButtonBase.Key.ENTER);
        button.setEnabled(false);
        button.keyUp(ButtonBase.Key.ENTER);
        button.pointerDown(true);
        button.pointerUp(true);
        assertFalse(button.focused());
        assertEquals(0, actions);
    }

    @Test void keyboardRepeatDoesNotDuplicateActions() {
        button.focus(true);
        for (var key : ButtonBase.Key.values()) {
            button.keyDown(key);
            button.keyDown(key);
            button.keyUp(key);
        }
        assertEquals(2, actions);
    }

    @Test void adjacentBoundsDoNotShareAnEdge() {
        var bounds = new Bounds(2, 4, 10, 8);
        assertTrue(bounds.contains(2, 4));
        assertFalse(bounds.contains(12, 4));
        assertFalse(bounds.contains(2, 12));
    }
}

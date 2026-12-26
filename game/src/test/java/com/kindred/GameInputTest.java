package com.kindred;

import com.kindred.engine.input.InputState;
import com.kindred.engine.input.Keyboard;
import com.kindred.ui.*;
import com.kindred.ui.design.KindredButton;
import java.awt.Canvas;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static java.awt.event.KeyEvent.*;

class GameInputTest implements GameInput.Host {
    private final Canvas canvas = new Canvas();
    private final Keyboard keyboard = new Keyboard();
    private final InputState legacy = new InputState();
    private final GameInput route = new GameInput(canvas, 320, 200, keyboard, legacy, this);
    private final List<Integer> world = new ArrayList<>();
    private final List<Integer> typed = new ArrayList<>();
    private boolean chat;
    private int presses, releases, clicks;

    GameInputTest() { canvas.setSize(640, 400); }

    public boolean chatting() { return chat; }
    public void chatFocus(boolean focused) { chat = focused; }
    public void type(KeyEvent event) {
        typed.add(event.getKeyCode());
        if (event.getKeyCode() == VK_ESCAPE) chat = false;
    }
    public void worldPress(int code) { world.add(code); }
    public void updatePanels() {
        if (legacy.isButtonPressed(1)) {
            presses++;
            chat = legacy.mouseY >= 150;
        }
        if (legacy.isButtonReleased(1)) releases++;
    }

    private void down(int key, int modifiers) {
        route.keyPressed(new KeyEvent(canvas, KEY_PRESSED, 0, modifiers, key, CHAR_UNDEFINED));
    }

    private void up(int key) {
        route.keyReleased(new KeyEvent(canvas, KEY_RELEASED, 0, 0, key, CHAR_UNDEFINED));
    }

    private void tick() {
        route.drain();
        keyboard.update();
    }

    private void mouse(int id, int x, int y) {
        var event = new MouseEvent(canvas, id, 0, 0, x, y, 1, false, 1);
        if (id == MouseEvent.MOUSE_PRESSED) route.mousePressed(event);
        else route.mouseReleased(event);
    }

    @Test void chatCancelsMovementAndAttackAndDoesNotReplayHeldKeys() {
        down(VK_W, 0);
        down(VK_SPACE, 0);
        assert world.isEmpty();
        tick();
        assert keyboard.up && keyboard.space;
        down(VK_ENTER, CTRL_DOWN_MASK);
        up(VK_ENTER);
        tick();
        assert chat && !keyboard.up && !keyboard.space;
        up(VK_SPACE);
        down(VK_E, 0);
        down(VK_ENTER, 0);
        down(VK_ENTER, 0);
        up(VK_ENTER);
        down(VK_ESCAPE, 0);
        down(VK_W, 0);
        down(VK_E, 0);
        tick();
        assert !chat && !keyboard.up && !keyboard.space;
        assert typed.equals(List.of(VK_E, VK_ENTER, VK_ESCAPE));
        assert world.equals(List.of(VK_W, VK_SPACE));
        up(VK_W);
        down(VK_W, 0);
        tick();
        assert keyboard.up;
    }

    @Test void legacyClickAndTypingInOneTickRespectOrdering() {
        down(VK_A, 0);
        mouse(MouseEvent.MOUSE_PRESSED, 20, 320);
        mouse(MouseEvent.MOUSE_RELEASED, 20, 320);
        down(VK_B, 0);
        down(VK_F, 0);
        tick();
        assert presses == 1 && releases == 1 && chat && !keyboard.left;
        assert typed.equals(List.of(VK_B, VK_F)) && world.equals(List.of(VK_A));
    }

    @Test void panelOwnsDragAndModalBlocksOutsideClicksAndRepeatedEscape() {
        var stage = new UiStage(new KindredButton("Open", () -> clicks++));
        route.show(stage, new Bounds(10, 10, 150, 100));
        mouse(MouseEvent.MOUSE_PRESSED, 24, 24);
        mouse(MouseEvent.MOUSE_RELEASED, 630, 350);
        tick();
        assert clicks == 0 && releases == 0;
        stage.openModal(new KindredButton("OK", () -> clicks++));
        mouse(MouseEvent.MOUSE_PRESSED, 630, 350);
        mouse(MouseEvent.MOUSE_RELEASED, 630, 350);
        down(VK_SPACE, 0);
        down(VK_ESCAPE, 0);
        down(VK_ESCAPE, 0);
        up(VK_SPACE);
        tick();
        assert !stage.hasModal() && route.panel() == stage;
        assert presses == 0 && releases == 0 && clicks == 0 && world.isEmpty();
        up(VK_ESCAPE);
        down(VK_ESCAPE, 0);
        tick();
        assert route.panel() == null;
    }

    @Test void windowBlurCancelsWorldAndPointer() {
        down(VK_SPACE, 0);
        route.focusLost(new FocusEvent(canvas, FocusEvent.FOCUS_LOST));
        tick();
        assert !keyboard.space;
        route.focusGained(new FocusEvent(canvas, FocusEvent.FOCUS_GAINED));
        tick();
        route.show(new UiStage(new KindredButton("Test", () -> clicks++)), new Bounds(10, 10, 150, 100));
        mouse(MouseEvent.MOUSE_PRESSED, 22, 22);
        route.focusLost(new FocusEvent(canvas, FocusEvent.FOCUS_LOST));
        route.focusGained(new FocusEvent(canvas, FocusEvent.FOCUS_GAINED));
        mouse(MouseEvent.MOUSE_RELEASED, 22, 22);
        tick();
        assert clicks == 0;
        mouse(MouseEvent.MOUSE_PRESSED, 22, 22);
        mouse(MouseEvent.MOUSE_RELEASED, 22, 22);
        tick();
        assert clicks == 1;
    }

    @Test void wheelAndDisabledTargetsDoNotReachLegacyPanels() {
        var disabled = new KindredButton("Disabled", () -> clicks++);
        disabled.control().setEnabled(false);
        var scroll = new UiScrollArea(60, new UiColumn(0, List.of(disabled, new UiSpacer(160))));
        route.show(new UiStage(scroll), new Bounds(10, 10, 150, 60));
        for (int y : new int[]{30, 130}) {
            mouse(MouseEvent.MOUSE_PRESSED, 30, y);
            mouse(MouseEvent.MOUSE_RELEASED, 30, y);
        }
        route.mouseWheelMoved(new MouseWheelEvent(canvas, MouseEvent.MOUSE_WHEEL, 0, 0, 40, 50,
                0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, 1));
        tick();
        assert scroll.offset() == 48;
        assert clicks == 0 && presses == 0 && releases == 0;
    }

    @Test void dockedSidebarOnlyTakesKeysWhileFocused() {
        var stage = new UiStage(new KindredButton("Skills", () -> clicks++));
        route.dock(stage, new Bounds(220, 0, 100, 100));
        down(VK_W, 0);
        tick();
        assert keyboard.up;
        down(VK_F6, 0);
        up(VK_F6);
        down(VK_SPACE, 0);
        up(VK_SPACE);
        tick();
        assert clicks == 1 && !keyboard.up && !keyboard.space;
        down(VK_ESCAPE, 0);
        up(VK_ESCAPE);
        down(VK_W, 0);
        tick();
        assert !keyboard.up && route.panel() == stage;
        up(VK_W);
        down(VK_W, 0);
        tick();
        assert keyboard.up;
        mouse(MouseEvent.MOUSE_PRESSED, 500, 20);
        mouse(MouseEvent.MOUSE_RELEASED, 500, 20);
        tick();
        assert clicks == 2 && !keyboard.up;
        mouse(MouseEvent.MOUSE_PRESSED, 20, 320);
        mouse(MouseEvent.MOUSE_RELEASED, 20, 320);
        down(VK_E, 0);
        tick();
        assert chat && typed.equals(List.of(VK_E)) && route.panel() == stage;
        assert presses == 1 && releases == 1;
    }

    @Test void scaledInputRejectsOutsideAndZeroSizedSurfaces() {
        var view = new GameViewport(320, 200, 800, 600);
        assert view.logicalX(400) == 160 && view.logicalY(300) == 100;
        assert view.logicalX(799) == 319 && view.logicalY(599) == 199;
        assert view.logicalX(-1) == -1 && view.logicalY(600) == -1;
        assert new GameViewport(320, 200, 0, 0).logicalX(0) == -1;
    }
}

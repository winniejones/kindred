package com.kindred;

import com.kindred.engine.entity.components.ExperienceComponent;
import com.kindred.engine.input.InputState;
import com.kindred.engine.input.Keyboard;
import com.kindred.game.text.PlayerTextResolver;
import com.kindred.ui.*;
import java.awt.Canvas;
import java.awt.event.*;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class SkillsPresenterTest implements GameInput.Host {
    private final Canvas canvas = new Canvas();
    private final InputState legacy = new InputState();
    private final GameInput input = new GameInput(canvas, 900, 500, new Keyboard(), legacy, this);
    private final Bounds area = new Bounds(0, 0, 900, 500);
    private ExperienceComponent xp = new ExperienceComponent(1, 15, 100);
    private int player = 1;
    private final SkillsPresenter presenter = new SkillsPresenter(input, PlayerTextResolver.forLocale(Locale.ENGLISH),
            () -> player, id -> xp);

    SkillsPresenterTest() { canvas.setSize(900, 500); }

    public boolean chatting() { return false; }
    public void chatFocus(boolean focused) {}
    public void type(KeyEvent event) { throw new AssertionError(); }
    public void worldPress(int code) { throw new AssertionError(); }
    public void updatePanels() { throw new AssertionError(); }

    private void press(int code) {
        input.keyPressed(new KeyEvent(canvas, KeyEvent.KEY_PRESSED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
        input.keyReleased(new KeyEvent(canvas, KeyEvent.KEY_RELEASED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
        input.drain();
    }

    private UiInspection.Item item(UiSemantics.Role role) {
        return input.panel().inspect(area).items().stream().filter(i -> i.semantics().role() == role)
                .findFirst().orElseThrow();
    }

    @Test void levelChangePreservesFocusUnitsAndLongValues() {
        presenter.open();
        var original = input.panel();
        assert item(UiSemantics.Role.PROGRESS).semantics().value().equals("15 / 100");
        press(KeyEvent.VK_SPACE);
        assert xp.currentXP == 15;
        xp.currentLevel = 2;
        xp.currentXP = 3000000000L;
        xp.xpToNextLevel = 4000000000L;
        presenter.refresh();
        assert input.panel() == original;
        assert item(UiSemantics.Role.CHECKBOX).focused();
        assert item(UiSemantics.Role.CHECKBOX).semantics().value().equals("checked");
        var progress = item(UiSemantics.Role.PROGRESS).semantics();
        assert progress.name().contains("Level 2");
        assert progress.value().equals("3000000000 / 4000000000");
        assert original.inspect(area).items().stream().filter(i -> i.tabOrder() > 0).count() == 2;
        press(KeyEvent.VK_TAB);
        press(KeyEvent.VK_ENTER);
        assert input.panel() == null;
    }

    @Test void missingOrReassignedPlayerCannotExposeStaleData() {
        presenter.open();
        player++;
        presenter.refresh();
        assert input.panel() == null;
        presenter.open();
        xp = null;
        presenter.refresh();
        assert input.panel() == null;
        presenter.open();
        assert input.panel() == null;
    }

    @Test void outsideClickAndEscapeDismissWithoutClickThrough() {
        presenter.open();
        input.mousePressed(new MouseEvent(canvas, MouseEvent.MOUSE_PRESSED, 0, 0, 2, 2, 1, false, 1));
        input.mouseReleased(new MouseEvent(canvas, MouseEvent.MOUSE_RELEASED, 0, 0, 2, 2, 1, false, 1));
        input.drain();
        assert input.panel() == null && !legacy.isButtonDown(1);
        presenter.open();
        press(KeyEvent.VK_ESCAPE);
        assert input.panel() == null;
    }
}

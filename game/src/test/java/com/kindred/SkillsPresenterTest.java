package com.kindred;

import com.kindred.engine.entity.components.ExperienceComponent;
import com.kindred.engine.entity.components.HealthComponent;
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
            () -> player, id -> xp, text -> text.length() * 8);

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

    @Test void longerTranslationAndLargeThresholdKeepFocusAndScaledHitTargets() {
        canvas.setSize(1800, 1000);
        var localized = new SkillsPresenter(input, PlayerTextResolver.forLocale(Locale.forLanguageTag("zz")),
                () -> player, id -> xp, text -> text.length() * 8);
        localized.open();
        var original = input.panel();
        int initialWidth = item(UiSemantics.Role.WINDOW).bounds().width();
        press(KeyEvent.VK_SPACE);
        xp.currentLevel = 98;
        xp.currentXP = 9000000000000000000L;
        xp.xpToNextLevel = Long.MAX_VALUE;
        localized.refresh();
        assert input.panel() == original;
        assert item(UiSemantics.Role.CHECKBOX).focused();
        var window = item(UiSemantics.Role.WINDOW).bounds();
        var progress = item(UiSemantics.Role.PROGRESS);
        var text = progress.semantics().name() + "     " + progress.semantics().value();
        assert progress.bounds().width() >= text.length() * 8;
        assert window.width() > initialWidth && window.width() <= area.width();
        assert window.x() == (area.width() - window.width()) / 2;
        var close = item(UiSemantics.Role.BUTTON).bounds();
        int x = (close.x() + 4) * 2;
        int y = (close.y() + 4) * 2;
        assert x < area.width() - initialWidth;
        input.mousePressed(new MouseEvent(canvas, MouseEvent.MOUSE_PRESSED, 0, 0, x, y, 1, false, 1));
        input.drain();
        assert input.panel() == original && item(UiSemantics.Role.BUTTON).focused();
        input.mouseReleased(new MouseEvent(canvas, MouseEvent.MOUSE_RELEASED, 0, 0, x, y, 1, false, 1));
        input.drain();
        assert input.panel() == null;
    }

    @Test void shiftTabAndBlurCancelPendingCloseWithoutLosingSelection() {
        presenter.open();
        press(KeyEvent.VK_SPACE);
        input.keyPressed(new KeyEvent(canvas, KeyEvent.KEY_PRESSED, 0, KeyEvent.SHIFT_DOWN_MASK,
                KeyEvent.VK_TAB, KeyEvent.CHAR_UNDEFINED));
        input.keyReleased(new KeyEvent(canvas, KeyEvent.KEY_RELEASED, 0, 0,
                KeyEvent.VK_TAB, KeyEvent.CHAR_UNDEFINED));
        input.drain();
        assert item(UiSemantics.Role.BUTTON).focused();
        input.keyPressed(new KeyEvent(canvas, KeyEvent.KEY_PRESSED, 0, 0,
                KeyEvent.VK_SPACE, KeyEvent.CHAR_UNDEFINED));
        input.focusLost(new FocusEvent(canvas, FocusEvent.FOCUS_LOST));
        input.focusGained(new FocusEvent(canvas, FocusEvent.FOCUS_GAINED));
        input.keyReleased(new KeyEvent(canvas, KeyEvent.KEY_RELEASED, 0, 0,
                KeyEvent.VK_SPACE, KeyEvent.CHAR_UNDEFINED));
        input.drain();
        assert input.panel() != null;
        assert item(UiSemantics.Role.BUTTON).focused();
        assert item(UiSemantics.Role.CHECKBOX).semantics().value().equals("checked");
        press(KeyEvent.VK_ENTER);
        assert input.panel() == null;
    }

    private UiInspection.Item named(String name) {
        return input.panel().inspect(area).items().stream().filter(i -> i.semantics().name().equals(name))
                .findFirst().orElseThrow();
    }

    private void click(String name) {
        var b = named(name).bounds();
        int x = b.x() + b.width() / 2;
        int y = b.y() + b.height() / 2;
        input.mousePressed(new MouseEvent(canvas, MouseEvent.MOUSE_PRESSED, 0, 0, x, y, 1, false, 1));
        input.mouseReleased(new MouseEvent(canvas, MouseEvent.MOUSE_RELEASED, 0, 0, x, y, 1, false, 1));
        input.drain();
    }

    private HealthComponent health = new HealthComponent(110);

    private void dock() {
        presenter.dock(new Bounds(722, 230, 176, 268), new Bounds(722, 180, 176, 50), id -> health);
    }

    @Test void statsRefreshIndependentlyAndPreserveFocus() {
        dock();
        click("Options");
        var stage = input.panel();
        health.takeDamage(15);
        xp.currentLevel = 2;
        xp.currentXP = 65;
        xp.xpToNextLevel = 150;
        presenter.refresh();
        assert input.panel() == stage && named("XP as %").focused();
        assert named("HP").semantics().value().equals("95 / 110");
        assert named("Lv 2").tabOrder() == 0;
        click("XP as %");
        click("Skills");
        var labels = new java.util.ArrayList<String>();
        stage.paint(new UiRenderer() {
            public void fill(Bounds b, int color) {}
            public void centeredText(Bounds b, String value, int color) { labels.add(value); }
        });
        assert labels.contains("XP 43%") : labels;
        health.heal(5);
        xp = null;
        presenter.refresh();
        assert named("HP").semantics().value().equals("100 / 110");
        assert named("XP").semantics().value().equals("-");
        player = -1;
        presenter.refresh();
        assert named("HP").semantics().value().equals("-");
        assert named("Lv -").tabOrder() == 0;
    }

    @Test void dockedOptionsShareUnitsAndDetailsRestoreFocus() {
        dock();
        assert named("XP").semantics().value().equals("15 / 100");
        assert input.panel().inspect(area).items().stream().noneMatch(UiInspection.Item::focused);
        press(KeyEvent.VK_F6);
        assert named("Skills").focused();
        press(KeyEvent.VK_TAB);
        press(KeyEvent.VK_ENTER);
        assert named("XP as %").focused();
        press(KeyEvent.VK_SPACE);
        click("Details");
        assert input.panel().hasModal() && named("Show percentage").semantics().value().equals("checked");
        press(KeyEvent.VK_F6);
        assert named("Show percentage").focused();
        click("Show percentage");
        click("Close");
        assert !input.panel().hasModal() && named("Details").focused();
        assert named("XP as %").semantics().value().equals("unchecked");
        int y = named("XP as %").bounds().y();
        click("Close");
        assert named("Skills").focused() && named("XP as %").bounds().y() == y - 102;
        click("Skills");
        assert named("Details").focused() && named("XP").bounds().y() > named("XP as %").bounds().y();
        assert xp.currentXP == 15;
    }

    @Test void dockedDetailsCannotRetainOldPlayerProgress() {
        dock();
        click("Details");
        player++;
        xp = new ExperienceComponent(3, 80, 225);
        presenter.refresh();
        assert !input.panel().hasModal() && named("XP").semantics().value().equals("80 / 225");
        xp = null;
        presenter.refresh();
        assert named("Details").disabled();
        assert input.panel().inspect(area).items().stream()
                .noneMatch(i -> i.semantics().role() == UiSemantics.Role.PROGRESS
                        && i.bounds().y() >= 230);
        assert named("XP").semantics().value().equals("-");
        xp = new ExperienceComponent();
        presenter.refresh();
        assert !named("Details").disabled() && named("XP").semantics().value().equals("0 / 100");
    }
}

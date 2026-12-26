package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredTheme;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SidebarStoryTest {
    private final Bounds canvas = new Bounds(0, 0, 560, 420);
    private final Story story = Story.Entry.SIDEBAR.factory.create(KindredTheme.FOREST, String::length);
    private final UiStage stage = story.stage();

    SidebarStoryTest() {
        story.arrange(canvas.width(), canvas.height());
        stage.resume();
    }

    private UiInspection.Item item(String name) {
        return stage.inspect(canvas).items().stream().filter(i -> name.equals(i.semantics().name()))
                .findFirst().orElseThrow();
    }

    private void click(Bounds b) {
        stage.pointerDown(b.x() + 2, b.y() + 2);
        stage.pointerUp(b.x() + 2, b.y() + 2);
    }

    private void enter() {
        stage.key(ButtonBase.Key.ENTER, true);
        stage.key(ButtonBase.Key.ENTER, false);
    }

    @Test void closingUpperSlotReflowsBothOrdersAndRestoresLauncherFocus() {
        int top = item("XP").bounds().y();
        assert item("Trail").bounds().y() == top + 102;
        click(item("Close").bounds());
        assert item("Skills").focused();
        assert item("Trail").bounds().y() == top;
        enter();
        assert item("Details").focused();
        assert item("XP").bounds().y() == top + 102;
        click(item("Close options").bounds());
        assert item("Options").focused();
        assert item("XP").bounds().y() == top;
        enter();
        assert item("Trail").focused();
        assert item("Trail").bounds().y() == top + 102;
        stage.traverse(true);
        assert item("Close").focused();
        enter();
        assert item("Skills").focused();
    }

    @Test void detailsShareUnitsAndProgressAndBlockThePath() {
        var walk = item("Walk  +5 XP").bounds();
        enter();
        assert item("XP").semantics().value().equals("40 / 100");
        click(item("Details").bounds());
        assert stage.hasModal() && item("Show percentage").focused();
        enter();
        assert item("Show percentage").semantics().value().equals("checked");
        var slider = (StoryControls.Number) story.controls().fields().getFirst();
        slider.write().accept(70);
        assert item("XP").semantics().value().equals("70 / 100");
        click(walk);
        assert slider.read().getAsInt() == 70;
        assert stage.closeModal() && item("Details").focused();
        var labels = new ArrayList<String>();
        stage.paint(new UiRenderer() {
            public void fill(Bounds b, int color) {}
            public void centeredText(Bounds b, String text, int color) { labels.add(text); }
        });
        assert labels.stream().anyMatch(text -> text.contains("70%"));
        enter();
        assert item("Show percentage").semantics().value().equals("checked");
        stage.traverse(false);
        enter();
        assert !stage.hasModal() && item("Details").focused();
        click(walk);
        assert slider.read().getAsInt() == 75;
    }

    @Test void reducedHeightKeepsBothCloseActionsReachable() {
        story.arrange(480, 210);
        for (String name : List.of("Close", "Close options")) {
            var b = item(name).bounds();
            assert b.height() >= 24 && b.y() + b.height() <= 210;
            click(b);
        }
        assert stage.inspect(canvas).items().stream().filter(i -> i.tabOrder() > 0).count() == 3;
    }

    @Test void focusRequestsRespectActiveLayerAndHostFocus() {
        var first = new com.kindred.ui.design.KindredButton("First", () -> {});
        var second = new com.kindred.ui.design.KindredButton("Second", () -> {});
        var host = new UiStage(new UiColumn(0, List.of(first, second)));
        host.arrange(canvas);
        assert !host.requestFocus(second.control());
        host.resume();
        second.control().setEnabled(false);
        assert !host.requestFocus(second.control());
        second.control().setEnabled(true);
        assert host.requestFocus(second.control());
        host.openModal(new UiSpacer(30));
        assert !host.requestFocus(first.control());
        host.closeModal();
        assert second.control().focused();
    }
}

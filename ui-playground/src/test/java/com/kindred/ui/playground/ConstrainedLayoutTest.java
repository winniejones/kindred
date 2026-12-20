package com.kindred.ui.playground;

import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class ConstrainedLayoutTest {
    @Test void checkboxPaintAndClicksStayInsideAssignedBounds() {
        String label = "A long accessible name that cannot fit";
        for (int width : new int[]{0, 1, 12, 34, 80, 320}) {
            for (int height : new int[]{1, 12, 40}) {
                var box = new KindredCheckbox(label, true, value -> {});
                var stage = new UiStage(box);
                var b = new Bounds(4, 3, width, height);
                stage.arrange(b);
                var image = new BufferedImage(370, 56, BufferedImage.TYPE_INT_ARGB);
                var graphics = image.createGraphics();
                try {
                    stage.paint(new Java2dRenderer(graphics));
                } finally {
                    graphics.dispose();
                }
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        if (!b.contains(x, y)) assert image.getRGB(x, y) == 0 : b;
                    }
                }
                assert box.semantics().name().equals(label);
                stage.pointerDown(4 + width, 3);
                stage.pointerUp(4 + width, 3);
                assert box.checked();
                if (width > 0) {
                    stage.pointerDown(4, 3);
                    stage.pointerUp(4, 3);
                    assert !box.checked();
                }
            }
        }
    }

    @Test void longLabelPreservesItsPrefixAndLeavesRoomForTheIndicator() {
        var image = new BufferedImage(138, 40, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        try {
            var renderer = new Java2dRenderer(graphics);
            var metrics = graphics.getFontMetrics();
            String suffix = metrics.getFont().canDisplay('…') ? "…" : "...";
            var b = new Bounds(28, 0, metrics.stringWidth("ABC" + suffix), 40);
            renderer.ellipsizedText(b, "ABCDEFGHIJKLMNOPQRSTUVWXYZ", 0xffffffff);
            var expected = image.getRGB(0, 0, 138, 40, null, 0, 138);
            assert java.util.Arrays.stream(expected).anyMatch(pixel -> pixel != 0);
            graphics.setBackground(new java.awt.Color(0, true));
            graphics.clearRect(0, 0, 138, 40);
            renderer.centeredText(b, "ABC" + suffix, 0xffffffff);
            assert java.util.Arrays.equals(expected, image.getRGB(0, 0, 138, 40, null, 0, 138));
        } finally {
            graphics.dispose();
        }
    }

    @Test void compactDialogKeepsBothActionsVisibleAcrossResize() {
        var open = new KindredButton("Open", () -> {});
        var stage = new UiStage(open);
        var small = new Bounds(8, 6, 180, 60);
        stage.arrange(new Bounds(0, 0, 400, 300));
        stage.resume();
        int[] calls = {0};
        KindredDialog.confirm(stage, KindredTheme.FOREST, "Reset?", "Clear all points?", "Reset", () -> calls[0]++);
        stage.traverse(false);
        stage.arrange(small);
        var buttons = stage.inspect(small).items().stream().filter(i -> i.tabOrder() > 0).toList();
        assert buttons.size() == 2 && buttons.getLast().focused();
        for (var item : buttons) {
            assert item.bounds().equals(item.visible()) && item.visible().height() >= 24 : item;
        }
        stage.traverse(true);
        assert stage.inspect(small).items().stream().anyMatch(i -> i.focused() && i.tabOrder() == 1);
        var accept = buttons.getLast().bounds();
        stage.pointerDown(accept.x()+2, accept.y()+2);
        stage.pointerUp(accept.x()+2, accept.y()+2);
        assert open.control().focused() && calls[0] == 1;
    }

    @Test void scrollingDetailsDoesNotMoveActionsAndTinyDialogBlocksConfirmation() {
        var stage = new UiStage(new UiSpacer(48));
        var b = new Bounds(0, 0, 180, 48);
        stage.arrange(b);
        stage.resume();
        KindredDialog.confirm(stage, KindredTheme.DUSK, "Reset?", "Clear?", "Yes", () -> {
            throw new AssertionError();
        });
        var before = stage.inspect(b).items().getLast();
        assert stage.wheel(10, 10, 30);
        assert stage.inspect(b).items().getLast().equals(before);
        stage.arrange(new Bounds(0, 0, 100, 40));
        assert stage.inspect(b).items().stream().noneMatch(i -> i.tabOrder() > 0);
        stage.key(ButtonBase.Key.ENTER, true);
        stage.key(ButtonBase.Key.ENTER, false);
        assert stage.closeModal();
    }

    @Test void constrainedPreviewCanDismissAndRestore() {
        var story = Story.Entry.CONFIRM.factory.create(KindredTheme.DUSK, String::length);
        story.arrange(180, 60);
        var stage = story.stage();
        stage.resume();
        var canvas = new Bounds(0, 0, 180, 60);
        var items = stage.inspect(canvas).items();
        assert items.stream().filter(i -> i.tabOrder() > 0 && i.bounds().equals(i.visible())).count() == 2;
        story.arrange(0, 0);
        assert stage.inspect(canvas).items().stream().noneMatch(UiInspection.Item::focused);
        story.arrange(560, 420);
        assert stage.inspect(new Bounds(0, 0, 560, 420)).items().stream().anyMatch(UiInspection.Item::focused);
        assert stage.closeModal();
        assert stage.inspect(new Bounds(0, 0, 560, 420)).items().stream().anyMatch(UiInspection.Item::focused);
    }
}

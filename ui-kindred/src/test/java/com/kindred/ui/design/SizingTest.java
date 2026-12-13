package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SizingTest {
    private final List<Bounds> labels = new ArrayList<>();
    private final UiRenderer renderer = new UiRenderer() {
        public void fill(Bounds bounds, int color) {}
        public void centeredText(Bounds bounds, String text, int color) { labels.add(bounds); }
    };

    @Test void measuresWrappedTextAndSplitsRemainder() {
        var label = new UiText("abc", 0, 20);
        var row = new UiRow(2, List.of(label.sized(UiSize.fixed(10)),
                new UiBox(2, 0, label).sized(UiSize.wrap()), label, label));
        var stage = new UiStage(row, text -> text.length() * 5);
        stage.arrange(0, 0, 100);
        stage.paint(renderer);
        assert labels.equals(List.of(new Bounds(0, 0, 10, 20), new Bounds(14, 2, 15, 20),
                new Bounds(33, 0, 32, 20), new Bounds(67, 0, 33, 20)));
    }

    @Test void verticalFillRespectsExplicitViewport() {
        var label = new UiText("A", 0, 10);
        var stage = new UiStage(new UiColumn(5, List.of(label, label.sized(UiSize.fill()),
                label.sized(UiSize.fixed(20)))));
        stage.arrange(new Bounds(2, 3, 100, 90));
        stage.paint(renderer);
        assert labels.get(1).equals(new Bounds(2, 18, 100, 50));
        assert labels.get(2).equals(new Bounds(2, 73, 100, 20));
    }

    @Test void collapsedControlLosesCaptureAndFocus() {
        var left = new KindredButton("Fill", () -> { throw new AssertionError(); });
        var right = new KindredButton("Fixed", () -> {});
        var stage = new UiStage(new UiRow(0, List.of(left, right.sized(UiSize.fixed(100)))));
        stage.arrange(0, 0, 200);
        stage.pointerDown(5, 5);
        stage.arrange(0, 0, 60);
        stage.pointerUp(5, 5);
        assert !left.control().focused() && !left.control().pressed();
        assert right.control().focused();
        stage.paint(renderer);
        assert labels.equals(List.of(new Bounds(0, 0, 60, 44)));
    }

    @Test void oversizedReservationsShrinkWithoutOverflow() {
        var text = new UiText("A", 0, 10);
        var stage = new UiStage(new UiRow(5, List.of(text.sized(UiSize.fixed(60)),
                text.sized(UiSize.fixed(40)))));
        stage.arrange(10, 5, 55);
        stage.paint(renderer);
        assert labels.equals(List.of(new Bounds(10, 5, 30, 10), new Bounds(45, 5, 20, 10)));
    }
}

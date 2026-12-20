package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class StageTest {
    @Test void navigationAndActivation() {
        var check = new KindredCheckbox("Show percentage", false, value -> {});
        var disabled = new KindredButton("Disabled", () -> { throw new AssertionError(); });
        disabled.control().setEnabled(false);
        var button = new KindredButton("Practice", () -> {});
        var stage = new UiStage(new UiColumn(10, List.of(check, disabled, button)));
        stage.arrange(0, 0, 200);
        stage.resume();
        stage.traverse(false);
        assert button.control().focused();
        stage.traverse(true);
        assert check.activation().orElseThrow().focused();
        assert !button.control().focused();
        stage.key(ButtonBase.Key.SPACE, true);
        stage.key(ButtonBase.Key.SPACE, false);
        assert check.checked();
        stage.pointerDown(10, 10);
        stage.pointerUp(10, 110);
        assert check.checked();
        stage.pointerDown(10, 10);
        stage.suspend();
        stage.pointerUp(10, 10);
        assert check.checked();
        stage.arrange(0, 100, 200);
        stage.pointerDown(10, 110);
        stage.pointerUp(10, 110);
        assert !check.checked();
        stage.traverse(true);
        assert button.control().focused();
    }

    @Test void progressClampsAndFormats() {
        var bar = new KindredProgressBar("Tracking", 40);
        var renderer = new UiRenderer() {
            int width;
            String text;
            public void fill(Bounds b, int color) { width = b.width(); }
            public void centeredText(Bounds b, String value, int color) { text = value; }
        };
        var bounds = new Bounds(0, 0, 200, 36);
        bar.setValue(-5);
        bar.paint(renderer, bounds);
        assert renderer.width == 0;
        bar.setPercentage(true);
        bar.setValue(20);
        bar.paint(renderer, bounds);
        assert renderer.width == 100 && renderer.text.endsWith("50%");
        bar.setValue(45);
        bar.paint(renderer, bounds);
        assert renderer.width == 200;
    }
}

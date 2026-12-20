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
}

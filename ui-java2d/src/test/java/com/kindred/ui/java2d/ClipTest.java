package com.kindred.ui.java2d;

import com.kindred.ui.*;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class ClipTest {
    @Test void partialContentCannotPaintOutsideViewport() {
        var image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        try {
            var renderer = new Java2dRenderer(graphics);
            var stage = new UiStage(new UiScrollArea(40, new UiBox(0, 0xffffffff, new UiSpacer(120))));
            stage.arrange(10, 20, 80);
            stage.wheel(30, 30, 30);
            stage.paint(renderer);
            assert image.getRGB(15, 19) == 0;
            assert image.getRGB(15, 20) == 0xffffffff;
            assert image.getRGB(15, 59) == 0xffffffff;
            assert image.getRGB(15, 60) == 0;
            renderer.fill(new Bounds(0, 0, 10, 10), 0xffabcdef);
            assert image.getRGB(0, 0) == 0xffabcdef;
        } finally {
            graphics.dispose();
        }
    }
}

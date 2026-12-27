package com.kindred;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredButton;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GameOverlayRendererTest {
    @Test void fullBackdropMatchesJava2dEvenWithNestedModals() {
        compare(new Bounds(0, 0, 320, 200), BufferedImage.TYPE_INT_RGB);
    }

    @Test void partialBackdropAndOtherPixelFormatsUseJava2d() {
        compare(new Bounds(15, 20, 280, 160), BufferedImage.TYPE_INT_RGB);
        compare(new Bounds(0, 0, 320, 200), BufferedImage.TYPE_INT_ARGB);
    }

    private void compare(Bounds area, int type) {
        var original = new BufferedImage(320, 200, type);
        var optimized = new BufferedImage(320, 200, type);
        var random = new Random(42);
        int[] pixels = random.ints(320 * 200).toArray();
        original.setRGB(0, 0, 320, 200, pixels, 0, 320);
        optimized.setRGB(0, 0, 320, 200, pixels, 0, 320);
        var stage = new UiStage(new UiSpacer(30));
        stage.arrange(area);
        stage.openModal(new UiSpacer(30));
        stage.openModal(new KindredButton("Close", () -> {}));
        stage.resume();
        var g = original.createGraphics();
        try {
            stage.paint(new Java2dRenderer(g));
        } finally {
            g.dispose();
        }
        new GameOverlayRenderer(optimized).paint(stage);
        assert Arrays.equals(original.getRGB(0, 0, 320, 200, null, 0, 320),
                optimized.getRGB(0, 0, 320, 200, null, 0, 320));
    }
}

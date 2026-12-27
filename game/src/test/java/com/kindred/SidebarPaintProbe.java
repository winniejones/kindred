package com.kindred;
import com.kindred.ui.*;
import com.kindred.ui.design.*;
import com.kindred.ui.game.*;
import com.kindred.ui.java2d.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;
import java.util.Locale;

public final class SidebarPaintProbe {
    public static void main(String[] args) {
        var image = new BufferedImage(900, 500, BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        var sidebar = new SkillsSidebar(KindredTheme.FOREST, new SkillsSidebar.Labels(
                new SkillsView.Labels("Skills", "Show percentage", "Tab / Shift+Tab · Space / Enter · Esc"),
                "Options", "Details", "XP", "XP as %", "Close", "Close options"),
                new Bounds(722, 230, 176, 268), g.getFontMetrics()::stringWidth);
        var stage = sidebar.stage();
        stage.arrange(new Bounds(0,0,900,500));
        sidebar.update("Level 2 XP",65,150);
        stage.resume();
        stage.traverse(false);
        stage.key(ButtonBase.Key.ENTER,true);
        stage.key(ButtonBase.Key.ENTER,false);
        g.dispose();
        var pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
        measure("two slots", stage, image, pixels);
        var detail = stage.inspect(new Bounds(0,0,900,500)).items().stream().filter(i->i.semantics().name().equals("Details")).findFirst().orElseThrow().bounds();
        stage.pointerDown(detail.x()+2,detail.y()+2);
        stage.pointerUp(detail.x()+2,detail.y()+2);
        if (!stage.hasModal()) throw new AssertionError();
        measure("details modal Java2D", stage, image, pixels);
        measure("details modal fast backdrop", stage, image, pixels, new GameOverlayRenderer(image));
    }
    private static void measure(String label, UiStage stage, BufferedImage image,int[] pixels) {
        measure(label, stage, image, pixels, null);
    }

    private static void measure(String label, UiStage stage, BufferedImage image, int[] pixels,
                                GameOverlayRenderer overlay) {
        long[] samples = new long[3000];
        for (int i = -1500; i < samples.length; i++) {
            Arrays.fill(pixels, 0x455544);
            long start = System.nanoTime();
            if (overlay != null) {
                overlay.paint(stage);
            } else {
                var graphics = image.createGraphics();
                stage.paint(new Java2dRenderer(graphics));
                graphics.dispose();
            }
            long duration = System.nanoTime()-start;
            if (i >= 0) samples[i]=duration;
        }
        Arrays.sort(samples);
        System.out.printf(Locale.ROOT, "%s median=%.3f ms p95=%.3f ms max=%.3f ms%n", label, samples[1500]/1e6,samples[2849]/1e6,samples[2999]/1e6);
    }
}

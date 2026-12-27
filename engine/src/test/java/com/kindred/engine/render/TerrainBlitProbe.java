package com.kindred.engine.render;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public final class TerrainBlitProbe {
    public static void main(String[] args) {
        var sheet = new BufferedImage(32, 16, BufferedImage.TYPE_4BYTE_ABGR);
        var random = new Random(42);
        for (int y = 0; y < sheet.getHeight(); y++) {
            for (int x = 0; x < sheet.getWidth(); x++) {
                sheet.setRGB(x, y, random.nextInt() | 0xff000000);
            }
        }
        sheet.setRGB(16, 0, 0xffff00ff);
        var tiles = new BufferedImage[]{sheet.getSubimage(0, 0, 16, 16),
                sheet.getSubimage(16, 0, 16, 16)};
        var legacy = new Screen(900, 500);
        var cached = new Screen(900, 500);
        measure("per-pixel getRGB", legacy, tiles, false);
        measure("frame tile cache", cached, tiles, true);
        if (!Arrays.equals(legacy.pixels, cached.pixels)) throw new AssertionError("Different pixels");
    }

    private static void measure(String label, Screen screen, BufferedImage[] tiles, boolean cached) {
        long[] samples = new long[150];
        for (int frame = -100; frame < samples.length; frame++) {
            screen.setOffset(5, 7);
            long start = System.nanoTime();
            screen.clear();
            for (int y = 0; y <= screen.height / 16 + 1; y++) {
                for (int x = 0; x <= screen.width / 16 + 1; x++) {
                    var tile = tiles[(x + y) % 17 == 0 ? 1 : 0];
                    if (cached) screen.drawTileWithOffset(x * 16, y * 16, tile);
                    else screen.drawSpriteWithOffset(x * 16, y * 16, tile);
                }
            }
            if (frame >= 0) samples[frame] = System.nanoTime() - start;
        }
        Arrays.sort(samples);
        System.out.printf(Locale.ROOT, "%s median=%.3f ms p95=%.3f ms max=%.3f ms%n",
                label, samples[75] / 1e6, samples[142] / 1e6, samples[149] / 1e6);
    }
}

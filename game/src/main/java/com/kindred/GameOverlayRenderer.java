package com.kindred;

import com.kindred.ui.Bounds;
import com.kindred.ui.UiRenderer;
import com.kindred.ui.UiStage;
import com.kindred.ui.java2d.Java2dRenderer;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.SinglePixelPackedSampleModel;

final class GameOverlayRenderer {
    private final BufferedImage image;
    private final Bounds area;
    private final int[] pixels;
    private final int[] red = new int[256];
    private final int[] green = new int[256];
    private final int[] blue = new int[256];
    private int cachedColor;
    private boolean cached;

    GameOverlayRenderer(BufferedImage image) {
        this.image = image;
        area = new Bounds(0, 0, image.getWidth(), image.getHeight());
        pixels = image.getType() == BufferedImage.TYPE_INT_RGB
                && image.getRaster().getParent() == null
                && image.getRaster().getDataBuffer() instanceof DataBufferInt data
                && data.getOffset() == 0
                && data.getSize() == image.getWidth() * image.getHeight()
                && image.getRaster().getSampleModel() instanceof SinglePixelPackedSampleModel model
                && model.getScanlineStride() == image.getWidth()
                ? data.getData() : null;
    }

    void paint(UiStage stage) {
        var graphics = image.createGraphics();
        try {
            var renderer = new Java2dRenderer(graphics);
            stage.paint(new UiRenderer() {
                public void fill(Bounds bounds, int argb) { renderer.fill(bounds, argb); }
                public void centeredText(Bounds bounds, String text, int argb) {
                    renderer.centeredText(bounds, text, argb);
                }
                public void ellipsizedText(Bounds bounds, String text, int argb) {
                    renderer.ellipsizedText(bounds, text, argb);
                }
                public void clipped(Bounds clip, Runnable paint) { renderer.clipped(clip, paint); }

                public void modalBackdrop(Bounds bounds, int argb) {
                    if (pixels != null && area.equals(bounds) && graphics.getClip() == null) {
                        shade(argb);
                    } else {
                        renderer.fill(bounds, argb);
                    }
                }
            });
        } finally {
            graphics.dispose();
        }
    }

    private void shade(int color) {
        if (!cached || cachedColor != color) {
            int alpha = color >>> 24;
            table(red, color >>> 16 & 255, alpha, 16);
            table(green, color >>> 8 & 255, alpha, 8);
            table(blue, color & 255, alpha, 0);
            cachedColor = color;
            cached = true;
        }
        // TYPE_INT_RGB ignores the high byte. Match Java2D's rounded SrcOver channels.
        for (int i = 0; i < area.width() * area.height(); i++) {
            int rgb = pixels[i];
            pixels[i] = red[rgb >>> 16 & 255] | green[rgb >>> 8 & 255] | blue[rgb & 255];
        }
    }

    private static void table(int[] table, int source, int alpha, int shift) {
        int base = (source * alpha + 127) / 255;
        for (int i = 0; i < table.length; i++) {
            table[i] = (base + (i * (255 - alpha) + 127) / 255) << shift;
        }
    }
}

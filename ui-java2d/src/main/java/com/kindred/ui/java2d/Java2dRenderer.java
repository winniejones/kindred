package com.kindred.ui.java2d;

import com.kindred.ui.Bounds;
import com.kindred.ui.UiRenderer;
import java.awt.Color;
import java.awt.Graphics2D;

public record Java2dRenderer(Graphics2D graphics) implements UiRenderer {
    @Override
    public void fill(Bounds b, int argb) {
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(b.x(), b.y(), b.width(), b.height());
    }

    @Override
    public void centeredText(Bounds b, String text, int argb) {
        var metrics = graphics.getFontMetrics();
        var previousClip = graphics.getClip();
        graphics.clipRect(b.x(), b.y(), b.width(), b.height());
        int x = b.x() + (b.width() - metrics.stringWidth(text)) / 2;
        int y = b.y() + (b.height() - metrics.getHeight()) / 2 + metrics.getAscent();
        graphics.setColor(new Color(argb, true));
        graphics.drawString(text, x, y);
        graphics.setClip(previousClip);
    }

    @Override public void ellipsizedText(Bounds bounds, String text, int argb) {
        var metrics = graphics.getFontMetrics();
        if (metrics.stringWidth(text) <= bounds.width()) {
            centeredText(bounds, text, argb);
            return;
        }
        String suffix = metrics.getFont().canDisplay('…') ? "…" : "...";
        if (metrics.stringWidth(suffix) > bounds.width()) return;
        int low = 0;
        int high = text.codePointCount(0, text.length());
        while (low + 1 < high) {
            int mid = low + (high - low) / 2;
            String candidate = text.substring(0, text.offsetByCodePoints(0, mid)) + suffix;
            if (metrics.stringWidth(candidate) <= bounds.width()) low = mid;
            else high = mid;
        }
        centeredText(bounds, text.substring(0, text.offsetByCodePoints(0, low)) + suffix, argb);
    }

    @Override public void clipped(Bounds clip, Runnable paint) {
        var previous = graphics.getClip();
        try {
            graphics.clipRect(clip.x(), clip.y(), clip.width(), clip.height());
            paint.run();
        } finally {
            graphics.setClip(previous);
        }
    }
}

package com.kindred.ui;

import java.util.List;
import java.util.Objects;

/** Main-axis sizing applied by the immediate row or column. */
public record UiSize(Mode mode, int pixels) {
    public enum Mode { FIXED, WRAP, FILL }

    public UiSize {
        Objects.requireNonNull(mode);
        if (pixels < 0 || (mode != Mode.FIXED && pixels != 0)) {
            throw new IllegalArgumentException("Invalid size");
        }
    }

    public static UiSize fixed(int pixels) { return new UiSize(Mode.FIXED, pixels); }
    public static UiSize wrap() { return new UiSize(Mode.WRAP, 0); }
    public static UiSize fill() { return new UiSize(Mode.FILL, 0); }

    static int gap(int requested, int available, int count) {
        return count < 2 ? 0 : Math.min(requested, available / (count - 1));
    }

    static int[] allocate(List<UiNode> children, int available, boolean row, UiLayout layout) {
        int[] sizes = new int[children.size()];
        int fills = 0;
        long reserved = 0;
        for (int i = 0; i < sizes.length; i++) {
            var child = children.get(i);
            var size = child.size(row);
            sizes[i] = switch (size.mode) {
                case FIXED -> size.pixels;
                case WRAP -> row ? child.preferredWidth(layout) : child.height();
                case FILL -> -1;
            };
            if (sizes[i] < 0) fills++;
            else reserved += sizes[i];
        }
        // Shrink reservations proportionally when over-constrained. Carry rounding
        // into the next slot so the last child receives any leftover pixels.
        int free = (int) Math.max(0, available - reserved);
        int budget = available - free;
        for (int i = 0; i < sizes.length; i++) {
            if (sizes[i] < 0) {
                sizes[i] = free / fills--;
                free -= sizes[i];
            } else if (reserved > 0) {
                int wanted = sizes[i];
                sizes[i] = (int) ((long) budget * wanted / reserved);
                budget -= sizes[i];
                reserved -= wanted;
            }
        }
        return sizes;
    }
}

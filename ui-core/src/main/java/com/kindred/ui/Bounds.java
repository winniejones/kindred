package com.kindred.ui;

public record Bounds(int x, int y, int width, int height) {
    public boolean contains(int px, int py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    public Bounds intersect(Bounds other) {
        int left = Math.max(x, other.x);
        int top = Math.max(y, other.y);
        return new Bounds(left, top,
                Math.max(0, Math.min(x + width, other.x + other.width) - left),
                Math.max(0, Math.min(y + height, other.y + other.height) - top));
    }
}

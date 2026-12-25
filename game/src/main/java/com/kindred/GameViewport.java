package com.kindred;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

record GameViewport(int width, int height, int screenWidth, int screenHeight) {
    GameViewport {
        if (width <= 0 || height <= 0 || screenWidth < 0 || screenHeight < 0)
            throw new IllegalArgumentException("Invalid viewport");
    }

    int logicalX(int x) { return logical(x, width, screenWidth); }
    int logicalY(int y) { return logical(y, height, screenHeight); }

    private static int logical(int pixel, int extent, int screen) {
        if (pixel < 0 || pixel >= screen) return -1;
        return (int) ((long) pixel * extent / screen);
    }

    void draw(Graphics graphics, BufferedImage image) {
        graphics.drawImage(image, 0, 0, screenWidth, screenHeight, null);
    }
}

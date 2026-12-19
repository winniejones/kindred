package com.kindred.ui.playground;

record Viewport(int x, int y, int width, int height, double scale) {
    enum Preset {
        AUTO(0, 0), COMPACT(480, 400), TABLET(800, 600), HD(1280, 720);

        private final int width;
        private final int height;

        Preset(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override public String toString() {
            return this == AUTO ? "Auto" : width + " × " + height;
        }

        Viewport fit(int availableWidth, int availableHeight) {
            int w = Math.max(0, availableWidth);
            int h = Math.max(0, availableHeight);
            if (this == AUTO) return new Viewport(0, 0, w, h, 1);
            double scale = Math.min(1, Math.min((double) w / width, (double) h / height));
            return new Viewport((int) ((w - width * scale) / 2), (int) ((h - height * scale) / 2),
                    width, height, scale);
        }
    }

    int logicalX(int px) { return scale == 0 ? -1 : (int) Math.floor((px - x) / scale); }
    int logicalY(int py) { return scale == 0 ? -1 : (int) Math.floor((py - y) / scale); }
}

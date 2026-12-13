package com.kindred.ui.design;

import com.kindred.ui.*;

public final class KindredProgressBar implements UiNode {
    private final String label;
    private final int maximum;
    private int value;
    private boolean percentage;

    private final KindredTheme theme;

    public KindredProgressBar(String label, int maximum) {
        this(KindredTheme.FOREST, label, maximum);
    }

    public KindredProgressBar(KindredTheme theme, String label, int maximum) {
        this.theme = theme;
        if (maximum <= 0) throw new IllegalArgumentException("Maximum must be positive");
        this.label = label;
        this.maximum = maximum;
    }

    public void setValue(int value) { this.value = Math.clamp(value, 0, maximum); }
    public void setPercentage(boolean enabled) { percentage = enabled; }
    @Override public int height() { return 36; }

    @Override public void paint(UiRenderer r, Bounds b) {
        double ratio = (double) value / maximum;
        r.fill(b, theme.pressed());
        r.fill(new Bounds(b.x(), b.y(), (int) Math.round(ratio * b.width()), b.height()), theme.surface());
        String amount = percentage ? Math.round(100 * ratio) + "%" : value + " / " + maximum;
        r.centeredText(b, label + "     " + amount, theme.text());
    }
    @Override public int preferredWidth(UiLayout layout) { return layout.textWidth(label + "     " + maximum + " / " + maximum) + 16; }
}

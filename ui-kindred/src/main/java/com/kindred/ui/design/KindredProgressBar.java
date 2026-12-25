package com.kindred.ui.design;

import com.kindred.ui.*;

public final class KindredProgressBar implements UiNode {
    private String label;
    public String label() { return label; }
    public void setLabel(String label) { this.label = java.util.Objects.requireNonNull(label); }
    private long maximum;
    private long value;
    private boolean percentage;

    private final ThemeSource theme;

    public KindredProgressBar(String label, int maximum) {
        this(KindredTheme.FOREST, label, maximum);
    }

    public KindredProgressBar(ThemeSource theme, String label, int maximum) {
        this.theme = theme;
        if (maximum <= 0) throw new IllegalArgumentException("Maximum must be positive");
        this.label = label;
        this.maximum = maximum;
    }

    public long value() { return value; }
    public long maximum() { return maximum; }
    public void setValue(long value) { this.value = Math.clamp(value, 0L, maximum); }

    public void setRange(long value, long maximum) {
        if (maximum <= 0) throw new IllegalArgumentException("Maximum must be positive");
        this.maximum = maximum;
        setValue(value);
    }
    public void setPercentage(boolean enabled) { percentage = enabled; }
    @Override public int height() { return 36; }

    @Override public UiSemantics semantics() {
        return new UiSemantics(UiSemantics.Role.PROGRESS, label, value + " / " + maximum);
    }

    @Override public void paint(UiRenderer r, Bounds b) {
        double ratio = (double) value / maximum;
        r.fill(b, theme.pressed());
        r.fill(new Bounds(b.x(), b.y(), (int) Math.round(ratio * b.width()), b.height()), theme.surface());
        String amount = percentage ? Math.round(100 * ratio) + "%" : value + " / " + maximum;
        r.centeredText(b, label + "     " + amount, theme.text());
    }
    @Override public int preferredWidth(UiLayout layout) { return layout.textWidth(label + "     " + maximum + " / " + maximum) + 16; }
}

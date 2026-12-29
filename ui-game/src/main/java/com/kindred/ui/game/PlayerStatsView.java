package com.kindred.ui.game;

import com.kindred.ui.*;
import com.kindred.ui.design.ThemeSource;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.ToIntFunction;

public final class PlayerStatsView implements UiNode {
    public record Labels(String hp, String xp, String level, String unavailable) {}

    private final ThemeSource theme;
    private final Labels labels;
    private final ToIntFunction<String> metrics;
    private final Meter health;
    private final Meter experience;
    private final UiNode layout;
    private String levelText;
    private int level;
    private long xp;
    private long maximum;
    private float currentHealth;
    private float maxHealth;
    private boolean percentage;

    public PlayerStatsView(ThemeSource theme, Labels labels, ToIntFunction<String> metrics) {
        this.theme = theme;
        this.labels = labels;
        this.metrics = metrics;
        health = new Meter(labels.hp(), () -> 0xffff8880);
        experience = new Meter(labels.xp(), theme::accent);
        levelText = labels.level() + " " + labels.unavailable();
        var rank = new UiNode() {
            public int height() { return 50; }
            public UiSemantics semantics() { return new UiSemantics(UiSemantics.Role.TEXT, levelText); }
            public void paint(UiRenderer r, Bounds b) { r.ellipsizedText(b, levelText, theme.accent()); }
        };
        layout = new UiBox(2, theme::panel, new UiRow(4, List.of(
                new UiColumn(2, List.of(health, experience)), rank.sized(UiSize.fixed(54)))));
    }

    public int height() { return 50; }
    public void arrange(Bounds bounds, UiLayout place) { layout.arrange(bounds, place); }

    public void setHealth(float current, float max) {
        if (currentHealth == current && maxHealth == max) return;
        currentHealth = current;
        maxHealth = max;
        if (max > 0 && Float.isFinite(current) && Float.isFinite(max)) {
            health.update((int) current + " / " + (int) max, current / max, false);
        } else health.clear();
    }

    public void setExperience(int nextLevel, long current, long max) {
        if (level == nextLevel && xp == current && maximum == max) return;
        level = nextLevel;
        xp = current;
        maximum = max;
        levelText = labels.level() + " " + (level > 0 ? Integer.toString(level) : labels.unavailable());
        refreshExperience();
    }

    public void setPercentage(boolean enabled) {
        if (percentage == enabled) return;
        percentage = enabled;
        refreshExperience();
    }

    private void refreshExperience() {
        if (maximum > 0) experience.update(xp + " / " + maximum, (double) xp / maximum, percentage);
        else experience.clear();
    }

    private final class Meter implements UiNode {
        private final String label;
        private final IntSupplier color;
        private String value, full, compact;
        private int fullWidth;
        private double fraction;
        private boolean percent;

        Meter(String label, IntSupplier color) {
            this.label = label;
            this.color = color;
            clear();
        }

        void clear() { update(labels.unavailable(), 0, false); }

        void update(String amount, double ratio, boolean percent) {
            fraction = Math.clamp(ratio, 0, 1);
            value = amount;
            full = label + " " + amount;
            fullWidth = metrics.applyAsInt(full);
            compact = amount.equals(labels.unavailable()) ? full : label + " " + Math.round(fraction * 100) + "%";
            this.percent = percent;
        }

        public int height() { return 22; }
        public UiSemantics semantics() { return new UiSemantics(UiSemantics.Role.PROGRESS, label, value); }

        public void paint(UiRenderer r, Bounds b) {
            int bar = Math.min(3, b.height());
            int y = b.y() + b.height() - bar;
            r.fill(new Bounds(b.x(), y, b.width(), bar), theme.hover());
            r.fill(new Bounds(b.x(), y, (int) Math.round(b.width() * fraction), bar), color.getAsInt());
            r.ellipsizedText(new Bounds(b.x(), b.y(), b.width(), b.height() - bar),
                    percent || fullWidth > b.width() ? compact : full, theme.text());
        }
    }
}

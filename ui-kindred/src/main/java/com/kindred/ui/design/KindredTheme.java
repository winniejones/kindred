package com.kindred.ui.design;

/** Shared ARGB colors and logical pixel spacing. */
public record KindredTheme(int panel, int border, int accent, int text, int muted,
                           int surface, int hover, int pressed, int disabled, int gap, int padding) implements ThemeSource {
    @Override public KindredTheme current() { return this; }

    public static final KindredTheme FOREST = new KindredTheme(
            0xff1a302b, 0xff74978a, 0xffffd78d, 0xfffff6e3, 0xffbacdc5,
            0xff345a50, 0xff456e61, 0xff152823, 0xff333c39, 12, 22);
    public static final KindredTheme DUSK = new KindredTheme(
            0xff24253b, 0xff8e90b3, 0xffffcf98, 0xfffaf5ff, 0xffc7c9df,
            0xff45466c, 0xff595880, 0xff151629, 0xff353542, 12, 22);
}

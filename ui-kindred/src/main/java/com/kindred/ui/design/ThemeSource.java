package com.kindred.ui.design;

@FunctionalInterface
public interface ThemeSource {
    KindredTheme current();

    default int panel() { return current().panel(); }
    default int border() { return current().border(); }
    default int accent() { return current().accent(); }
    default int text() { return current().text(); }
    default int muted() { return current().muted(); }
    default int surface() { return current().surface(); }
    default int hover() { return current().hover(); }
    default int pressed() { return current().pressed(); }
    default int disabled() { return current().disabled(); }
    default int gap() { return current().gap(); }
    default int padding() { return current().padding(); }
}

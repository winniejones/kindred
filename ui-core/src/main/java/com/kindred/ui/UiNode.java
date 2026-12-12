package com.kindred.ui;

import java.util.Optional;

/** A row in a vertical layout. Each interactive node owns one stable control. */
public interface UiNode {
    int height();
    void paint(UiRenderer renderer, Bounds bounds);
    default Optional<ButtonBase> activation() { return Optional.empty(); }
}

package com.kindred.ui;

public record UiSpacer(int height) implements UiNode {
    public UiSpacer {
        if (height < 0) throw new IllegalArgumentException("Negative spacer");
    }
}

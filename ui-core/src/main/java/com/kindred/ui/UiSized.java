package com.kindred.ui;

record UiSized(UiSize policy, UiNode child) implements UiNode {
    @Override public UiSize size(boolean row) { return policy; }
    @Override public int height() { return child.height(); }
    @Override public int preferredWidth(UiLayout layout) { return child.preferredWidth(layout); }
    @Override public void arrange(Bounds bounds, UiLayout place) { child.arrange(bounds, place); }
}

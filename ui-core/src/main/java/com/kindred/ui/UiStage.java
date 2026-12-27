package com.kindred.ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.HashSet;
import java.util.function.ToIntFunction;

/** Only the top layer participates in pointer and keyboard routing. */
public final class UiStage {
    private record Viewport(UiScrollArea scroll, Bounds bounds, Bounds clip, Viewport parent) {}

    private record Target(UiNode node, Bounds bounds, Viewport viewport) {
        boolean contains(int x, int y) {
            return bounds.contains(x, y) && (viewport == null || viewport.clip.contains(x, y));
        }

        void paint(UiRenderer renderer) {
            if (viewport == null) {
                node.paint(renderer, bounds);
                return;
            }
            var visible = viewport.clip.intersect(bounds);
            if (visible.width() > 0 && visible.height() > 0) {
                renderer.clipped(viewport.clip, () -> node.paint(renderer, bounds));
            }
        }
    }

    private final class Layer implements UiLayout {
        final UiNode root;
        final FocusManager focus = new FocusManager();
        final List<Target> targets = new ArrayList<>();
        final List<Viewport> viewports = new ArrayList<>();
        Viewport current;
        FocusScope scope = new FocusScope(List.of());

        Layer(UiNode root) { this.root = root; }

        @Override public int textWidth(String text) {
            return metrics == null ? UiLayout.super.textWidth(text) : metrics.applyAsInt(text);
        }

        @Override public void accept(UiNode node, Bounds bounds) {
            if (bounds.width() > 0 && bounds.height() > 0) targets.add(new Target(node, bounds, current));
        }

        @Override public void viewport(UiScrollArea scroll, Bounds bounds, Runnable children) {
            var parent = current;
            var clip = parent == null ? bounds : bounds.intersect(parent.clip);
            current = new Viewport(scroll, bounds, clip, parent);
            viewports.add(current);
            try {
                children.run();
            } finally {
                current = parent;
            }
        }

        void arrange(Bounds bounds) {
            viewports.clear();
            targets.clear();
            root.arrange(bounds, this);
            var previous = scope;
            scope = new FocusScope(targets.stream().flatMap(t -> t.node.activation().stream()).toList());
            if (previous.equals(scope)) return;
            var retained = new HashSet<>(scope.controls());
            for (var control : previous.controls()) {
                if (!retained.contains(control)) {
                    control.pointerMove(false);
                    if (control.focused()) focus.focus(null);
                }
            }
        }
    }

    private final Deque<Layer> layers = new ArrayDeque<>();
    private boolean hasFocus;
    private ButtonBase captured;
    private Bounds area = new Bounds(0, 0, 0, 0);
    private Bounds modalArea = area;

    private final ToIntFunction<String> metrics;

    public UiStage(UiNode root) { this(root, null); }

    public UiStage(UiNode root, ToIntFunction<String> metrics) {
        this.metrics = metrics;
        layers.add(new Layer(root));
    }

    private Layer active() { return layers.getLast(); }

    public int preferredWidth() {
        var base = layers.getFirst();
        return base.root.preferredWidth(base);
    }

    public void arrange(int x, int y, int width) {
        arrange(new Bounds(x, y, Math.max(0, width), layers.getFirst().root.measure(width).height()));
    }

    public void relayout() { arrange(area, modalArea); }

    public void arrange(Bounds bounds) {
        arrange(bounds, bounds);
    }

    public void arrange(Bounds bounds, Bounds canvas) {
        if (bounds.width() < 0 || bounds.height() < 0 || canvas.width() < 0 || canvas.height() < 0)
            throw new IllegalArgumentException("Negative area");
        area = bounds;
        modalArea = bounds.intersect(canvas);
        for (Layer layer : layers) layout(layer);
        reconcileFocus();
        if (captured != null && !active().scope.controls().contains(captured)) captured = null;
    }

    private void layout(Layer layer) {
        if (layer == layers.getFirst()) {
            layer.arrange(area);
            return;
        }
        int inset = Math.clamp((modalArea.width() - 180) / 2, 0, 20);
        int height = Math.min(modalArea.height(), layer.root.height());
        layer.arrange(new Bounds(modalArea.x() + inset, modalArea.y() + (modalArea.height() - height) / 2,
                modalArea.width() - 2 * inset, height));
    }

    public void openModal(UiNode dialog) {
        deactivateLayer();
        layers.addLast(new Layer(dialog));
        layout(active());
        reconcileFocus();
    }

    public boolean hasModal() { return layers.size() > 1; }

    public boolean closeModal() {
        if (layers.size() == 1) return false;
        deactivateLayer();
        layers.removeLast();
        reconcileFocus();
        return true;
    }

    public UiInspection inspect(Bounds canvas) {
        var items = new ArrayList<UiInspection.Item>();
        int order = 0;
        var layer = active();
        for (var target : layer.targets) {
            var control = target.node.activation().orElse(null);
            var semantics = target.node.semantics();
            if (semantics.role() == UiSemantics.Role.DECORATIVE) {
                if (control == null) continue;
                semantics = new UiSemantics(UiSemantics.Role.UNKNOWN, "");
            }
            if (layers.size() > 1 && target.node == layer.root
                    && semantics.role() == UiSemantics.Role.WINDOW) {
                semantics = new UiSemantics(UiSemantics.Role.DIALOG, semantics.name());
            }
            var visible = target.bounds.intersect(canvas);
            if (target.viewport != null) visible = visible.intersect(target.viewport.clip);
            items.add(new UiInspection.Item(semantics, target.bounds, visible,
                    control != null && control.enabled() ? ++order : 0,
                    control != null && control.focused(), control != null && !control.enabled()));
        }
        return new UiInspection(layers.size() - 1, items);
    }

    public void paint(UiRenderer renderer) {
        for (Layer layer : layers) {
            if (layer != layers.getFirst()) renderer.modalBackdrop(modalArea, 0xbb081210);
            for (var t : layer.targets) t.paint(renderer);
        }
    }

    private ButtonBase hit(int x, int y) {
        for (var t : active().targets.reversed()) {
            if (t.contains(x, y) && t.node.activation().isPresent()) {
                return t.node.activation().filter(ButtonBase::enabled).orElse(null);
            }
        }
        return null;
    }

    public boolean wheel(int x, int y, int pixels) {
        for (var viewport : active().viewports.reversed()) {
            if (viewport.clip.contains(x, y) && viewport.scroll.scroll(pixels)) {
                layout(active());
                pointerMove(x, y);
                return true;
            }
        }
        return false;
    }

    private void revealFocus() {
        for (var target : active().targets) {
            if (target.viewport == null || !target.node.activation().map(ButtonBase::focused).orElse(false)) continue;
            int y = target.bounds.y();
            boolean changed = false;
            for (var v = target.viewport; v != null; v = v.parent) {
                int top = v.bounds.y();
                int bottom = top + v.bounds.height();
                int delta = y < top || target.bounds.height() > v.bounds.height()
                        ? y - top : Math.max(0, y + target.bounds.height() - bottom);
                int before = v.scroll.offset();
                changed |= v.scroll.scroll(delta);
                y -= v.scroll.offset() - before;
            }
            if (changed) {
                active().scope.controls().forEach(c -> c.pointerMove(false));
                layout(active());
            }
            return;
        }
    }

    public boolean requestFocus(ButtonBase control) {
        if (!hasFocus || !control.enabled() || !active().scope.controls().contains(control)) return false;
        active().focus.focus(control);
        revealFocus();
        return true;
    }

    public void traverse(boolean backwards) {
        hasFocus = true;
        active().focus.traverse(active().scope, backwards);
        revealFocus();
    }

    public void resume() {
        hasFocus = true;
        reconcileFocus();
    }

    /** Apply a batch of enabled-state changes without taking focus from the host. */
    public void reconcileFocus() {
        if (!hasFocus) return;
        active().focus.resume(active().scope);
        revealFocus();
    }

    public void suspend() {
        hasFocus = false;
        deactivateLayer();
    }

    private void deactivateLayer() {
        active().focus.suspend();
        captured = null;
        active().scope.controls().forEach(c -> c.pointerMove(false));
    }

    public void pointerMove(int x, int y) {
        var target = hit(x, y);
        active().scope.controls().forEach(c -> c.pointerMove(c == target));
    }

    public void pointerDown(int x, int y) {
        pointerMove(x, y);
        var target = hit(x, y);
        if (target == null) return;
        hasFocus = true;
        active().focus.focus(target);
        captured = target;
        captured.pointerDown(true);
    }

    public void pointerUp(int x, int y) {
        var source = captured;
        captured = null;
        if (source != null) {
            source.pointerUp(source == hit(x, y));
            if (!active().focus.hasFocusedControl()) reconcileFocus();
        }
        pointerMove(x, y);
    }

    public void key(ButtonBase.Key key, boolean down) {
        revealFocus();
        active().focus.key(key, down);
        if (!down && !active().focus.hasFocusedControl()) reconcileFocus();
    }
}

package com.kindred.ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.ToIntFunction;

/** Only the top layer participates in pointer and keyboard routing. */
public final class UiStage {
    private record Target(UiNode node, Bounds bounds) {}

    private final class Layer implements UiLayout {
        final UiNode root;
        final FocusManager focus = new FocusManager();
        final List<Target> targets = new ArrayList<>();
        FocusScope scope = new FocusScope(List.of());

        Layer(UiNode root) { this.root = root; }

        @Override public int textWidth(String text) {
            return metrics == null ? UiLayout.super.textWidth(text) : metrics.applyAsInt(text);
        }

        @Override public void accept(UiNode node, Bounds bounds) {
            if (bounds.width() > 0 && bounds.height() > 0) targets.add(new Target(node, bounds));
        }

        void arrange(Bounds bounds) {
            targets.clear();
            root.arrange(bounds, this);
            var previous = scope;
            scope = new FocusScope(targets.stream().flatMap(t -> t.node.activation().stream()).toList());
            for (var control : previous.controls()) {
                if (!scope.controls().contains(control)) {
                    control.pointerMove(false);
                    if (control.focused()) {
                        focus.focus(null);
                        focus.resume(scope);
                    }
                }
            }
        }
    }

    private final Deque<Layer> layers = new ArrayDeque<>();
    private ButtonBase captured;
    private Bounds area = new Bounds(0, 0, 0, 0);

    private final ToIntFunction<String> metrics;

    public UiStage(UiNode root) { this(root, null); }

    public UiStage(UiNode root, ToIntFunction<String> metrics) {
        this.metrics = metrics;
        layers.add(new Layer(root));
    }

    private Layer active() { return layers.getLast(); }

    public void arrange(int x, int y, int width) {
        arrange(new Bounds(x, y, Math.max(0, width), layers.getFirst().root.measure(width).height()));
    }

    public void arrange(Bounds bounds) {
        if (bounds.width() < 0 || bounds.height() < 0) throw new IllegalArgumentException("Negative area");
        area = bounds;
        for (Layer layer : layers) layout(layer);
        if (captured != null && !active().scope.controls().contains(captured)) captured = null;
    }

    private void layout(Layer layer) {
        if (layer == layers.getFirst()) {
            layer.arrange(area);
            return;
        }
        int inset = Math.min(20, area.width() / 8);
        layer.arrange(new Bounds(area.x() + inset, area.y() + (area.height() - layer.root.height()) / 2,
                area.width() - 2 * inset, layer.root.height()));
    }

    public void openModal(UiNode dialog) {
        suspend();
        layers.addLast(new Layer(dialog));
        layout(active());
        resume();
    }

    public boolean closeModal() {
        if (layers.size() == 1) return false;
        suspend();
        layers.removeLast();
        resume();
        return true;
    }

    public void paint(UiRenderer renderer) {
        for (Layer layer : layers) {
            if (layer != layers.getFirst()) renderer.fill(area, 0xbb081210);
            for (var t : layer.targets) t.node.paint(renderer, t.bounds);
        }
    }

    private ButtonBase hit(int x, int y) {
        for (var t : active().targets.reversed()) {
            if (t.bounds.contains(x, y) && t.node.activation().isPresent()) {
                return t.node.activation().filter(ButtonBase::enabled).orElse(null);
            }
        }
        return null;
    }

    public void traverse(boolean backwards) {
        active().focus.traverse(active().scope, backwards);
    }

    public void resume() { active().focus.resume(active().scope); }

    public void suspend() {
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
        active().focus.focus(target);
        captured = target;
        captured.pointerDown(true);
    }

    public void pointerUp(int x, int y) {
        var source = captured;
        captured = null;
        if (source != null) source.pointerUp(source == hit(x, y));
        pointerMove(x, y);
    }

    public void key(ButtonBase.Key key, boolean down) { active().focus.key(key, down); }
}

package com.kindred.ui.game;

import com.kindred.ui.*;
import com.kindred.ui.design.KindredButton;
import com.kindred.ui.design.ThemeSource;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class PanelStack implements UiNode {
    private final ThemeSource theme;
    private final Supplier<UiStage> host;
    private final BiConsumer<String, Boolean> changed;
    private final List<UiNode> launchers = new ArrayList<>();
    private final List<Panel> open = new ArrayList<>();

    public PanelStack(ThemeSource theme, Supplier<UiStage> host, BiConsumer<String, Boolean> changed) {
        this.theme = theme;
        this.host = host;
        this.changed = changed;
    }

    public final class Panel {
        private final KindredButton launcher;
        private final ButtonBase first;
        private final UiNode body;

        private Panel(String label, UiNode initial, Function<Runnable, UiNode> content) {
            first = initial.activation().orElseThrow();
            launcher = new KindredButton(theme, label, () -> setOpen(!isOpen()));
            body = content.apply(() -> setOpen(false));
        }

        public boolean isOpen() { return open.contains(this); }

        public void setOpen(boolean value) {
            var stage = host.get();
            if (stage.hasModal() || value == isOpen()) return;
            if (value) open.add(this);
            else open.remove(this);
            stage.relayout();
            stage.requestFocus(value ? first : launcher.control());
            changed.accept(launcher.label(), value);
        }
    }

    public Panel add(String label, UiNode first, Function<Runnable, UiNode> content, boolean expanded) {
        var panel = new Panel(label, first, content);
        launchers.add(panel.launcher);
        if (expanded) open.add(panel);
        return panel;
    }

    public UiNode slot(UiNode top, UiNode bottom) {
        return new UiBox(1, theme::border, new UiBox(6, theme::panel,
                new UiColumn(6, List.of(top.sized(UiSize.fixed(38)), bottom.sized(UiSize.fixed(42))))));
    }

    private UiNode layout() {
        var bar = new UiRow(4, launchers);
        return open.isEmpty() ? bar : new UiColumn(8, List.of(bar, new UiColumn(2, open.stream().map(panel -> panel.body).toList())));
    }

    @Override public int height() { return layout().height(); }
    @Override public void arrange(Bounds bounds, UiLayout layout) {
        layout().arrange(bounds, layout);
    }
}

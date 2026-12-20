package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.List;

public final class KindredDialog {
    private KindredDialog() {}

    /** Cancel receives initial focus. Actions run after restoring the parent scope. */
    public static void confirm(UiStage stage, ThemeSource theme, String title,
                               String message, String action, Runnable confirm) {
        confirm(stage, theme, title, message, action, confirm, () -> {});
    }

    public static void confirm(UiStage stage, ThemeSource theme, String title,
                               String message, String action, Runnable confirm, Runnable cancelled) {
        var cancel = new KindredButton(theme, "Cancel", () -> {
            stage.closeModal();
            cancelled.run();
        });
        var accept = new KindredButton(theme, action, () -> {
            stage.closeModal();
            confirm.run();
        });
        var actions = new UiRow(theme.gap(), List.of(cancel, accept));
        var details = new UiColumn(0, List.of(new UiText(title, theme::accent, 18),
                new UiText(message, theme::text, 18)));
        var compact = new CompactDialog(theme, new UiScrollArea(details.height(), details), actions);
        stage.openModal(new KindredWindow(theme, title, new UiText(message, theme::text, 40), actions, compact));
    }

    private record CompactDialog(ThemeSource theme, UiScrollArea details, UiRow actions) implements UiNode {
        @Override public int height() { return details.height() + actions.height(); }

        @Override public void paint(UiRenderer renderer, Bounds bounds) {
            renderer.fill(bounds, theme.panel());
        }

        @Override public void arrange(Bounds b, UiLayout layout) {
            layout.accept(this, b);
            if (b.width() < 140 || b.height() < 48) {
                details.arrange(b, layout);
                return;
            }
            int footer = Math.min(actions.height(), Math.max(24, b.height() - details.height()));
            int body = b.height() - footer;
            int top = Math.max(0, (body - details.height()) / 2);
            details.arrange(new Bounds(b.x(), b.y()+top, b.width(), body-top), layout);
            actions.arrange(new Bounds(b.x(), b.y()+body, b.width(), footer), layout);
        }
    }
}

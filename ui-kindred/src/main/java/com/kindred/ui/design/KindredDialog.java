package com.kindred.ui.design;

import com.kindred.ui.*;
import java.util.List;

public final class KindredDialog {
    private KindredDialog() {}

    /** Cancel receives initial focus. Actions run after restoring the parent scope. */
    public static void confirm(UiStage stage, KindredTheme theme, String title,
                               String message, String action, Runnable confirm) {
        confirm(stage, theme, title, message, action, confirm, () -> {});
    }

    public static void confirm(UiStage stage, KindredTheme theme, String title,
                               String message, String action, Runnable confirm, Runnable cancelled) {
        var cancel = new KindredButton(theme, "Cancel", () -> {
            stage.closeModal();
            cancelled.run();
        });
        var accept = new KindredButton(theme, action, () -> {
            stage.closeModal();
            confirm.run();
        });
        stage.openModal(new KindredWindow(theme, title,
                new UiText(message, theme.text(), 40),
                new UiRow(theme.gap(), List.of(cancel, accept))));
    }
}

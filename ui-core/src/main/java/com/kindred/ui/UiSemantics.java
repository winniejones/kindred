package com.kindred.ui;

import java.util.Objects;

public record UiSemantics(Role role, String name, String value) {
    public enum Role { BUTTON, CHECKBOX, PROGRESS, TEXT, WINDOW, DIALOG, UNKNOWN, DECORATIVE }

    public static final UiSemantics DECORATIVE = new UiSemantics(Role.DECORATIVE, "", "");

    public UiSemantics {
        Objects.requireNonNull(role);
        name = Objects.requireNonNullElse(name, "");
        value = Objects.requireNonNullElse(value, "");
    }

    public UiSemantics(Role role, String name) { this(role, name, ""); }
}

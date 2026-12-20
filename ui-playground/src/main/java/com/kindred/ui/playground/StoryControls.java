package com.kindred.ui.playground;

import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

final class StoryControls {
    sealed interface Field permits Text, Flag, Number {}
    record Text(String name, Supplier<String> read, Consumer<String> write) implements Field {}
    record Flag(String name, BooleanSupplier read, Consumer<Boolean> write) implements Field {}
    record Number(String name, int maximum, IntSupplier read, IntConsumer write) implements Field {}

    private final List<Field> fields = new ArrayList<>();
    private Consumer<String> listener = ignored -> {};

    List<Field> fields() { return List.copyOf(fields); }
    void add(Field field) { fields.add(field); }
    void listen(Consumer<String> listener) { this.listener = listener; }
    void emit(String action) { listener.accept(action); }
}

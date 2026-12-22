package dev.imbrace.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Base type for every configurable value a module exposes. The ClickGUI renders one control per Setting. */
public abstract class Setting<T> {
    public final String name;
    public final String description;
    protected T value;
    public final T defaultValue;
    private BooleanSupplier visible = () -> true;
    private Consumer<T> listener;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
    }

    public T get() { return value; }

    public void set(T v) {
        this.value = v;
        if (listener != null) listener.accept(v);
    }

    public void reset() { set(defaultValue); }

    public Setting<T> visibleWhen(BooleanSupplier supplier) { this.visible = supplier; return this; }
    public boolean isVisible() { return visible.getAsBoolean(); }
    public Setting<T> onChange(Consumer<T> l) { this.listener = l; return this; }

    public abstract JsonElement toJson();
    public abstract void fromJson(JsonElement e);
}

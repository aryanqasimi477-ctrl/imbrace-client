package dev.imbrace.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    public final List<String> modes;

    public ModeSetting(String name, String description, String def, String... modes) {
        super(name, description, def);
        this.modes = List.of(modes);
    }

    public boolean is(String mode) { return value.equalsIgnoreCase(mode); }
    public int index() { return Math.max(0, modes.indexOf(value)); }

    public void cycle(int dir) {
        int n = modes.size();
        set(modes.get(((index() + dir) % n + n) % n));
    }

    @Override public void set(String v) { if (modes.contains(v)) super.set(v); }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsString()); }
}

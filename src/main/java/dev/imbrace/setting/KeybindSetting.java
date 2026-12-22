package dev.imbrace.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** GLFW key code, or -1 for unbound. */
public final class KeybindSetting extends Setting<Integer> {
    public KeybindSetting(String name, String description, int key) { super(name, description, key); }
    public int key() { return value; }
    public boolean bound() { return value >= 0; }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsInt()); }
}

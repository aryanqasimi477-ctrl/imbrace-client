package dev.imbrace.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class StringSetting extends Setting<String> {
    public static final int MAX_LENGTH = 32;
    private String placeholder = "";

    public StringSetting(String name, String description, String def) { super(name, description, def); }

    public StringSetting placeholder(String p) { this.placeholder = p; return this; }
    public String placeholder() { return placeholder; }

    @Override public void set(String v) {
        super.set(v.length() > MAX_LENGTH ? v.substring(0, MAX_LENGTH) : v);
    }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsString()); }
}

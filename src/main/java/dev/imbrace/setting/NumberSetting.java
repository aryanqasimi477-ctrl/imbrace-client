package dev.imbrace.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
    public final double min, max, step;

    public NumberSetting(String name, String description, double def, double min, double max, double step) {
        super(name, description, def);
        this.min = min; this.max = max; this.step = step;
    }

    public double num() { return value; }
    public int intValue() { return (int) Math.round(value); }

    @Override public void set(Double v) {
        double x = Math.max(min, Math.min(max, v));
        if (step > 0) x = Math.round((x - min) / step) * step + min;
        x = Math.max(min, Math.min(max, x));
        super.set(x);
    }

    public double fraction() { return max == min ? 0 : (value - min) / (max - min); }
    public void setFraction(double f) { set(min + Math.max(0, Math.min(1, f)) * (max - min)); }

    public String display() {
        if (step >= 1 || step == 0) return Long.toString(Math.round(value));
        String s = String.format(java.util.Locale.ROOT, "%.2f", value);
        if (s.contains(".")) s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsDouble()); }
}

package dev.imbrace.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** ARGB colour with cached HSV so hue survives zero saturation while dragging. */
public final class ColorSetting extends Setting<Integer> {
    private float h, s, v, a;

    public ColorSetting(String name, String description, int argb) {
        super(name, description, argb);
        sync(argb);
    }

    private void sync(int argb) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        float max = Math.max(r, Math.max(g, b)) / 255f, min = Math.min(r, Math.min(g, b)) / 255f;
        float d = max - min;
        float nh = h;
        if (d > 1e-5f) {
            float rf = r / 255f, gf = g / 255f, bf = b / 255f;
            if (max == rf) nh = ((gf - bf) / d) % 6f;
            else if (max == gf) nh = (bf - rf) / d + 2f;
            else nh = (rf - gf) / d + 4f;
            nh /= 6f;
            if (nh < 0) nh += 1f;
        }
        h = nh;
        s = max <= 0 ? 0 : d / max;
        v = max;
        a = ((argb >>> 24) & 255) / 255f;
    }

    public static int hsvToArgb(float h, float s, float v, float a) {
        float hh = (h - (float) Math.floor(h)) * 6f;
        int i = (int) hh;
        float f = hh - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        float r, g, b;
        switch (i) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return (Math.round(a * 255) << 24) | (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }

    public float hue() { return h; }
    public float sat() { return s; }
    public float val() { return v; }
    public float alpha() { return a; }

    public void setHsva(float nh, float ns, float nv, float na) {
        h = clamp(nh); s = clamp(ns); v = clamp(nv); a = clamp(na);
        this.value = hsvToArgb(h, s, v, a);
        // notify listeners through the normal path without re-syncing HSV
        super.set(this.value);
    }

    private static float clamp(float f) { return Math.max(0f, Math.min(1f, f)); }

    @Override public void set(Integer argb) { sync(argb); super.set(argb); }
    public int argb() { return value; }
    public String hex() { return String.format("#%06X", value & 0xFFFFFF); }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsInt()); }
}

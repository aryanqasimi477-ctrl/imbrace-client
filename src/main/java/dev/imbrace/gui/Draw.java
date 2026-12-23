package dev.imbrace.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * All 2D drawing for the interface goes through here: rounded rectangles (scanline based, no shader needed),
 * outlines, text, and a global alpha used by the open/close animation. Swapping in SDF shaders or a custom
 * font later only requires changing this class.
 */
public final class Draw {
    /** Global multiplier applied to every colour (open/close fade, panel fade). */
    public static float alpha = 1f;

    private Draw() {}

    public static int a(int argb, double mul) {
        int al = (int) Math.round(((argb >>> 24) & 0xFF) * mul * alpha);
        al = Math.max(0, Math.min(255, al));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int withAlpha(int argb, double alpha01) {
        int al = (int) Math.round(Math.max(0, Math.min(1, alpha01)) * 255);
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int mix(int c1, int c2, double t) {
        t = Math.max(0, Math.min(1, t));
        int a = (int) Math.round(((c1 >>> 24) & 255) * (1 - t) + ((c2 >>> 24) & 255) * t);
        int r = (int) Math.round(((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) Math.round(((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) Math.round((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void rect(DrawContext c, int x, int y, int w, int h, int color) {
        int col = a(color, 1);
        if ((col >>> 24) == 0 || w <= 0 || h <= 0) return;
        c.fill(x, y, x + w, y + h, col);
    }

    private static int inset(int r, int i) {
        double dy = r - i - 0.5;
        double dx = r - Math.sqrt(Math.max(0, (double) r * r - dy * dy));
        return (int) Math.round(dx);
    }

    public static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        int col = a(color, 1);
        if ((col >>> 24) == 0 || w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { c.fill(x, y, x + w, y + h, col); return; }
        for (int i = 0; i < r; i++) {
            int in = inset(r, i);
            c.fill(x + in, y + i, x + w - in, y + i + 1, col);
            c.fill(x + in, y + h - 1 - i, x + w - in, y + h - i, col);
        }
        if (h - 2 * r > 0) c.fill(x, y + r, x + w, y + h - r, col);
    }

    /** One pixel outline following the rounded shape. */
    public static void outline(DrawContext c, int x, int y, int w, int h, int r, int color) {
        int col = a(color, 1);
        if ((col >>> 24) == 0 || w <= 1 || h <= 1) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            c.fill(x, y, x + w, y + 1, col); c.fill(x, y + h - 1, x + w, y + h, col);
            c.fill(x, y + 1, x + 1, y + h - 1, col); c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
            return;
        }
        int prev = Integer.MAX_VALUE;
        for (int i = 0; i < r; i++) {
            int in = inset(r, i);
            int span = (i == 0) ? (w - 2 * in) : Math.max(1, (prev == Integer.MAX_VALUE ? 1 : prev - in));
            if (i == 0) {
                c.fill(x + in, y, x + w - in, y + 1, col);
                c.fill(x + in, y + h - 1, x + w - in, y + h, col);
            } else {
                c.fill(x + in, y + i, x + in + span, y + i + 1, col);
                c.fill(x + w - in - span, y + i, x + w - in, y + i + 1, col);
                c.fill(x + in, y + h - 1 - i, x + in + span, y + h - i, col);
                c.fill(x + w - in - span, y + h - 1 - i, x + w - in, y + h - i, col);
            }
            prev = in;
        }
        if (h - 2 * r > 0) {
            c.fill(x, y + r, x + 1, y + h - r, col);
            c.fill(x + w - 1, y + r, x + w, y + h - r, col);
        }
    }

    // ---- text --------------------------------------------------------------------------------------------

    public static void text(DrawContext c, TextRenderer tr, String s, int x, int y, int color) {
        int col = a(color, 1);
        if ((col >>> 24) < 8 || s.isEmpty()) return; // vanilla treats near-zero alpha as opaque
        c.drawText(tr, s, x, y, col, false);
    }

    public static void bold(DrawContext c, TextRenderer tr, String s, int x, int y, int color) {
        int col = a(color, 1);
        if ((col >>> 24) < 8 || s.isEmpty()) return;
        c.drawText(tr, Text.literal(s).formatted(Formatting.BOLD), x, y, col, false);
    }

    public static void textRight(DrawContext c, TextRenderer tr, String s, int right, int y, int color) {
        text(c, tr, s, right - tr.getWidth(s), y, color);
    }

    public static void textCentered(DrawContext c, TextRenderer tr, String s, int cx, int y, int color) {
        text(c, tr, s, cx - tr.getWidth(s) / 2, y, color);
    }

    public static String fit(TextRenderer tr, String s, int maxWidth) {
        if (tr.getWidth(s) <= maxWidth) return s;
        int budget = Math.max(0, maxWidth - tr.getWidth("..."));
        int end = s.length();
        while (end > 0 && tr.getWidth(s.substring(0, end)) > budget) end--;
        return s.substring(0, end) + "...";
    }
}

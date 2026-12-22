package dev.imbrace.gui;

import net.minecraft.client.gui.DrawContext;

/** Small reusable controls drawn by both the module grid and the settings panel. */
public final class Widgets {
    public static final int SWITCH_W = 22, SWITCH_H = 12;

    private Widgets() {}

    /** Animated pill switch; (x, y) is its top-left corner. */
    public static void toggle(DrawContext c, Ui ui, String id, int x, int y, boolean on, int onTrack) {
        double t = ui.anim("sw:" + id, on ? 1 : 0, 18);
        int track = Draw.mix(Theme.TRACK, onTrack, t);
        Draw.round(c, x, y, SWITCH_W, SWITCH_H, SWITCH_H / 2, track);
        int knob = Draw.mix(0xFFECECEC, Theme.inkOn(onTrack), t);
        int kx = x + 2 + (int) Math.round(t * (SWITCH_W - SWITCH_H));
        Draw.round(c, kx, y + 2, 8, 8, 4, knob);
    }

    /** Tile background that brightens on hover. Returns the hover amount 0..1. */
    public static double tile(DrawContext c, Ui ui, String id, int x, int y, int w, int h) {
        double hv = ui.anim("hv:" + id, ui.hovered(x, y, w, h) ? 1 : 0, 18);
        Draw.round(c, x, y, w, h, 6, Draw.mix(Theme.TILE, Theme.TILE_HOVER, hv));
        return hv;
    }
}

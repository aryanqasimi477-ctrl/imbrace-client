package dev.imbrace.gui;

import dev.imbrace.modules.InterfaceModule;

/**
 * Palette measured from the reference interface's dark glass workspace:
 * window #E6191919, tile #C9222222 / hover #E0292929, text #ECECEC, muted #8A8A94, dim #62626B,
 * dark ink #191919 used on light accent fills.
 */
public final class Theme {
    public static final int TEXT = 0xFFECECEC;
    public static final int MUTED = 0xFF8A8A94;
    public static final int DIM = 0xFF62626B;
    public static final int INK = 0xFF191919;
    public static final int WHITE_INK = 0xFFF5F5F7;

    public static final int TILE = 0xC9222222;
    public static final int TILE_HOVER = 0xE0292929;
    public static final int PANEL = 0xF21C1C1E;
    public static final int RIM = 0x17FFFFFF;
    public static final int RIM_STRONG = 0x2AFFFFFF;
    public static final int TRACK = 0x33FFFFFF;

    private Theme() {}

    public static int accent() { return InterfaceModule.accent(); }

    public static int window() {
        return InterfaceModule.solid() ? 0xFF191919 : Draw.withAlpha(0x191919, InterfaceModule.opacity());
    }

    public static double luminance(int rgb) {
        double r = lin(((rgb >> 16) & 255) / 255.0), g = lin(((rgb >> 8) & 255) / 255.0), b = lin((rgb & 255) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double lin(double c) { return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4); }

    /** Readable ink (dark or light) for text drawn on the given fill. */
    public static int inkOn(int fill) { return luminance(fill) > 0.30 ? INK : WHITE_INK; }
}

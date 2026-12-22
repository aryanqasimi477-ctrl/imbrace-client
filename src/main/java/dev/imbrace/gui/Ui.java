package dev.imbrace.gui;

import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immediate-mode interaction layer. While rendering, widgets register hit regions; the next mouse event is
 * resolved against the regions of the frame that is currently on screen (topmost = registered last).
 */
public final class Ui {
    @FunctionalInterface public interface ClickHandler { boolean on(int button, double mx, double my); }
    @FunctionalInterface public interface DragHandler { void on(double mx, double my); }

    public static final class Hit {
        public final int x, y, w, h;
        public final ClickHandler click;
        public DragHandler drag;
        Hit(int x, int y, int w, int h, ClickHandler click) { this.x = x; this.y = y; this.w = w; this.h = h; this.click = click; }
        public boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private List<Hit> live = new ArrayList<>();
    private List<Hit> building = new ArrayList<>();
    private final Map<String, Anim> anims = new HashMap<>();
    private int[] clip; // x, y, w, h of the active scissor, or null

    public double mouseX, mouseY;
    public boolean animated = true;

    public void begin(double mx, double my) {
        building = new ArrayList<>();
        mouseX = mx; mouseY = my;
        clip = null;
    }

    public void end() { live = building; }

    // ---- hit regions -------------------------------------------------------------------------------------

    public Hit hit(int x, int y, int w, int h, ClickHandler click) {
        int hx = x, hy = y, hw = w, hh = h;
        if (clip != null) {
            int x2 = Math.min(x + w, clip[0] + clip[2]), y2 = Math.min(y + h, clip[1] + clip[3]);
            hx = Math.max(x, clip[0]); hy = Math.max(y, clip[1]);
            hw = Math.max(0, x2 - hx); hh = Math.max(0, y2 - hy);
        }
        Hit hitObj = new Hit(hx, hy, hw, hh, click);
        building.add(hitObj);
        return hitObj;
    }

    /** A hit that swallows clicks without doing anything (so panels block what is beneath them). */
    public void block(int x, int y, int w, int h) { hit(x, y, w, h, (b, mx, my) -> true); }

    public boolean hovered(int x, int y, int w, int h) {
        if (clip != null && (mouseX < clip[0] || mouseX >= clip[0] + clip[2] || mouseY < clip[1] || mouseY >= clip[1] + clip[3])) return false;
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    public Hit resolve(double mx, double my) {
        for (int i = live.size() - 1; i >= 0; i--) {
            Hit h = live.get(i);
            if (h.w > 0 && h.h > 0 && h.contains(mx, my)) return h;
        }
        return null;
    }

    /** Dispatches a click; returns the hit that consumed it (for drag tracking) or null. */
    public Hit click(int button, double mx, double my) {
        for (int i = live.size() - 1; i >= 0; i--) {
            Hit h = live.get(i);
            if (h.w > 0 && h.h > 0 && h.contains(mx, my) && h.click.on(button, mx, my)) return h;
        }
        return null;
    }

    // ---- clipping ----------------------------------------------------------------------------------------

    public void clip(DrawContext c, int x, int y, int w, int h) {
        c.enableScissor(x, y, x + w, y + h);
        clip = new int[] { x, y, w, h };
    }

    public void unclip(DrawContext c) {
        c.disableScissor();
        clip = null;
    }

    // ---- animation ---------------------------------------------------------------------------------------

    public double anim(String key, double target, double speed) {
        return anims.computeIfAbsent(key, k -> new Anim(target)).to(target, speed, animated);
    }

    public double animFrom(String key, double start, double target, double speed) {
        return anims.computeIfAbsent(key, k -> new Anim(start)).to(target, speed, animated);
    }

    public void forget(String key) { anims.remove(key); }
}

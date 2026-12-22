package dev.imbrace.gui;

import dev.imbrace.core.Module;
import dev.imbrace.setting.BooleanSetting;
import dev.imbrace.setting.ColorSetting;
import dev.imbrace.setting.KeybindSetting;
import dev.imbrace.setting.ModeSetting;
import dev.imbrace.setting.NumberSetting;
import dev.imbrace.setting.Setting;
import dev.imbrace.setting.StringSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Right-click settings panel. One control per setting type, all drawn in the same glass language as the module grid.
 * Add a new Setting subclass -> add one branch in {@link #control}.
 */
public final class SettingsPanel {
    private static final int GAP = 6;
    private static final int[] SLIDER_CH = {0, 1, 2, 3};
    private static final String[] SLIDER_NAME = {"H", "S", "B", "A"};

    public Setting<?> listening;      // keybind capturing the next key
    public StringSetting editing;     // text field with focus
    public ColorSetting expanded;     // colour picker currently open
    public double scroll;             // target scroll offset (pixels)
    public int focusEpoch;            // bumped whenever a click gives a control focus
    private int contentHeight;

    public void reset() { listening = null; editing = null; expanded = null; scroll = 0; }

    public boolean capturing() { return listening != null || editing != null; }

    public void scrollBy(double dy) { scroll = Math.max(0, scroll - dy * 22); }

    // ---- input -------------------------------------------------------------------------------------------

    public boolean keyPressed(int key) {
        if (listening instanceof KeybindSetting kb) {
            if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) kb.set(-1);
            else if (key != GLFW.GLFW_KEY_ESCAPE) kb.set(key);
            listening = null;
            Sounds.click(1.2f);
            return true;
        }
        if (editing != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                editing = null;
            } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
                String s = editing.get();
                if (!s.isEmpty()) editing.set(s.substring(0, s.length() - 1));
            }
            return true;
        }
        return false;
    }

    public boolean charTyped(int cp) {
        if (editing != null && cp >= 32 && cp != 127) {
            editing.set(editing.get() + new String(Character.toChars(cp)));
            return true;
        }
        return false;
    }

    // ---- rendering ---------------------------------------------------------------------------------------

    public void render(DrawContext c, TextRenderer tr, Ui ui, Module m, int px, int py, int pw, int ph) {
        ui.block(px, py, pw, ph);
        ui.clip(c, px, py + 1, pw, ph - 2);

        int ix = px + 12, iw = pw - 24;
        int maxScroll = Math.max(0, contentHeight - (ph - 12));
        if (scroll > maxScroll) scroll = maxScroll;
        double sc = ui.anim("panel-scroll", scroll, 20);
        int top = py + 12 - (int) Math.round(sc);
        int y = top;

        Draw.bold(c, tr, m.name, ix, y, Theme.TEXT);
        y += 12;
        Draw.text(c, tr, Draw.fit(tr, m.description, iw), ix, y, Theme.MUTED);
        y += 20;

        y = eyebrow(c, tr, "GENERAL", ix, y);
        y = switchTile(c, tr, ui, m.name + ":enabled", ix, y, iw, "Enabled", m.enabled(), () -> { if (!m.alwaysOn()) m.toggle(); });
        y = keybindTile(c, tr, ui, m.name + ":bind", ix, y, iw, m.bind);

        List<Setting<?>> visible = new ArrayList<>();
        for (Setting<?> s : m.settings()) if (s.isVisible()) visible.add(s);
        if (!visible.isEmpty()) {
            y += 4;
            y = eyebrow(c, tr, "SETTINGS", ix, y);
            for (Setting<?> s : visible) y = control(c, tr, ui, m, s, ix, y, iw);
        }

        y += 4;
        y = resetTile(c, tr, ui, m, ix, y, iw);
        contentHeight = y - top + 8;
        ui.unclip(c);
    }

    private int control(DrawContext c, TextRenderer tr, Ui ui, Module m, Setting<?> s, int x, int y, int w) {
        String id = m.name + ":" + s.name;
        if (s instanceof BooleanSetting b) return switchTile(c, tr, ui, id, x, y, w, b.name, b.on(), b::toggle);
        if (s instanceof NumberSetting n) return numberTile(c, tr, ui, id, x, y, w, n);
        if (s instanceof ModeSetting md) return modeTile(c, tr, ui, id, x, y, w, md);
        if (s instanceof ColorSetting col) return colorTile(c, tr, ui, id, x, y, w, col);
        if (s instanceof KeybindSetting kb) return keybindTile(c, tr, ui, id, x, y, w, kb);
        if (s instanceof StringSetting str) return stringTile(c, tr, ui, id, x, y, w, str);
        return y;
    }

    private int eyebrow(DrawContext c, TextRenderer tr, String label, int x, int y) {
        Draw.text(c, tr, label, x + 2, y, Theme.DIM);
        return y + 13;
    }

    // ---- controls ----------------------------------------------------------------------------------------

    private int switchTile(DrawContext c, TextRenderer tr, Ui ui, String id, int x, int y, int w, String label, boolean on, Runnable toggle) {
        int h = 28;
        Widgets.tile(c, ui, id, x, y, w, h);
        Draw.text(c, tr, label, x + 10, y + 10, Theme.TEXT);
        Widgets.toggle(c, ui, id, x + w - 10 - Widgets.SWITCH_W, y + 8, on, Theme.accent());
        ui.hit(x, y, w, h, (b, mx, my) -> {
            if (b != 0) return false;
            toggle.run();
            Sounds.click(on ? 0.9f : 1.15f);
            return true;
        });
        return y + h + GAP;
    }

    private int keybindTile(DrawContext c, TextRenderer tr, Ui ui, String id, int x, int y, int w, KeybindSetting s) {
        int h = 28;
        Widgets.tile(c, ui, id, x, y, w, h);
        Draw.text(c, tr, s.name, x + 10, y + 10, Theme.TEXT);
        boolean wait = listening == s;
        String label = wait ? "Press key?" : KeyNames.name(s.key());
        int bw = Math.max(44, tr.getWidth(label) + 16);
        int bx = x + w - 8 - bw;
        double t = ui.anim("kb:" + id, wait ? 1 : 0, 16);
        Draw.round(c, bx, y + 5, bw, 18, 5, Draw.mix(0x33000000, Draw.withAlpha(Theme.accent(), 0.25), t));
        if (wait) Draw.outline(c, bx, y + 5, bw, 18, 5, Draw.withAlpha(Theme.accent(), 0.8));
        Draw.textCentered(c, tr, label, bx + bw / 2, y + 10, wait ? Theme.accent() : Theme.TEXT);
        ui.hit(x, y, w, h, (b, mx, my) -> {
            if (b == 0) { listening = s; editing = null; }
            else if (b == 1) { s.set(-1); listening = null; }
            else return false;
            focusEpoch++;
            Sounds.click(1.1f);
            return true;
        });
        return y + h + GAP;
    }

    private int numberTile(DrawContext c, TextRenderer tr, Ui ui, String id, int x, int y, int w, NumberSetting s) {
        int h = 34;
        Widgets.tile(c, ui, id, x, y, w, h);
        Draw.text(c, tr, s.name, x + 10, y + 7, Theme.TEXT);
        Draw.textRight(c, tr, s.display(), x + w - 10, y + 7, Theme.MUTED);
        int tx = x + 10, tw = w - 20, ty = y + 23;
        Draw.round(c, tx, ty, tw, 4, 2, Theme.TRACK);
        double f = ui.anim("sl:" + id, s.fraction(), 22);
        int fw = (int) Math.round(f * tw);
        Draw.round(c, tx, ty, Math.max(4, fw), 4, 2, Theme.accent());
        Draw.round(c, tx + fw - 3, ty - 2, 7, 8, 3, Theme.WHITE_INK);
        Ui.Hit hit = ui.hit(x, y, w, h, (b, mx, my) -> {
            if (b != 0) return false;
            s.setFraction((mx - tx) / tw);
            return true;
        });
        hit.drag = (mx, my) -> s.setFraction((mx - tx) / tw);
        return y + h + GAP;
    }

    private int modeTile(DrawContext c, TextRenderer tr, Ui ui, String id, int x, int y, int w, ModeSetting s) {
        int n = s.modes.size();
        if (n <= 3) {
            int h = 40;
            Widgets.tile(c, ui, id, x, y, w, h);
            Draw.text(c, tr, s.name, x + 10, y + 7, Theme.TEXT);
            int gap = 4, sw = (w - 20 - (n - 1) * gap) / n;
            for (int i = 0; i < n; i++) {
                String mode = s.modes.get(i);
                int sx = x + 10 + i * (sw + gap), sy = y + 20;
                boolean sel = s.get().equals(mode);
                double t = ui.anim("seg:" + id + ":" + i, sel ? 1 : 0, 18);
                double hv = ui.anim("seghv:" + id + ":" + i, ui.hovered(sx, sy, sw, 14) ? 1 : 0, 18);
                int fill = Draw.mix(Draw.mix(0x22000000, 0x33FFFFFF, hv), Theme.accent(), t);
                Draw.round(c, sx, sy, sw, 14, 5, fill);
                Draw.textCentered(c, tr, Draw.fit(tr, mode, sw - 6), sx + sw / 2, sy + 3, Draw.mix(Theme.MUTED, Theme.inkOn(Theme.accent()), t));
                ui.hit(sx, sy, sw, 14, (b, mx, my) -> {
                    if (b != 0) return false;
                    s.set(mode);
                    Sounds.click(1.0f);
                    return true;
                });
            }
            return y + h + GAP;
        }
        int h = 28;
        Widgets.tile(c, ui, id, x, y, w, h);
        Draw.text(c, tr, s.name, x + 10, y + 10, Theme.TEXT);
        String v = "< " + s.get() + " >";
        Draw.textRight(c, tr, v, x + w - 10, y + 10, Theme.accent());
        ui.hit(x, y, w, h, (b, mx, my) -> {
            if (b == 0) s.cycle(mx < x + w / 2.0 ? -1 : 1);
            else if (b == 1) s.cycle(-1);
            else return false;
            Sounds.click(1.0f);
            return true;
        });
        return y + h + GAP;
    }

    private int colorTile(DrawContext c, TextRenderer tr, Ui ui, String id, int x, int y, int w, ColorSetting s) {
        boolean open = expanded == s;
        double ex = ui.anim("cx:" + id, open ? 1 : 0, 16);
        int bodyH = 4 * 18 + 6;
        int h = 28 + (int) Math.round(ex * bodyH);
        Widgets.tile(c, ui, id, x, y, w, h);
        Draw.text(c, tr, s.name, x + 10, y + 10, Theme.TEXT);
        int sx = x + w - 10 - 24;
        Draw.round(c, sx, y + 8, 24, 12, 4, s.argb() | 0xFF000000);
        Draw.outline(c, sx, y + 8, 24, 12, 4, Theme.RIM_STRONG);
        Draw.textRight(c, tr, s.hex(), sx - 6, y + 10, Theme.MUTED);
        ui.hit(x, y, w, 28, (b, mx, my) -> {
            if (b != 0) return false;
            expanded = open ? null : s;
            Sounds.click(1.05f);
            return true;
        });
        if (ex > 0.02) {
            float prev = Draw.alpha;
            Draw.alpha = prev * (float) ex;
            int bx = x + 24, bw = w - 24 - 36;
            for (int i = 0; i < 4; i++) {
                int ry = y + 30 + i * 18;
                int ch = SLIDER_CH[i];
                Draw.text(c, tr, SLIDER_NAME[i], x + 10, ry + 2, Theme.MUTED);
                drawChannelBar(c, s, ch, bx, ry + 5, bw);
                float val = channel(s, ch);
                int kx = bx + Math.round(val * bw);
                Draw.round(c, kx - 2, ry + 2, 5, 10, 2, Theme.WHITE_INK);
                String shown = ch == 0 ? Math.round(val * 360) + "" : Math.round(val * 100) + "";
                Draw.textRight(c, tr, shown, x + w - 10, ry + 2, Theme.MUTED);
                if (open && ex > 0.9) {
                    final int chf = ch;
                    Ui.Hit hit = ui.hit(bx - 2, ry, bw + 4, 14, (b, mx, my) -> {
                        if (b != 0) return false;
                        setChannel(s, chf, (mx - bx) / bw);
                        return true;
                    });
                    hit.drag = (mx, my) -> setChannel(s, chf, (mx - bx) / bw);
                }
            }
            Draw.alpha = prev;
        }
        return y + h + GAP;
    }

    private static float channel(ColorSetting s, int ch) {
        return switch (ch) { case 0 -> s.hue(); case 1 -> s.sat(); case 2 -> s.val(); default -> s.alpha(); };
    }

    private static void setChannel(ColorSetting s, int ch, double t) {
        float f = (float) Math.max(0, Math.min(1, t));
        switch (ch) {
            case 0 -> s.setHsva(f, s.sat(), s.val(), s.alpha());
            case 1 -> s.setHsva(s.hue(), f, s.val(), s.alpha());
            case 2 -> s.setHsva(s.hue(), s.sat(), f, s.alpha());
            default -> s.setHsva(s.hue(), s.sat(), s.val(), f);
        }
    }

    private static void drawChannelBar(DrawContext c, ColorSetting s, int ch, int x, int y, int w) {
        int step = 3;
        int cols = Math.max(2, w / step);
        for (int i = 0; i < cols; i++) {
            float t = i / (float) (cols - 1);
            int col = switch (ch) {
                case 0 -> ColorSetting.hsvToArgb(t, 1f, 1f, 1f);
                case 1 -> ColorSetting.hsvToArgb(s.hue(), t, Math.max(0.35f, s.val()), 1f);
                case 2 -> ColorSetting.hsvToArgb(s.hue(), s.sat(), t, 1f);
                default -> Draw.mix(0xFF2A2A2E, ColorSetting.hsvToArgb(s.hue(), s.sat(), s.val(), 1f) | 0xFF000000, t);
            };
            int cw = (i == cols - 1) ? w - i * step : step;
            Draw.rect(c, x + i * step, y, cw, 4, col | 0xFF000000);
        }
    }

    private int stringTile(DrawContext c, TextRenderer tr, Ui ui, String id, int x, int y, int w, StringSetting s) {
        int h = 40;
        Widgets.tile(c, ui, id, x, y, w, h);
        Draw.text(c, tr, s.name, x + 10, y + 7, Theme.TEXT);
        boolean focus = editing == s;
        int fx = x + 10, fy = y + 19, fw = w - 20, fh = 16;
        Draw.round(c, fx, fy, fw, fh, 5, 0x44000000);
        if (focus) Draw.outline(c, fx, fy, fw, fh, 5, Draw.withAlpha(Theme.accent(), 0.8));
        String text = s.get();
        if (text.isEmpty() && !focus) {
            Draw.text(c, tr, Draw.fit(tr, s.placeholder().isEmpty() ? "Type here" : s.placeholder(), fw - 10), fx + 6, fy + 4, Theme.DIM);
        } else {
            String shown = Draw.fit(tr, text, fw - 14);
            Draw.text(c, tr, shown, fx + 6, fy + 4, Theme.TEXT);
            if (focus && (System.currentTimeMillis() / 500) % 2 == 0) {
                Draw.rect(c, fx + 7 + tr.getWidth(shown), fy + 3, 1, 10, Theme.accent());
            }
        }
        ui.hit(x, y, w, h, (b, mx, my) -> {
            if (b != 0) return false;
            editing = s; listening = null;
            focusEpoch++;
            Sounds.click(1.1f);
            return true;
        });
        return y + h + GAP;
    }

    private int resetTile(DrawContext c, TextRenderer tr, Ui ui, Module m, int x, int y, int w) {
        int h = 24;
        String id = m.name + ":reset";
        double hv = Widgets.tile(c, ui, id, x, y, w, h);
        Draw.textCentered(c, tr, "Reset to defaults", x + w / 2, y + 8, Draw.mix(Theme.MUTED, Theme.TEXT, hv));
        ui.hit(x, y, w, h, (b, mx, my) -> {
            if (b != 0) return false;
            for (Setting<?> s : m.settings()) s.reset();
            m.bind.reset();
            Sounds.click(0.8f);
            return true;
        });
        return y + h + GAP;
    }
}

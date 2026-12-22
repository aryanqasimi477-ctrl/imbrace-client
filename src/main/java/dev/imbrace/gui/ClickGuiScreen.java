package dev.imbrace.gui;

import dev.imbrace.core.Category;
import dev.imbrace.core.Config;
import dev.imbrace.core.Module;
import dev.imbrace.core.ModuleManager;
import dev.imbrace.modules.InterfaceModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Glass workspace: category sidebar on the left, module grid in the middle, right-click settings panel that
 * slides in from the right. Metrics follow the measured reference layout (124px sidebar, 28px rows on a 34px
 * pitch, 8px grid gap, 224px settings panel, 39px header).
 */
public final class ClickGuiScreen extends Screen {
    private static final int W = 566, H = 340, HEADER = 39, SIDEBAR = 124, GAP = 10, PAD = 12;
    private static final int ROW = 28, PITCH = 34, GRID_GAP = 8, PANEL_W = 224, RADIUS = 10;
    private static Category lastCategory = Category.COMBAT;

    private final Ui ui = new Ui();
    private final SettingsPanel panel = new SettingsPanel();
    private Category category = lastCategory;
    private String search = "";
    private Module selected;
    private double gridScroll;
    private Ui.DragHandler activeDrag;
    private final long openStart = System.currentTimeMillis();
    private boolean closing;
    private long closeStart;

    // geometry of the last frame, used for wheel routing
    private int panelX, panelY, panelW, panelH;

    public ClickGuiScreen() { super(Text.literal("IMBRACE")); }

    @Override public boolean shouldPause() { return false; }

    // ---- rendering ---------------------------------------------------------------------------------------

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        boolean animated = InterfaceModule.animations();
        ui.animated = animated;

        long now = System.currentTimeMillis();
        double p;
        if (closing) {
            p = animated ? 1 - Math.min(1, (now - closeStart) / 150.0) : 0;
            if (p <= 0) { Draw.alpha = 1f; Config.save(); mc.setScreen(null); return; }
        } else {
            double t = animated ? Math.min(1, (now - openStart) / 220.0) : 1;
            p = 1 - Math.pow(1 - t, 3);
        }
        Draw.alpha = (float) p;
        int oy = (int) Math.round((1 - p) * -14);

        ui.begin(closing ? -9999 : mouseX, closing ? -9999 : mouseY);

        if (InterfaceModule.dim()) Draw.rect(ctx, 0, 0, width, height, 0x66000000);

        int ww = Math.min(W, width - 20), wh = Math.min(H, height - 20);
        int wx = (width - ww) / 2, wy = (height - wh) / 2 + oy;

        // window
        Draw.round(ctx, wx, wy, ww, wh, RADIUS, Theme.window());
        Draw.outline(ctx, wx, wy, ww, wh, RADIUS, Theme.RIM);
        ui.block(wx, wy, ww, wh);

        drawHeader(ctx, tr, wx, wy, ww);
        int cy = wy + HEADER + 8;
        drawSidebar(ctx, tr, wx, cy, wh);

        int cx = wx + PAD + SIDEBAR + GAP;
        int cw = ww - PAD - SIDEBAR - GAP - PAD;
        int ch = wy + wh - PAD - cy;

        double pa = ui.anim("panel", selected != null ? 1 : 0, 14);
        int gridW = cw - (int) Math.round((PANEL_W + GAP) * pa);
        drawGrid(ctx, tr, cx, cy, gridW, ch);

        if (pa > 0.01 && selected != null) {
            panelW = PANEL_W;
            panelH = ch;
            panelX = cx + cw - PANEL_W + (int) Math.round((1 - pa) * (PANEL_W + 24));
            panelY = cy;
            float prev = Draw.alpha;
            Draw.alpha = prev * (float) pa;
            Draw.round(ctx, panelX, panelY, panelW, panelH, 8, Theme.PANEL);
            Draw.outline(ctx, panelX, panelY, panelW, panelH, 8, Theme.RIM);
            panel.render(ctx, tr, ui, selected, panelX, panelY, panelW, panelH);
            Draw.alpha = prev;
        } else {
            panelW = 0;
        }

        ui.end();
        Draw.alpha = 1f;
    }

    private void drawHeader(DrawContext ctx, TextRenderer tr, int wx, int wy, int ww) {
        Draw.bold(ctx, tr, "IMBRACE", wx + PAD + 2, wy + 12, Theme.TEXT);
        Draw.text(ctx, tr, "CLIENT", wx + PAD + 2 + tr.getWidth("IMBRACE") + 6, wy + 12, Theme.accent());

        int sw = Math.min(160, ww - 240), sh = 18;
        int sx = wx + ww - PAD - sw, sy = wy + 10;
        boolean hov = ui.hovered(sx, sy, sw, sh);
        double hv = ui.anim("search-hv", hov ? 1 : 0, 18);
        Draw.round(ctx, sx, sy, sw, sh, 6, Draw.mix(0x44000000, 0x66000000, hv));
        boolean typing = !panel.capturing();
        if (typing) Draw.outline(ctx, sx, sy, sw, sh, 6, Draw.withAlpha(Theme.accent(), 0.35));
        if (search.isEmpty()) {
            Draw.text(ctx, tr, "Search modules", sx + 8, sy + 5, Theme.DIM);
        } else {
            String shown = Draw.fit(tr, search, sw - 20);
            Draw.text(ctx, tr, shown, sx + 8, sy + 5, Theme.TEXT);
            if (typing && (System.currentTimeMillis() / 500) % 2 == 0) {
                Draw.rect(ctx, sx + 9 + tr.getWidth(shown), sy + 4, 1, 10, Theme.accent());
            }
        }
        ui.hit(sx, sy, sw, sh, (b, mx, my) -> {
            if (b == 1) { search = ""; gridScroll = 0; return true; }
            return b == 0;
        });

        Draw.rect(ctx, wx + PAD, wy + HEADER, ww - 2 * PAD, 1, Theme.RIM);
    }

    private void drawSidebar(DrawContext ctx, TextRenderer tr, int wx, int top, int wh) {
        int x = wx + PAD;
        boolean searching = !search.isEmpty();
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            Category cat = cats[i];
            int y = top + i * PITCH;
            boolean sel = !searching && cat == category;
            String id = "cat:" + cat.name();
            double hv = ui.anim("hv:" + id, ui.hovered(x, y, SIDEBAR, ROW) ? 1 : 0, 18);
            double st = ui.anim("sel:" + id, sel ? 1 : 0, 16);
            int fill = Draw.mix(Draw.mix(0x00222222, Theme.TILE, hv), Theme.TILE_HOVER, st);
            Draw.round(ctx, x, y, SIDEBAR, ROW, 6, fill);
            if (st > 0.02) {
                Draw.round(ctx, x + 6, y + 8, 3, 12, 1, Draw.withAlpha(Theme.accent(), st));
            }
            int tx = x + 16;
            Draw.bold(ctx, tr, cat.label, tx, y + 10, Draw.mix(Theme.MUTED, Theme.TEXT, Math.max(st, hv * 0.6)));
            int count = ModuleManager.inCategory(cat).size();
            Draw.textRight(ctx, tr, Integer.toString(count), x + SIDEBAR - 10, y + 10, Draw.mix(Theme.DIM, Theme.MUTED, st));
            ui.hit(x, y, SIDEBAR, ROW, (b, mx, my) -> {
                if (b != 0) return false;
                category = cat; lastCategory = cat; search = ""; gridScroll = 0;
                Sounds.click(1.0f);
                return true;
            });
        }
        Draw.text(ctx, tr, "v0.1.0", x + 4, top + wh - HEADER - 8 - PAD - 9, Theme.DIM);
    }

    private void drawGrid(DrawContext ctx, TextRenderer tr, int cx, int cy, int gridW, int ch) {
        List<Module> mods = search.isEmpty() ? ModuleManager.inCategory(category) : ModuleManager.search(search);
        if (mods.isEmpty()) {
            String msg = search.isEmpty() ? "No modules in this category yet" : "No modules match your search";
            Draw.textCentered(ctx, tr, msg, cx + gridW / 2, cy + 20, Theme.DIM);
            return;
        }
        int cols = gridW >= 320 ? 2 : 1;
        int tileW = (gridW - (cols - 1) * GRID_GAP) / cols;
        int rows = (mods.size() + cols - 1) / cols;
        int contentH = rows * PITCH - (PITCH - ROW);
        int maxScroll = Math.max(0, contentH - ch);
        gridScroll = Math.max(0, Math.min(maxScroll, gridScroll));
        int sc = (int) Math.round(ui.anim("grid-scroll", gridScroll, 20));

        ui.clip(ctx, cx - 2, cy - 2, gridW + 4, ch + 4);
        for (int i = 0; i < mods.size(); i++) {
            int col = i % cols, row = i / cols;
            int x = cx + col * (tileW + GRID_GAP);
            int y = cy + row * PITCH - sc;
            if (y + ROW < cy - 2 || y > cy + ch + 2) continue;
            drawTile(ctx, tr, mods.get(i), x, y, tileW);
        }
        ui.unclip(ctx);

        if (maxScroll > 0) {
            int trackH = ch;
            int barH = Math.max(18, (int) (trackH * (ch / (double) contentH)));
            int barY = cy + (int) ((trackH - barH) * (sc / (double) maxScroll));
            Draw.round(ctx, cx + gridW + 2, barY, 2, barH, 1, 0x40FFFFFF);
        }
    }

    private void drawTile(DrawContext ctx, TextRenderer tr, Module m, int x, int y, int w) {
        String id = "m:" + m.name;
        int accent = Theme.accent();
        boolean hov = ui.hovered(x, y, w, ROW);
        double hv = ui.anim("hv:" + id, hov ? 1 : 0, 18);
        double en = ui.anim("en:" + id, m.enabled() ? 1 : 0, 16);

        int base = Draw.mix(Theme.TILE, Theme.TILE_HOVER, hv);
        int onFill = Draw.mix(Draw.withAlpha(accent, 0.92), accent | 0xFF000000, hv);
        Draw.round(ctx, x, y, w, ROW, 6, Draw.mix(base, onFill, en));
        if (selected == m) Draw.outline(ctx, x, y, w, ROW, 6, Draw.mix(Draw.withAlpha(accent, 0.9), Draw.withAlpha(Theme.inkOn(accent), 0.55), en));

        int ink = Theme.inkOn(accent);
        int title = Draw.mix(Theme.TEXT, ink, en);
        int sub = Draw.mix(Theme.MUTED, Draw.withAlpha(ink, 0.65), en);
        int textW = w - 10 - Widgets.SWITCH_W - 16;
        Draw.bold(ctx, tr, m.name, x + 10, y + 5, title);
        Draw.text(ctx, tr, Draw.fit(tr, m.description, textW), x + 10, y + 16, sub);
        Widgets.toggle(ctx, ui, id, x + w - 10 - Widgets.SWITCH_W, y + 8, m.enabled(), ink);

        ui.hit(x, y, w, ROW, (b, mx, my) -> {
            if (b == 0) {
                if (m.alwaysOn()) openPanel(m); else m.toggle();
                Sounds.click(m.enabled() ? 1.15f : 0.9f);
                return true;
            }
            if (b == 1) { openPanel(m); Sounds.click(1.05f); return true; }
            return false;
        });
    }

    private void openPanel(Module m) {
        if (selected == m) { selected = null; return; }
        selected = m;
        panel.reset();
    }

    // ---- input -------------------------------------------------------------------------------------------

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (closing) return true;
        int epoch = panel.focusEpoch;
        Ui.Hit hit = ui.click(click.button(), click.x(), click.y());
        activeDrag = hit != null ? hit.drag : null;
        if (panel.focusEpoch == epoch) { panel.listening = null; panel.editing = null; }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        activeDrag = null;
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (activeDrag != null) activeDrag.on(click.x(), click.y());
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        boolean overPanel = panelW > 0 && mouseX >= panelX && mouseX < panelX + panelW && mouseY >= panelY && mouseY < panelY + panelH;
        if (overPanel) panel.scrollBy(vertical);
        else gridScroll = Math.max(0, gridScroll - vertical * 28);
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (panel.keyPressed(key)) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (!search.isEmpty()) search = "";
            else if (selected != null) selected = null;
            else close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) { search = search.substring(0, search.length() - 1); gridScroll = 0; }
            return true;
        }
        if (key == InterfaceModule.openKey()) { close(); return true; }
        return false;
    }

    @Override
    public boolean charTyped(CharInput input) {
        int cp = input.codepoint();
        if (panel.charTyped(cp)) return true;
        if (cp >= 32 && cp != 127 && search.length() < 24) {
            search += new String(Character.toChars(cp));
            gridScroll = 0;
            return true;
        }
        return false;
    }

    @Override
    public void close() {
        if (closing) return;
        closing = true;
        closeStart = System.currentTimeMillis();
        panel.reset();
        Config.save();
    }
}

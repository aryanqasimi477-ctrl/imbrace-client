package dev.imbrace.modules;

import dev.imbrace.core.Category;
import dev.imbrace.core.Module;
import dev.imbrace.core.ModuleManager;
import dev.imbrace.core.Notifications;
import dev.imbrace.gui.Draw;
import dev.imbrace.gui.Theme;
import dev.imbrace.setting.BooleanSetting;
import dev.imbrace.setting.ColorSetting;
import dev.imbrace.setting.ModeSetting;
import dev.imbrace.setting.NumberSetting;
import dev.imbrace.setting.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** In-game HUD: watermark, enabled-module list and toggle notifications. */
public final class OverlayModule extends Module {
    private final BooleanSetting watermark = add(new BooleanSetting("Watermark", "Show the client label", true));
    private final StringSetting label = add(new StringSetting("Label", "Text shown in the watermark", "IMBRACE").placeholder("Client name"));
    private final BooleanSetting list = add(new BooleanSetting("Module list", "List enabled modules", true));
    private final ModeSetting side = add(new ModeSetting("List side", "Which edge the list hugs", "Right", "Left", "Right"));
    private final NumberSetting spacing = add(new NumberSetting("Line spacing", "Pixels between list entries", 12, 10, 18, 1));
    private final ColorSetting listColor = add(new ColorSetting("List colour", "Text colour of the module list", 0xFFECECEC));
    private final BooleanSetting toasts = add(new BooleanSetting("Notifications", "Toasts when modules toggle", true));

    public OverlayModule() {
        super("Overlay", "Watermark, module list and notifications", Category.MISC);
        side.visibleWhen(list::on);
        spacing.visibleWhen(list::on);
        listColor.visibleWhen(list::on);
        label.visibleWhen(watermark::on);
        setEnabled(true, false);
    }

    @Override
    public void onHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        Draw.alpha = 1f;
        int accent = Theme.accent();

        if (watermark.on()) {
            String text = label.get().isEmpty() ? "IMBRACE" : label.get();
            int w = tr.getWidth(text) + 16;
            Draw.round(ctx, 6, 6, w, 16, 5, Theme.TILE);
            Draw.outline(ctx, 6, 6, w, 16, 5, Theme.RIM);
            Draw.round(ctx, 6 + 5, 6 + 13, w - 10, 1, 0, Draw.withAlpha(accent, 0.8));
            Draw.bold(ctx, tr, text, 14, 11, Theme.TEXT);
        }

        if (list.on()) {
            List<Module> on = new ArrayList<>();
            for (Module m : ModuleManager.all()) if (m.enabled() && m != this && !m.alwaysOn()) on.add(m);
            on.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());
            int y = 6, step = spacing.intValue();
            boolean right = side.is("Right");
            int sw = mc.getWindow().getScaledWidth();
            for (Module m : on) {
                int w = tr.getWidth(m.name) + 10;
                int x = right ? sw - 6 - w : 6;
                int yy = (!right && watermark.on()) ? y + 22 : y;
                Draw.round(ctx, x, yy, w, step - 1, 3, Theme.TILE);
                Draw.rect(ctx, right ? x + w - 2 : x, yy + 1, 2, step - 3, accent);
                Draw.text(ctx, tr, m.name, x + 5, yy + (step - 9) / 2, listColor.argb() | 0xFF000000);
                y += step;
            }
        }

        if (toasts.on()) {
            int sw = mc.getWindow().getScaledWidth();
            int y = mc.getWindow().getScaledHeight() - 44;
            long now = System.currentTimeMillis();
            for (Notifications.Toast t : Notifications.active()) {
                double age = (now - t.createdMs()) / (double) Notifications.LIFETIME_MS;
                double in = Math.min(1, age / 0.12), out = Math.min(1, (1 - age) / 0.15);
                double a = Math.max(0, Math.min(in, out));
                int w = tr.getWidth(t.text()) + 22;
                int x = sw - 8 - w + (int) Math.round((1 - a) * 18);
                Draw.alpha = (float) a;
                Draw.round(ctx, x, y, w, 20, 6, Theme.TILE_HOVER);
                Draw.outline(ctx, x, y, w, 20, 6, Theme.RIM);
                Draw.round(ctx, x + 6, y + 6, 3, 8, 1, accent);
                Draw.text(ctx, tr, t.text(), x + 14, y + 6, Theme.TEXT);
                y -= 24;
            }
            Draw.alpha = 1f;
        }
    }
}

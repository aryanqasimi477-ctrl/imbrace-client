package dev.imbrace.modules;

import dev.imbrace.core.Category;
import dev.imbrace.core.Module;
import dev.imbrace.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side night vision. Removed again when the module is switched off. */
public final class FullbrightModule extends Module {
    private final BooleanSetting icon = add(new BooleanSetting("Show effect icon", "Show the potion icon in the HUD", false));

    public FullbrightModule() {
        super("Fullbright", "See clearly in the dark", Category.VISUALS);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, icon.on()));
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
}

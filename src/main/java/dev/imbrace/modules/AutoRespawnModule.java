package dev.imbrace.modules;

import dev.imbrace.core.Category;
import dev.imbrace.core.Module;
import dev.imbrace.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public final class AutoRespawnModule extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Ticks to wait before respawning", 10, 0, 40, 1));
    private int waited;

    public AutoRespawnModule() {
        super("AutoRespawn", "Respawns automatically after dying", Category.PLAYER);
    }

    @Override public void onEnable() { waited = 0; }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player != null && mc.currentScreen instanceof DeathScreen) {
            if (++waited >= delay.intValue()) {
                mc.player.requestRespawn();
                waited = 0;
            }
        } else {
            waited = 0;
        }
    }
}

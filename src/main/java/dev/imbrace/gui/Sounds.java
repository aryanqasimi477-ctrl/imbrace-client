package dev.imbrace.gui;

import dev.imbrace.modules.InterfaceModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class Sounds {
    private Sounds() {}

    public static void click(float pitch) {
        if (!InterfaceModule.sounds()) return;
        try {
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.35f));
        } catch (RuntimeException ignored) {
            // UI sounds are cosmetic
        }
    }
}

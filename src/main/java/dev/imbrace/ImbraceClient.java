package dev.imbrace;

import dev.imbrace.core.Config;
import dev.imbrace.core.ModuleManager;
import dev.imbrace.gui.ClickGuiScreen;
import dev.imbrace.modules.InterfaceModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ImbraceClient implements ClientModInitializer {
    public static final String ID = "imbrace";
    private boolean openKeyWasDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.registerAll();
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(ID, "overlay"),
                (ctx, tickCounter) -> ModuleManager.hud(ctx, tickCounter));
    }

    private void tick(MinecraftClient mc) {
        boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), InterfaceModule.openKey()) == GLFW.GLFW_PRESS;
        if (down && !openKeyWasDown && mc.currentScreen == null && mc.player != null) {
            mc.setScreen(new ClickGuiScreen());
        }
        openKeyWasDown = down;
        ModuleManager.tick(mc);
    }
}

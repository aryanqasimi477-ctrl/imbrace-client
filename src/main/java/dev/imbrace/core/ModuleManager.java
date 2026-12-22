package dev.imbrace.core;

import dev.imbrace.modules.AutoRespawnModule;
import dev.imbrace.modules.FullbrightModule;
import dev.imbrace.modules.InterfaceModule;
import dev.imbrace.modules.OverlayModule;
import dev.imbrace.modules.SprintModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final Map<Module, Boolean> KEY_DOWN = new HashMap<>();

    private ModuleManager() {}

    /** Single place to register modules. Add new ones here. */
    public static void registerAll() {
        MODULES.clear();
        register(new InterfaceModule());
        register(new OverlayModule());
        register(new SprintModule());
        register(new FullbrightModule());
        register(new AutoRespawnModule());
    }

    private static void register(Module m) { MODULES.add(m); }

    public static List<Module> all() { return MODULES; }

    public static List<Module> inCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }

    public static List<Module> search(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) {
            if (m.name.toLowerCase(Locale.ROOT).contains(q) || m.description.toLowerCase(Locale.ROOT).contains(q)) out.add(m);
        }
        return out;
    }

    public static Module byName(String name) {
        for (Module m : MODULES) if (m.name.equalsIgnoreCase(name)) return m;
        return null;
    }

    public static void tick(MinecraftClient mc) {
        // hotkeys: edge-detected, only while no screen is open
        long window = mc.getWindow().getHandle();
        for (Module m : MODULES) {
            if (!m.bind.bound()) continue;
            boolean down = GLFW.glfwGetKey(window, m.bind.key()) == GLFW.GLFW_PRESS;
            boolean was = KEY_DOWN.getOrDefault(m, false);
            KEY_DOWN.put(m, down);
            if (down && !was && mc.currentScreen == null) m.toggle();
        }
        if (mc.player == null) return;
        for (Module m : MODULES) if (m.enabled()) m.onTick(mc);
    }

    public static void hud(DrawContext ctx, RenderTickCounter tickCounter) {
        for (Module m : MODULES) if (m.enabled()) m.onHud(ctx, tickCounter);
    }
}

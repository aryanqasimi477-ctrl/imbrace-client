package dev.imbrace.core;

import dev.imbrace.setting.KeybindSetting;
import dev.imbrace.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for every feature. To add a module: extend this, declare settings with {@link #add},
 * override the hooks you need, and register it in {@link ModuleManager#registerAll()}.
 * The ClickGUI, right-click settings panel, keybind handling and config persistence all work automatically.
 */
public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    /** Toggle hotkey, shown at the top of the settings panel. */
    public final KeybindSetting bind = new KeybindSetting("Keybind", "Key that toggles this module", -1);

    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S setting) { settings.add(setting); return setting; }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }

    public boolean enabled() { return enabled; }
    /** Modules that cannot be switched off (e.g. the interface itself). */
    public boolean alwaysOn() { return false; }

    public void toggle() { setEnabled(!enabled, true); }

    public void setEnabled(boolean value, boolean notify) {
        if (alwaysOn()) value = true;
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
        if (notify) Notifications.push(name + (value ? " enabled" : " disabled"));
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
    public void onHud(DrawContext ctx, RenderTickCounter tickCounter) {}
}

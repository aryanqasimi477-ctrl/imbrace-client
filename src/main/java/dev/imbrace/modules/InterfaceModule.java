package dev.imbrace.modules;

import dev.imbrace.core.Category;
import dev.imbrace.core.Module;
import dev.imbrace.setting.BooleanSetting;
import dev.imbrace.setting.ColorSetting;
import dev.imbrace.setting.KeybindSetting;
import dev.imbrace.setting.ModeSetting;
import dev.imbrace.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/** Settings for the ClickGUI itself. Always on; right-click it in the Visuals tab. */
public final class InterfaceModule extends Module {
    private static InterfaceModule instance;

    private final ColorSetting accent = add(new ColorSetting("Accent", "Highlight colour used across the interface", 0xFFF0C986));
    private final ModeSetting material = add(new ModeSetting("Material", "Window surface style", "Glass", "Glass", "Solid"));
    private final NumberSetting opacity = add(new NumberSetting("Window opacity", "Glass window transparency", 0.90, 0.40, 1.00, 0.05));
    private final BooleanSetting dim = add(new BooleanSetting("Dim backdrop", "Darken the game behind the window", true));
    private final BooleanSetting animations = add(new BooleanSetting("Animations", "Open/close, hover and toggle motion", true));
    private final BooleanSetting sounds = add(new BooleanSetting("Sounds", "Interface click sounds", true));
    private final KeybindSetting openKey = add(new KeybindSetting("Open key", "Key that opens the ClickGUI", GLFW.GLFW_KEY_RIGHT_SHIFT));

    public InterfaceModule() {
        super("Interface", "ClickGUI appearance and behaviour", Category.VISUALS);
        instance = this;
        opacity.visibleWhen(() -> material.is("Glass"));
        setEnabled(true, false);
    }

    @Override public boolean alwaysOn() { return true; }

    public static int accent() { return instance == null ? 0xFFF0C986 : instance.accent.argb() | 0xFF000000; }
    public static boolean solid() { return instance != null && instance.material.is("Solid"); }
    public static double opacity() { return instance == null ? 0.90 : instance.opacity.num(); }
    public static boolean dim() { return instance == null || instance.dim.on(); }
    public static boolean animations() { return instance == null || instance.animations.on(); }
    public static boolean sounds() { return instance == null || instance.sounds.on(); }
    public static int openKey() { return instance == null ? GLFW.GLFW_KEY_RIGHT_SHIFT : instance.openKey.key(); }
}

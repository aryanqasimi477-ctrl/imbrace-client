package dev.imbrace.modules;

import dev.imbrace.core.Category;
import dev.imbrace.core.Module;
import dev.imbrace.setting.BooleanSetting;
import dev.imbrace.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public final class SprintModule extends Module {
    private final BooleanSetting forwardOnly = add(new BooleanSetting("Forward only", "Only sprint while holding forward", true));
    private final NumberSetting hunger = add(new NumberSetting("Min hunger", "Stop sprinting below this food level", 7, 0, 20, 1));

    public SprintModule() {
        super("Sprint", "Keeps you sprinting while you move", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null || p.isSneaking()) return;
        boolean moving = forwardOnly.on() ? mc.options.forwardKey.isPressed()
                : (mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed());
        if (moving && p.getHungerManager().getFoodLevel() >= hunger.intValue() && !p.horizontalCollision) {
            p.setSprinting(true);
        }
    }
}

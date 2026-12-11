package cn.trystage.stats.fabric1201;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** 开关面板的快捷键（Fabric）：注册 + 每 tick 取一次按键。 */
final class OverlayKeybind {

    private static final KeyBinding TOGGLE = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.trystagestats.toggle_overlay",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            "key.categories.trystagestats"));

    private OverlayKeybind() {
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE.wasPressed()) {
                FabricCommands.toggleOverlay();
            }
        });
    }
}

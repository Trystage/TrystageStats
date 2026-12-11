package cn.trystage.stats.forge1211;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 面板开关快捷键（1.21.11）。{@link KeyMapping} 这一代要求 {@code KeyMapping.Category}，
 * tick 事件也不再带 {@code Phase}，改订阅 {@code ClientTickEvent.Post}。
 */
final class OverlayKeybind {

    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(TrystageStatsMod.MODID, "keys"));

    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.trystagestats.toggle_overlay",
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    private OverlayKeybind() {
    }

    static void install() {
        RegisterKeyMappingsEvent.BUS.addListener(event -> event.register(TOGGLE));
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
            if (Minecraft.getInstance().level == null) {
                return;
            }
            while (TOGGLE.consumeClick()) {
                StatsCommands.toggleOverlay();
            }
        });
    }
}

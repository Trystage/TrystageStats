package cn.trystage.stats.forge1201;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

final class OverlayKeybind {
    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.trystagestats.toggle_overlay",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            "key.categories.trystagestats");

    @SuppressWarnings("removal")
    static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(OverlayKeybind::registerKey);
        MinecraftForge.EVENT_BUS.register(OverlayKeybind.class);
    }

    @SuppressWarnings("removal")
    private static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && net.minecraft.client.Minecraft.getInstance().level != null) {
            while (TOGGLE.consumeClick()) {
                StatsCommands.toggleOverlay();
            }
        }
    }
}

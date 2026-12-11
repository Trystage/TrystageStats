package cn.trystage.stats.forge1710;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

import java.io.File;

/** 1.8.9  */
@Mod(modid = "trystagestats", name = "TrystageStats", version = "1.0.0",
        acceptableRemoteVersions = "*")
public final class TrystageStatsMod {

    private static final KeyBinding OVERLAY_KEY = new KeyBinding("", Keyboard.KEY_O, "TrystageStats");
    private static final KeyBinding MOVE_KEY = new KeyBinding("", Keyboard.KEY_M, "TrystageStats");
    private static final KeyBinding LEVEL_HEAD_KEY = new KeyBinding("", Keyboard.KEY_L, "TrystageStats");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File file = new File(event.getModConfigurationDirectory(), "trystagestats.cfg");
        StatsConfig.load(file);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new HudOverlay());
        MinecraftForge.EVENT_BUS.register(new LevelHead());
        MinecraftForge.EVENT_BUS.register(new ChatBridge());
        FMLCommonHandler.instance().bus().register(new KeyTicker());
        ClientRegistry.registerKeyBinding(OVERLAY_KEY);
        ClientRegistry.registerKeyBinding(MOVE_KEY);
        ClientRegistry.registerKeyBinding(LEVEL_HEAD_KEY);
        StatsCommands.register();
    }

    /** 1.8.9  */
    private static final class KeyTicker {
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            ForgeStatsPlatform.drainMainQueue();
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer == null) {
                return;
            }
            if (OVERLAY_KEY.isPressed()) {
                net.minecraft.client.settings.KeyBinding.setKeyBindState(OVERLAY_KEY.getKeyCode(), false);
                mc.thePlayer.sendChatMessage("/overlay");
            }
            if (MOVE_KEY.isPressed()) {
                net.minecraft.client.settings.KeyBinding.setKeyBindState(MOVE_KEY.getKeyCode(), false);
                mc.thePlayer.sendChatMessage("/moveui");
            }
            if (LEVEL_HEAD_KEY.isPressed()) {
                net.minecraft.client.settings.KeyBinding.setKeyBindState(LEVEL_HEAD_KEY.getKeyCode(), false);
                mc.thePlayer.sendChatMessage("/levelhead");
            }
        }
    }
}

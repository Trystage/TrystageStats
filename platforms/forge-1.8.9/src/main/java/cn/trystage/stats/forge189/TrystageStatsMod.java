package cn.trystage.stats.forge189;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

import java.io.File;

/** 1.8.9 入口：装载配置、注册事件与客户端命令。 */
@Mod(modid = "trystagestats", name = "TrystageStats", version = "1.0.0",
        clientSideOnly = true, acceptableRemoteVersions = "*")
public final class TrystageStatsMod {

    private static final KeyBinding OVERLAY_KEY = new KeyBinding("切换战绩面板", Keyboard.KEY_O, "TrystageStats");
    private static final KeyBinding MOVE_KEY = new KeyBinding("移动面板", Keyboard.KEY_M, "TrystageStats");
    private static final KeyBinding LEVEL_HEAD_KEY = new KeyBinding("切换头顶战绩", Keyboard.KEY_L, "TrystageStats");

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

    /** 快捷键：1.8.9 没有命令绑定，直接模拟发指令（客户端命令会被本地拦截）。 */
    private static final class KeyTicker {
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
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

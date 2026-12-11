package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

/**
 * 1.7.10 入口：没有 mods.toml 配置系统那么细，配置走 {@code config/trystagestats.cfg}（Forge Configuration）。
 * 事件注册分两处：客户端 tick 在 FML 总线，渲染/聊天在 MinecraftForge 总线。
 */
@Mod(modid = TrystageStatsMod.MODID, name = "TrystageStats", version = "${version}", clientSideOnly = true,
        acceptableRemoteVersions = "*")
public class TrystageStatsMod {

    public static final String MODID = "trystagestats";

    public static CoreSettings settings = new CoreSettings();
    public static StatsCache cache;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        StatsConfig.load();
        cache = new StatsCache(new StatsApi(settings, new JdkHttpTransport(), ForgePlatform.INSTANCE),
                ForgePlatform.INSTANCE, settings);

        MinecraftForge.EVENT_BUS.register(new HudOverlay());
        MinecraftForge.EVENT_BUS.register(new LevelHead());
        MinecraftForge.EVENT_BUS.register(new ChatCapture());
        FMLCommonHandler.instance().bus().register(new OnlinePlayers());

        org.apache.logging.log4j.LogManager.getLogger(MODID).info("trystagestats initialized for 1.7.10");
    }
}

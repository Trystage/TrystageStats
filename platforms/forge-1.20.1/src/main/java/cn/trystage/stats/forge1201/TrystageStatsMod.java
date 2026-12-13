package cn.trystage.stats.forge1201;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * 模组入口。这个模块同时是给开发者看的参考实现：
 * core 负责取数/排版，这里只做三件事——注册配置、把游戏事件转给 core、把 core 的文本画到屏幕上。
 *
 * <p>客户端命令都挂在 Forge 总线：{@code /overlay}、{@code /moveui x y}、{@code /tvs key <key>}、{@code /tvs status}。
 */
@Mod(TrystageStatsMod.MODID)
public final class TrystageStatsMod {

    public static final String MODID = "trystagestats";
    static final Logger LOG = LogUtils.getLogger();

    // 1.20.1 里 ModLoadingContext.get() / FMLJavaModLoadingContext.get() 已标 deprecated-for-removal，
    // 但非弃用的构造器注入只解决一半（registerConfig 与 mod bus 分属两个上下文），
    // 混着写更乱，这里沿用静态入口，1.21+ 的模块再切全构造器注入。
    @SuppressWarnings("removal")
    public TrystageStatsMod() {
        cn.trystage.stats.core.i18n.Localizers.set(new MinecraftLocalizer());
        ClientRuntime.SETTINGS.apiKey = cn.trystage.stats.core.KeyStore.normalize(ClientRuntime.SETTINGS.apiKey);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, StatsConfig.SPEC);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(StatsConfig::onConfigEvent);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new HudOverlay());
            MinecraftForge.EVENT_BUS.register(new HudMover());
            MinecraftForge.EVENT_BUS.register(new LevelHead());
            MinecraftForge.EVENT_BUS.register(new StatsCommands());
            MinecraftForge.EVENT_BUS.register(new WhoTracker());
            MinecraftForge.EVENT_BUS.register(new ChatKeyCapture());
            OverlayKeybind.register();
            LOG.info("trystagestats 客户端已加载，命令：/overlay、/moveui、/tvs key <key>、/tvs status");
        }
    }
}

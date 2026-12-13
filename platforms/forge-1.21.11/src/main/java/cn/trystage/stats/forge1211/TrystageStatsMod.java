package cn.trystage.stats.forge1211;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * 模组入口（1.21.11 / Forge 61）。
 *
 * <p>这一代事件类各自带 {@code BUS}，统一在构造里 {@code BUS.addListener(...)} 订阅，
 * 不再需要 BusGroup + 注解扫描；core 一行没动。
 */
@Mod(TrystageStatsMod.MODID)
public final class TrystageStatsMod {

    public static final String MODID = "trystagestats";
    static final Logger LOG = LogUtils.getLogger();

    public TrystageStatsMod() {
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        container.addConfig(new ModConfig(ModConfig.Type.CLIENT, StatsConfig.SPEC, container));

        BusGroup bus = FMLJavaModLoadingContext.get().getModBusGroup();
        ModConfigEvent.Loading.getBus(bus).addListener(StatsConfig::onConfigEvent);
        ModConfigEvent.Reloading.getBus(bus).addListener(StatsConfig::onConfigEvent);

        WhoTracker.install();
        StatsCommands.install();
        ChatKeyCapture.install();
        OverlayKeybind.install();
        HudOverlay.install();
        HudMover.install();
        LevelHead.install();

        LOG.info("[trystagestats] loaded on {}", ModLoadingContext.get().getActiveNamespace());
    }
}

package cn.trystage.stats.forge1211;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.lang.invoke.MethodHandles;

/**
 * 模组入口（1.21.11 / Forge 61）。
 *
 * <p>这一代换掉了老的静态事件总线：事件类各自持有 {@code BUS}，订阅要走
 * {@link BusGroup#register(MethodHandles.Lookup, Object)}，注解也搬到了
 * {@code net.minecraftforge.eventbus.api.listener.SubscribeEvent}。
 * 参考实现里只保留这一处平台差异，core 一行没动。
 */
@Mod(TrystageStatsMod.MODID)
public final class TrystageStatsMod {

    public static final String MODID = "trystagestats";
    static final Logger LOG = LogUtils.getLogger();

    public TrystageStatsMod(ModContainer container) {
        container.addConfig(new ModConfig(ModConfig.Type.CLIENT, StatsConfig.SPEC, container));

        // 1.21.11 里没有 Mod.EventBusSubscriber，也没有 getModEventBus()，
        // 统一从 ModBusGroup 拿一条总线，把实例注册进去（注解仍写在方法上）。
        BusGroup bus = FMLJavaModLoadingContext.get().getModBusGroup();
        bus.register(MethodHandles.lookup(), new HudOverlay());
        bus.register(MethodHandles.lookup(), new LevelHead());
        bus.register(MethodHandles.lookup(), new OnlinePlayers());

        LOG.info("[trystagestats] loaded on {}", ModLoadingContext.get().getActiveNamespace());
    }
}

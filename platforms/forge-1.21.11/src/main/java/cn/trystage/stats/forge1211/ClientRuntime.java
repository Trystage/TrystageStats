package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;

/**
 * 平台无关对象的装配点：配置对象 → api → 缓存。
 * 配置项由 {@link StatsConfig} 在加载/重载时写进同一个 {@link #SETTINGS} 实例，
 * 所以 HUD 与 LevelHead 永远读到最新值，不需要各自持有副本。
 */
final class ClientRuntime {

    static final CoreSettings SETTINGS = new CoreSettings();
    static final StatsCache CACHE = new StatsCache(
            new StatsApi(SETTINGS, new JdkHttpTransport(), ForgePlatform.INSTANCE),
            ForgePlatform.INSTANCE,
            SETTINGS);

    private ClientRuntime() {
    }
}

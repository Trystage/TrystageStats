package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;

/** core 对象的装配点，与 Forge 模块保持一致的命名，方便对照阅读。 */
final class ClientRuntime {

    static final CoreSettings SETTINGS = new CoreSettings();
    static final StatsCache CACHE = new StatsCache(
            new StatsApi(SETTINGS, new JdkHttpTransport(), FabricPlatform.INSTANCE),
            FabricPlatform.INSTANCE,
            SETTINGS);

    private ClientRuntime() {
    }
}

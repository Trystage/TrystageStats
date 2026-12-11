package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;

/** core 对象装配点，命名与 forge-1.21.11 模块对齐。 */
final class ClientRuntime {

    static final CoreSettings SETTINGS = new CoreSettings();
    static final StatsCache CACHE = new StatsCache(
            new StatsApi(SETTINGS, new JdkHttpTransport(), FabricPlatform.INSTANCE),
            FabricPlatform.INSTANCE,
            SETTINGS);

    private ClientRuntime() {
    }
}

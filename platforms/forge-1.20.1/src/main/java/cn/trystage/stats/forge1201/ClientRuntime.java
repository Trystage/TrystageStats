package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;
import cn.trystage.stats.core.lobby.ChatKeys;
import cn.trystage.stats.core.lobby.LobbySession;
import net.minecraft.client.Minecraft;

/**
 * 平台无关对象的装配点：配置对象 → api → 缓存 → 名单 → key 抓取。
 * 配置项由 {@link StatsConfig} 在加载/重载时写进同一个 {@link #SETTINGS} 实例，
 * 所以 HUD 与 LevelHead 永远读到最新值，不需要各自持有副本。
 */
final class ClientRuntime {

    static final CoreSettings SETTINGS = new CoreSettings();
    static final StatsCache CACHE = new StatsCache(
            new StatsApi(SETTINGS, new JdkHttpTransport(), ForgePlatform.INSTANCE),
            ForgePlatform.INSTANCE,
            SETTINGS);

    /** 名单维护（进服 / 换世界问一次 /who，之后靠聊天消息增补）。 */
    static final LobbySession SESSION = new LobbySession(CACHE, ClientRuntime::sendWho);

    /** 聊天抓 key：规则在 core，落盘走 {@link StatsConfig}。 */
    static final KeyStore KEYS = new KeyStore(SETTINGS.apiKey);
    static final ChatKeys CHAT_KEYS = new ChatKeys(KEYS, StatsConfig::setApiKey);

    static {
        // 抓到新 key：旧结果全作废，名单里的人重查
        CHAT_KEYS.setAfterCapture(key -> {
            CACHE.clear();
            SESSION.refreshAll();
        });
    }

    private ClientRuntime() {
    }

    private static void sendWho() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            return;
        }
        mc.getConnection().sendCommand("who");
    }
}

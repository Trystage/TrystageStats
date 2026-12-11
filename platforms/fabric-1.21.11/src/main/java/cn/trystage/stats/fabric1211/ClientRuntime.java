package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;
import cn.trystage.stats.core.lobby.ChatKeys;
import cn.trystage.stats.core.lobby.LobbySession;
import net.minecraft.client.Minecraft;

/** core 对象装配点，命名与 forge-1.21.11 模块对齐。 */
final class ClientRuntime {

    static final CoreSettings SETTINGS = new CoreSettings();
    static final StatsCache CACHE = new StatsCache(
            new StatsApi(SETTINGS, new JdkHttpTransport(), FabricPlatform.INSTANCE),
            FabricPlatform.INSTANCE,
            SETTINGS);

    static final LobbySession SESSION = new LobbySession(CACHE, ClientRuntime::sendWho);

    static final KeyStore KEYS = new KeyStore(SETTINGS.apiKey);
    static final ChatKeys CHAT_KEYS = new ChatKeys(KEYS, FabricConfig::setApiKey);

    static {
        CHAT_KEYS.setAfterCapture(key -> {
            CACHE.clear();
            SESSION.refreshAll();
        });
    }

    private ClientRuntime() {
    }

    private static void sendWho() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null) {
            return;
        }
        mc.getConnection().sendCommand("who");
    }
}

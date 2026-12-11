package cn.trystage.stats.forge189;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;
import cn.trystage.stats.core.lobby.ChatKeys;
import cn.trystage.stats.core.lobby.LobbySession;
import net.minecraft.client.Minecraft;

/**
 * core 对象装配点。逻辑和 fabric/forge 高版本的 ClientRuntime 一致，只是这边 1.8.9 的 API 名字不同。
 */
final class ClientRuntime {

    static CoreSettings settings;
    static StatsCache cache;
    static LobbySession session;
    static KeyStore keys;
    static ChatKeys chatKeys;

    private ClientRuntime() {
    }

    static void init(CoreSettings s) {
        settings = s;
        cache = new StatsCache(new StatsApi(s, new JdkHttpTransport(), ForgeStatsPlatform.INSTANCE),
                ForgeStatsPlatform.INSTANCE, s);
        session = new LobbySession(cache, ClientRuntime::sendWho);
        keys = new KeyStore(s.apiKey);
        chatKeys = new ChatKeys(keys, StatsConfig::setApiKey);
        chatKeys.setAfterCapture(key -> {
            cache.clear();
            session.refreshAll();
        });
    }

    static void sendWho() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.sendChatMessage("/who");
        }
    }
}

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
        // 重载时别把已经抓到的 key 弄丢
        if (settings != null && s != null
                && (s.apiKey == null || s.apiKey.trim().isEmpty())
                && settings.apiKey != null && !settings.apiKey.trim().isEmpty()) {
            s.apiKey = settings.apiKey;
        }
        settings = s;
        StatsApi api = new StatsApi(s, new JdkHttpTransport(), ForgeStatsPlatform.INSTANCE);
        api.useLiveSettings(() -> ClientRuntime.settings);
        cache = new StatsCache(api, ForgeStatsPlatform.INSTANCE, s);
        session = new LobbySession(cache, ClientRuntime::sendWho);
        keys = new KeyStore(s.apiKey);
        chatKeys = new ChatKeys(keys, StatsConfig::setApiKey);
        chatKeys.setAfterCapture(key -> {
            cache.clear();
            session.refreshAll();
        });
    }

    /**
     * 直接发聊天包，绕开本地命令层。
     *
     * <p>走 {@code player.sendChatMessage("/who")} 会先进 Forge 的 {@code ClientCommandHandler}：
     * 我们注册的本地命令（/overlay、/levelhead、/tvs…）会在那儿被拦，万一将来重名或写错，
     * /who 就根本出不了门。直接进发包队列最稳，服务端收到的东西和玩家手打完全一样。
     */

    static void sendWho() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.getNetHandler() != null) {

            mc.getNetHandler().addToSendQueue(new net.minecraft.network.play.client.C01PacketChatMessage("/who"));
        }
    }
}

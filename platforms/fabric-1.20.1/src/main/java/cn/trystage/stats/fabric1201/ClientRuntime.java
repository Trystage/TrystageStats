package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;
import cn.trystage.stats.core.lobby.ChatKeys;
import cn.trystage.stats.core.lobby.LobbySession;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;

/** core 对象的装配点，与 Forge 模块保持一致的命名，方便对照阅读。 */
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
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) {
            return;
        }
        // 走 vanilla 的 sendCommand：fabric-command-api-v2 只 hook sendChatCommand，
        // 没注册客户端指令时 activeDispatcher 为 null，ON_LOGIN 阶段会直接 NPE
        mc.getNetworkHandler().sendCommand("who");
    }
}

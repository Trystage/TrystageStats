package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.KeyStore;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/**
 * 聊天抓 key：玩家在服务器里执行 {@code /api new} 拿到 key 时，本地截获并落盘，
 * 省掉手抄。判定逻辑在 {@link KeyStore#acceptChatLine(String)}，这里只做事件转发。
 */
final class ChatCapture {

    private static final KeyStore KEYS = new KeyStore("");

    static void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) ->
                accept(message.getString()));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, timestamp) ->
                accept(message.getString()));
    }

    private static void accept(String line) {
        if (line == null) {
            return;
        }
        if (KEYS.acceptChatLine(line)) {
            ClientRuntime.SETTINGS.apiKey = KEYS.get();
            TrystageStatsFabric.LOG("captured api key from chat");
        }
    }
}

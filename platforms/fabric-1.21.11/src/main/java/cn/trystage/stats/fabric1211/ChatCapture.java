package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.KeyStore;

/**
 * 聊天抓 key：玩家在服务器里执行 {@code /api new} 拿到 key 时本地截获并落盘。
 * 判定逻辑在 {@link KeyStore#acceptChatLine(String)}，这里只做转发；
 * 入口由 {@code ChatComponentMixin} 挂在 {@code ChatComponent#addMessage} 上。
 */
public final class ChatCapture {

    private static final KeyStore KEYS = new KeyStore("");

    private ChatCapture() {
    }

    public static void accept(String line) {
        if (line == null) {
            return;
        }
        if (KEYS.acceptChatLine(line)) {
            ClientRuntime.SETTINGS.apiKey = KEYS.get();
            System.out.println("[trystagestats] captured api key from chat");
        }
    }
}

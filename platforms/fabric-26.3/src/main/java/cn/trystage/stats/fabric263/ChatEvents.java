package cn.trystage.stats.fabric263;

import net.minecraft.network.chat.Component;

/**
 * 聊天事件的收口点：系统消息（签名 null）走 who 解析，玩家聊天只做 key 抓取。
 */
public final class ChatEvents {

    private ChatEvents() {
    }

    /**
     * @param message 这一行
     * @param system  true = 系统消息（{@code MessageSignature} 为 null）
     */
    public static void onMessage(Component message, boolean system) {
        if (message == null) {
            return;
        }
        ClientRuntime.SESSION.onChatLine(message.getString(), system);
        ChatCapture.accept(message);
    }
}
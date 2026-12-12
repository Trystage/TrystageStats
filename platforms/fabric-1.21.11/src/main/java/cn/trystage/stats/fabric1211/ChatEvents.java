package cn.trystage.stats.fabric1211;

import net.minecraft.network.chat.Component;

/**
 * 聊天/连接事件的收口点。
 *
 * <p>1.21.11 模块不依赖 fabric-api，所以「收到聊天」由 {@code ChatComponentMixin}
 * 挂在 {@code ChatComponent#addMessage(Component, MessageSignature, GuiMessageTag)} 上，
 * 进/出大厅由 {@code PresenceParser} 看聊天行判断。
 */
public final class ChatEvents {

    private ChatEvents() {
    }

    /**
     * @param message 这一行
     * @param system  true = 系统消息（签名是 null，例如 {@code /who} 回显、进服提示）
     */
    public static void onMessage(Component message, boolean system) {
        if (message == null) {
            return;
        }
        ClientRuntime.SESSION.onChatLine(message.getString(), system);
        ChatCapture.accept(message);
    }
}

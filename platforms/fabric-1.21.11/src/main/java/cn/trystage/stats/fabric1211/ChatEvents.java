package cn.trystage.stats.fabric1211;

import net.minecraft.network.chat.Component;

/**
 * 聊天/连接事件的收口点。
 *
 * <p>1.21.11 模块不依赖 fabric-api，所以「收到聊天」由 {@code ChatComponentMixin}
 * 挂在 {@code ChatComponent#addMessage} 上，进/出大厅由 {@code PresenceWatcher} 看聊天行判断。
 */
public final class ChatEvents {

    private ChatEvents() {
    }

    public static void onMessage(Component message) {
        ClientRuntime.SESSION.onChatLine(message.getString(), false);
        ChatCapture.accept(message);
    }
}

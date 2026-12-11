package cn.trystage.stats.fabric1201;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;


/**
 * 名单与 join/leave：所有判定都在 core 的 {@code LobbySession}，这里只把 Fabric 的
 * 连接/聊天事件转进去。
 */
final class ChatEvents {

    private ChatEvents() {
    }

    static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientRuntime.SESSION.onLogin());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientRuntime.SESSION.onLogout());

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> onGameMessage(message));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, timestamp) ->
                onChatMessage(message));
    }

    private static void onLocalCommand(String command) {
        if (command == null || command.startsWith("tvs")) {
            return;
        }
        ClientRuntime.SESSION.onLocalChat("/" + command);
    }

    private static void onChatMessage(net.minecraft.text.Text message) {
        if (message == null) {
            return;
        }
        ClientRuntime.SESSION.onChatLine(message.getString(), false);
        ChatCapture.acceptText(message);
    }

    private static void onGameMessage(net.minecraft.text.Text message) {
        if (message == null) {
            return;
        }
        ClientRuntime.SESSION.onChatLine(message.getString(), true);
        ChatCapture.acceptText(message);
    }
}

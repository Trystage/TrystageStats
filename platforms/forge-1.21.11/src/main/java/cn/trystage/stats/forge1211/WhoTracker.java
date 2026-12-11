package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.lobby.LobbySession;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;

import java.util.List;

/**
 * 名单的事件桥（1.21.11 的总线写法）：事件类自带 {@code BUS}，直接订阅；
 * 判断逻辑全在 core 的 {@link LobbySession}，这里一条都没有。
 */
final class WhoTracker {

    static void install() {
        ClientPlayerNetworkEvent.LoggingIn.BUS.addListener(event -> ask());
        ClientPlayerNetworkEvent.Clone.BUS.addListener(event -> ask());
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> session().onLogout());
        ClientChatEvent.BUS.addListener((ClientChatEvent event) -> session().onLocalChat(event.getMessage()));
        ClientChatReceivedEvent.BUS.addListener((ClientChatReceivedEvent event) ->
                session().onChatLine(event.getMessage().getString(), event.isSystem()));
    }

    private static LobbySession session() {
        return ClientRuntime.SESSION;
    }

    private static void ask() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            return;
        }
        session().ask();
    }

    static void refreshAll() {
        session().refreshAll();
    }

    static List<String> current() {
        return session().names();
    }

    static boolean isListed(String name) {
        return session().isListed(name);
    }
}

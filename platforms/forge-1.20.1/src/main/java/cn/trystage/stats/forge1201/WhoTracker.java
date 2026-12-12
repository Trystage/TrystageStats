package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.lobby.LobbySession;
import cn.trystage.stats.core.lobby.ServerText;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/**
 * 名单的事件桥：把 Forge 事件转给 core 的 {@link LobbySession}，判断逻辑一条都不在这里。
 *
 * <p>只在进服（以及换世界）时发一次 {@code /who}；进服前没有玩家/连接就不发。
 */
final class WhoTracker {

    private static LobbySession session() {
        return ClientRuntime.SESSION;
    }

    @SubscribeEvent
    public void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        ask();
    }

    /** 副本重生/换维度会触发，换世界后名单要重新问一次。 */
    @SubscribeEvent
    public void onClone(ClientPlayerNetworkEvent.Clone event) {
        ask();
    }

    @SubscribeEvent
    public void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        session().onLogout();
    }

    /** 玩家自己敲 {@code /who}：开一个回显窗口，让单名结果也能被认出来。 */
    @SubscribeEvent
    public void onLocalChat(ClientChatEvent event) {
        session().onLocalChat(event.getMessage());
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        String raw = event.getMessage().getString();
        String friendly = ServerText.friendly(raw);
        if (friendly != null) {
            event.setMessage(Component.literal(friendly));
            return;
        }
        session().onChatLine(raw, event.isSystem());
    }

    /** 进服/换世界时问一次；玩家或连接还没就绪就不发。 */
    private static void ask() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            return;
        }
        session().ask();
    }

    /** key 刚设置好、或者玩家手动 /who 之后：名单里的人全部强制重查。 */
    static void refreshAll() {
        session().refreshAll();
    }

    /** 最近一次的名单，渲染线程只读。 */
    static List<String> current() {
        return session().names();
    }

    /** 这个名字在不在名单里。头顶渲染用它挡 NPC。 */
    static boolean isListed(String name) {
        return session().isListed(name);
    }
}

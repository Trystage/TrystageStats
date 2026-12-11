package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.ui.PresenceParser;
import cn.trystage.stats.core.ui.WhoParser;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 面板/头顶唯一的玩家名单来源。
 *
 * <p>只在进服（以及换世界）时发一次 {@code /who}，之后不再定时询问——定时问会让聊天栏隔几秒
 * 冒一串名字。名单靠两条路维护：
 * <ul>
 *   <li>玩家进出消息（{@link PresenceParser}）：有人进来就加一行并查一次，有人走了就删掉</li>
 *   <li>玩家自己敲 {@code /who} 的回显：解析后整表替换</li>
 * </ul>
 *
 * <p>为什么只认 {@code /who} 而不是读客户端实体列表：服务端插件的 NPC 在客户端也是
 * {@code Player} 实体，读实体必然混进来，大厅里十个 NPC 就是十次查战绩请求，接口额度当场被打空。
 */
final class WhoTracker {

    /** 发出 {@code /who} 后多久内到达的回显算自己的结果（用来认单名回显）。 */
    private static final long ECHO_WINDOW_MS = 3000L;

    /** 最近一次解析到的名字，渲染线程只读。 */
    private static volatile List<String> names = Collections.emptyList();

    private long askedAt;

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
        names = Collections.emptyList();
    }

    /** 玩家自己敲 {@code /who}：开一个回显窗口，让单名结果也能被认出来。 */
    @SubscribeEvent
    public void onLocalChat(ClientChatEvent event) {
        String msg = event.getMessage().trim();
        if (msg.equalsIgnoreCase("/who")) {
            askedAt = System.currentTimeMillis();
        }
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        String line = event.getMessage().getString();

        // 进出消息先认，且不按 chat type 过滤：有的服务端把它发成自定义类型，
        // 过滤了就收不到。误判靠"整行严格匹配"挡（行首名字 + 动词 + 行尾）。
        PresenceParser.Event presence = PresenceParser.parse(line);
        if (presence != null) {
            apply(presence);
            return;
        }

        if (!event.isSystem()) {
            return;
        }

        boolean echo = System.currentTimeMillis() - askedAt <= ECHO_WINDOW_MS;
        List<String> parsed = WhoParser.parse(line, echo);
        if (parsed.isEmpty()) {
            return;
        }
        names = parsed;
        for (String name : parsed) {
            ClientRuntime.CACHE.request(name);
        }
    }

    private void apply(PresenceParser.Event presence) {
        String name = presence.name;
        List<String> current = names;
        if (presence.kind == PresenceParser.Kind.LEAVE) {
            if (current.contains(name)) {
                List<String> next = new ArrayList<String>(current);
                next.remove(name);
                names = next;
            }
            return;
        }
        if (!current.contains(name)) {
            List<String> next = new ArrayList<String>(current.size() + 1);
            next.addAll(current);
            next.add(name);
            names = next;
        }
        ClientRuntime.CACHE.request(name);
    }

    /** 进服/换世界时问一次。 */
    private void ask() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            return;
        }
        askedAt = System.currentTimeMillis();
        mc.getConnection().sendCommand("who");
    }

    /** key 刚设置好、或者玩家手动 /who 之后：名单里的人全部强制重查，把之前的失败结果作废。 */
    static void refreshAll() {
        for (String name : names) {
            ClientRuntime.CACHE.request(name, true, null);
        }
    }

    /** 最近一次的名单，渲染线程只读。 */
    static List<String> current() {
        return names;
    }

    /** 这个名字在不在名单里。头顶渲染用它挡 NPC。 */
    static boolean isListed(String name) {
        return name != null && names.contains(name);
    }
}

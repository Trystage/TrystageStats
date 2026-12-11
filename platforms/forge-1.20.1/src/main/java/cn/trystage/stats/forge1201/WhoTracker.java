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
 *   <li>玩家进出消息（{@link PresenceParser}）：有人进来就加一行并查一次；有人走的消息忽略，
 *       名单只增不减（离开不删，避免 /who 结果被进出消息来回抖动）</li>
 *   <li>玩家自己敲 {@code /who} 的回显：解析后整表替换</li>
 * </ul>
 *
 * <p>为什么只认 {@code /who} 而不是读客户端实体列表：服务端插件的 NPC 在客户端也是
 * {@code Player} 实体，读实体必然混进来，大厅里十个 NPC 就是十次查战绩请求，接口额度当场被打空。
 */
final class WhoTracker {

    /** 发出 {@code /who} 后多久内到达的回显算自己的结果（用来认单名回显）。 */
    private static final long ECHO_WINDOW_MS = 3000L;

    /** 等回显时最多容忍几条不像名单的系统消息。 */
    private static final int WHO_BUDGET = 3;

    /** 最近一次解析到的名字，渲染线程只读。 */
    private static volatile List<String> names = Collections.emptyList();

    /** 刚发过 {@code /who}，在等回显：窗口内第一条"像名单"的系统消息就吃，吃完关掉。 */
    private volatile boolean waitingWho;

    /** 等回显时最多容忍几条不像名单的系统消息（"未知命令"、插件提示这类）。 */
    private int waitingBudget;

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
        waitingWho = false;
    }

    /** 玩家自己敲 {@code /who}：开一个回显窗口，让单名结果也能被认出来。 */
    @SubscribeEvent
    public void onLocalChat(ClientChatEvent event) {
        String msg = event.getMessage().trim();
        if (msg.equalsIgnoreCase("/who")) {
            askedAt = System.currentTimeMillis();
            waitingWho = true;
            waitingBudget = WHO_BUDGET;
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

        // 是不是我们刚发的那条 /who 的回显：窗口内只吃第一条解析得出来的系统消息，
        // 中间夹杂别的系统提示（"未知命令"、"已为你执行"）不影响，继续等名单；
        // 但预算内连着几条都不像名单，就认为这次 /who 没回显，关掉等待。
        boolean waiting = waitingWho;
        if (waiting && System.currentTimeMillis() - askedAt > ECHO_WINDOW_MS) {
            waitingWho = false;
            waiting = false;
        }
        List<String> parsed = WhoParser.parse(line, waiting);
        if (parsed.isEmpty()) {
            if (waiting && --waitingBudget <= 0) {
                waitingWho = false;
            }
            return;
        }
        waitingWho = false;
        names = parsed;
        for (String name : parsed) {
            ClientRuntime.CACHE.request(name);
        }
    }

    private void apply(PresenceParser.Event presence) {
        // 离开消息直接丢：名单只加不删，走了的人继续留在面板/头顶，直到下次 /who 整表替换
        if (presence.kind == PresenceParser.Kind.LEAVE) {
            return;
        }
        String name = presence.name;
        List<String> current = names;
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
        waitingWho = true;
        waitingBudget = WHO_BUDGET;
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

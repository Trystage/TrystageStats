package cn.trystage.stats.core.lobby;

import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.ui.PresenceParser;
import cn.trystage.stats.core.ui.WhoParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 面板/头顶唯一的玩家名单来源（与 MC 无关，平台只负责把事件转进来）。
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
public final class LobbySession {

    /** 发出 {@code /who} 后多久内到达的回显算自己的结果（用来认单名回显）。 */
    public static final long ECHO_WINDOW_MS = 3000L;

    /** 等回显时最多容忍几条不像名单的系统消息。 */
    public static final int WHO_BUDGET = 3;

    /** 发 /who 的方式由平台提供（Forge 走 connection.sendCommand）。 */
    public interface WhoSender {
        void sendWho();
    }

    private final StatsCache cache;
    private final WhoSender sender;

    /** 最近一次解析到的名字，渲染线程只读。 */
    private volatile List<String> names = Collections.emptyList();

    private boolean waitingWho;
    private int waitingBudget;
    private long askedAt;

    public LobbySession(StatsCache cache, WhoSender sender) {
        this.cache = cache;
        this.sender = sender;
    }

    public void onLogin() {
        ask();
    }

    /** 副本重生/换维度会触发，换世界后名单要重新问一次。 */
    public void onClone() {
        ask();
    }

    public void onLogout() {
        names = Collections.emptyList();
        waitingWho = false;
    }

    /** 玩家自己敲 {@code /who}：开一个回显窗口，让单名结果也能被认出来。 */
    public void onLocalChat(String message) {
        String msg = message == null ? "" : message.trim();
        if (msg.equalsIgnoreCase("/who")) {
            askedAt = System.currentTimeMillis();
            waitingWho = true;
            waitingBudget = WHO_BUDGET;
        }
    }

    /**
     * 一条聊天行（已去掉格式的纯文本）。
     *
     * @param system 该行是否被客户端标成 system 消息
     */
    public void onChatLine(String line, boolean system) {
        if (line == null || line.isEmpty()) {
            return;
        }
        // 进出消息先认，且不按 chat type 过滤：有的服务端把它发成自定义类型，
        // 过滤了就收不到。误判靠"整行严格匹配"挡（行首名字 + 动词 + 行尾）。
        PresenceParser.Event presence = PresenceParser.parse(line);
        if (presence != null) {
            apply(presence);
            return;
        }

        if (!system) {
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
            cache.request(name);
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
        cache.request(name);
    }

    /** 进服/换世界时问一次。 */
    public void ask() {
        askedAt = System.currentTimeMillis();
        waitingWho = true;
        waitingBudget = WHO_BUDGET;
        sender.sendWho();
    }

    /** key 刚设置好、或者玩家手动 /who 之后：名单里的人全部强制重查，把之前的失败结果作废。 */
    public void refreshAll() {
        for (String name : names) {
            cache.request(name, true, null);
        }
    }

    /** 最近一次的名单，渲染线程只读。 */
    public List<String> names() {
        return names;
    }

    /** 这个名字在不在名单里。头顶渲染用它挡 NPC。 */
    public boolean isListed(String name) {
        return name != null && names.contains(name);
    }
}

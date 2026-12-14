package cn.trystage.stats.core.ui;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 解析"玩家加入/离开"的系统消息，用来维护面板名单。
 *
 * <p>面板不再定时 {@code /who}（会刷屏），进服时问一次，之后靠这些消息增量维护：
 * 有人进来就加一行并查一次；离开的消息当前直接忽略（名单只增不减）。
 *
 * <p>容错顺序：去 {@code §}/{@code &} 颜色码 → 剥行首装饰 {@code >>>}、{@code »} → 剥称号前缀
 * {@code [MVP++]}、{@code 【管理】} → 剥引导词 {@code 玩家}/{@code 欢迎}/{@code Welcome} → 剥行尾
 * {@code <<<}、{@code «}。名字是 {@code [A-Za-z0-9_]{1,16}}。
 *
 * <p>动词不再写死地点：{@code 进入了大厅}、{@code 加入了游戏}、{@code 进入了生存大厅}、
 * {@code 加入服务器第3区} 都认——"了"后面跟的 1~10 个中文/数字/下划线/井号/#/短横线都当地点名。
 * 两个例外挡误判：地点不能以"吧吗呢啊哦呀啦嘛么"收尾（闲聊句），也不能以"我们/你们/他们/大家"
 * 开头（{@code 加入我们吧} 不是进服消息）。
 */
public final class PresenceParser {

    /** 加入还是离开。 */
    public enum Kind {
        JOIN,
        LEAVE
    }

    /** 解析结果：谁，发生了什么。 */
    public static final class Event {

        public final Kind kind;
        public final String name;

        Event(Kind kind, String name) {
            this.kind = kind;
            this.name = name;
        }
    }

    /** {@code §c} 和 {@code &c} 两种颜色码都算。 */
    private static final Pattern COLOR = Pattern.compile("[\\u00a7&][0-9a-fk-orA-FK-OR]");

    /** 行首的 {@code [VIP]}、{@code [+]}、{@code 【管理】} 之类前缀。 */
    private static final Pattern LEAD_TAG = Pattern.compile("^\\s*(?:\\[[^\\]\\n]{1,24}\\]|【[^】\\n]{1,24}】)\\s*");

    /** 行首的引导词：{@code 玩家 xxx}、{@code 欢迎 xxx}、{@code Welcome, xxx}。 */
    private static final Pattern LEAD_WORD =
            Pattern.compile("^\\s*(?:玩家|欢迎|Welcome)\\s*[:：,]?\\s*", Pattern.CASE_INSENSITIVE);

    /** 行首装饰：{@code >>>}、{@code »}、{@code ▶}、{@code —} 这类服务器加的边框。 */
    private static final Pattern EDGE_HEAD = Pattern.compile("^\\s*[>»▶→=*·|\\-–—]+\\s*");

    /** 行尾装饰：{@code <<<}、{@code «}、{@code ◀}。 */
    private static final Pattern EDGE_TAIL = Pattern.compile("\\s*[<«◀←=*·|\\-–—]+\\s*$");

    private static final String NAME = "([A-Za-z0-9_]{1,16})";

    /** 地点/区域名：1~10 个汉字/数字/下划线/#/短横线，别以语气词收尾，别以人称代词开头。 */
    private static final String PLACE =
            "(?!(?:我们|你们|他们|她们|它们|咱们|大家|了|已|已经))"
                    + "[\\u4e00-\\u9fa5A-Za-z0-9_#\\-]{1,10}"
                    + "(?<![吧吗呢啊哦呀啦嘛么])";

    /** 动词后的地点可有可无（{@code 进入} / {@code 进入了大厅} / {@code 进入了生存大厅}）。 */
    private static final String PLACE_OPT = "(?:" + PLACE + ")?";

    private static final String VERB_JOIN =
            "(?:joined(?: the (?:game|server|lobby))?|has joined(?: the (?:game|server|lobby))?"
                    + "|join|entered(?: the (?:game|server|lobby))?|logged (?:in|into)|connected"
                    + "|加入了?" + PLACE_OPT + "|进入了?" + PLACE_OPT + "|上线了?" + PLACE_OPT
                    + "|登录了?" + PLACE_OPT + ")";

    private static final String VERB_LEAVE =
            "(?:left(?: the (?:game|server|lobby))?|quit|disconnected|logged out|connection lost"
                    + "|离开了?" + PLACE_OPT + "|退出了?" + PLACE_OPT + "|下线了?" + PLACE_OPT + ")";

    /** 名字在前、动词在后；名字和动词之间允许"已/已经/第一次/首次/刚刚"这类副词。 */
    private static final String ADVERB = "(?:已|已经|第一次|首次|第1次|刚刚|刚|也|又|has )?";

    private static final Pattern JOIN = Pattern.compile(
            "^" + NAME + "\\s*" + ADVERB + "\\s*" + VERB_JOIN + "\\s*[.!！。~～]*$", Pattern.CASE_INSENSITIVE);

    private static final Pattern LEAVE = Pattern.compile(
            "^" + NAME + "\\s*" + ADVERB + "\\s*" + VERB_LEAVE + "\\s*[.!！。~～]*$", Pattern.CASE_INSENSITIVE);

    private PresenceParser() {
    }

    /**
     * 试解析一条消息。
     *
     * @param plainLine 聊天原文（可带颜色码、前缀、边框）
     * @return 解析结果；不是进出消息就返回 {@code null}
     */
    public static Event parse(String plainLine) {
        if (plainLine == null) {
            return null;
        }
        String line = COLOR.matcher(plainLine).replaceAll("").trim();
        if (line.isEmpty()) {
            return null;
        }
        String bare = stripLead(line);
        Matcher join = JOIN.matcher(bare);
        if (join.matches()) {
            return new Event(Kind.JOIN, join.group(1));
        }
        Matcher leave = LEAVE.matcher(bare);
        if (leave.matches()) {
            return new Event(Kind.LEAVE, leave.group(1));
        }
        return null;
    }

    /** 反复剥装饰：{@code >>> [MVP++] 玩家 xxx <<<} 这种叠写也能剥干净。 */
    private static String stripLead(String line) {
        String out = line;
        for (int i = 0; i < 4; i++) {
            String next = EDGE_HEAD.matcher(out).replaceFirst("");
            next = LEAD_TAG.matcher(next).replaceFirst("");
            next = LEAD_WORD.matcher(next).replaceFirst("");
            next = EDGE_TAIL.matcher(next).replaceFirst("");
            if (next.equals(out)) {
                return out;
            }
            out = next;
        }
        return out;
    }
}
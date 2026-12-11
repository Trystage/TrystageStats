package cn.trystage.stats.core.ui;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 解析"玩家加入/离开"的系统消息，用来维护面板名单。
 *
 * <p>面板不再定时 {@code /who}（会刷屏），进服时问一次，之后靠这些消息增量维护：
 * 有人进来就加一行并查一次，有人走了就删掉。
 *
 * <p>容错：先去掉 {@code §}/{@code &} 两种颜色码，再剥掉行首的 {@code [VIP]}、{@code [+]} 这类前缀，
 * 因为服务器经常把称号、颜色、前缀拼在同一行里，名字本身是 {@code [A-Za-z0-9_]{1,16}}。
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

    private static final String NAME = "([A-Za-z0-9_]{1,16})";

    /** 英文 / 中文的进服说法。 */
    private static final Pattern JOIN = Pattern.compile(
            "^" + NAME + "\\s*(?:joined the game|has joined the game|joined|join|entered the game|entered"
                    + "|logged in|connected|加入了?游戏|进入了?游戏|加入了?|进入了?|上线了?|登录了?)\\s*[.!！。]?$",
            Pattern.CASE_INSENSITIVE);

    /** 离开的说法。 */
    private static final Pattern LEAVE = Pattern.compile(
            "^" + NAME + "\\s*(?:left the game|left|quit|disconnected|logged out|connection lost"
                    + "|离开了?游戏|离开了?|退出了?游戏|退出了?|下线了?)\\s*[.!！。]?$",
            Pattern.CASE_INSENSITIVE);

    private PresenceParser() {
    }

    /**
     * 试解析一条消息。
     *
     * @param plainLine 聊天原文（可带颜色码、前缀）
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
        String bare = LEAD_TAG.matcher(line).replaceFirst("");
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
}

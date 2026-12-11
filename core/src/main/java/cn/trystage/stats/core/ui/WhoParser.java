package cn.trystage.stats.core.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 解析服务端 {@code /who} 的回显，得到"本世界真实玩家"名单。
 *
 * <p>为什么不用客户端实体列表：服务器插件放的 NPC（假人/菜单实体）在客户端是 {@code Player} 实体，
 * 但服务端世界里没有它，{@code level.players()} 会把它们一起带出来，查战绩全是空。{@code /who}
 * 是服务端按世界取的真实玩家，这一份才是准的。
 *
 * <p>回显样式（插件输出）：{@code §aSteve§e, §bAlex§e, §6Notch}，去掉颜色码后按逗号切。
 * 为了不误抓普通聊天，要求每一段都是合法的 MC 名字（1–16 位字母数字下划线）。
 */
public final class WhoParser {

    private static final Pattern COLOR = Pattern.compile("\\u00a7[0-9a-fk-orA-FK-OR]");
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

    private WhoParser() {
    }

    /**
     * 试着把一行聊天当成 {@code /who} 结果解析。
     *
     * @param plainLine 聊天原文（可带 {@code §} 颜色码）
     * @return 解析出的名字；不像玩家名单就返回空列表
     */
    public static List<String> parse(String plainLine) {
        return parse(plainLine, false);
    }

    /**
     * 同上，但可以选择接受"只有一个名字"的行。
     *
     * <p>世界里只有你一个人的时候，{@code /who} 只回一个名字、没有逗号；这种行和普通聊天
     * （"Steve 在吗"）长得太像，所以默认不认。调用方如果确定这一行就是刚发的 {@code /who}
     * 的回显（发出去几秒内），可以传 {@code true}。
     *
     * @param plainLine    聊天原文
     * @param allowSingle  是否接受单个名字
     */
    public static List<String> parse(String plainLine, boolean allowSingle) {
        if (plainLine == null) {
            return Collections.emptyList();
        }
        String line = COLOR.matcher(plainLine).replaceAll("").trim();
        if (line.isEmpty() || line.endsWith(",")) {
            return Collections.emptyList();
        }
        if (line.indexOf(',') < 0) {
            return allowSingle && NAME.matcher(line).matches()
                    ? Collections.singletonList(line)
                    : Collections.emptyList();
        }
        String[] parts = line.split(",");
        List<String> names = new ArrayList<String>(parts.length);
        for (String part : parts) {
            String name = part.trim();
            if (!NAME.matcher(name).matches() || names.contains(name)) {
                return Collections.emptyList();
            }
            names.add(name);
        }
        return names;
    }
}

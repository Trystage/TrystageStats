package cn.trystage.stats.core.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 解析服务端 {@code /who} 的回显，得到"本世界真实玩家"名单。
 *
 * <p>为什么不用客户端实体列表：服务器插件放的 NPC（假人/菜单实体）在客户端是 {@code Player} 实体，
 * 但服务端世界里没有它，{@code level.players()} 会把它们一起带出来，查战绩全是空。{@code /who}
 * 是服务端按世界取的真实玩家，这一份才是准的。
 *
 * <p>回显样式：{@code §aSteve§e, §bAlex§e, §6Notch}。插件可能不给逗号（只剩空格），也可能有人
 * 手工把逗号删掉，所以两种切法都支持：
 * <ol>
 *   <li>有逗号：按逗号切，每一段都必须是合法名字，否则整行不认；</li>
 *   <li>没有逗号 / 逗号模式失败：按空白切，只留"像 MC 名字"的词（3~16 位字母数字下划线），
 *       出现任何非名字的词（中文、标点、is/am/to 之类）就整行不认，避免把普通聊天当名单。</li>
 * </ol>
 */
public final class WhoParser {

    private static final Pattern COLOR = Pattern.compile("\u00a7[0-9a-fk-orA-FK-OR]");

    /** 逗号模式：1~16 位，这一段是服务端自己给的，可以放宽。 */
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

    /** 空白模式：MC 名字最短 3 位，短词一律不认。 */
    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9_]{3,16}");

    /** 行首标签：{@code Players online:}、{@code 在线玩家:}。 */
    private static final Pattern LABEL = Pattern.compile(
            "^(?:在线玩家|当前在线玩家|当前在线|在线|Players online|Online players)\\s*[:：]?\\s*",
            Pattern.CASE_INSENSITIVE);

    /** 名字之外的"装饰标签"，比如 {@code [MVP]}、{@code 【管理】}，跳过不致命。 */
    private static final Pattern TAG = Pattern.compile("^(?:\\[[^\\]\\n]{1,24}\\]|【[^】\\n]{1,24}】)$");

    private static final Pattern SEP = Pattern.compile("[,\\s]+");

    /**
     * 方括号装饰：{@code [MVP++]}、{@code [管理]}，以及服务端 PlaceholderAPI 拼进来的头像
     * {@code [k05 head]}。头像在客户端只是普通字符，会跟后面的名字粘在一起
     * （{@code [k05 head]k05, Trystage4C01}），不剥掉整行就解析不出来。
     */
    private static final Pattern SQUARE = Pattern.compile("\\[[^\\]\\n]{1,32}\\]");

    /** 普通聊天里的高频短词，出现在空白模式里就说明这不是名单。 */
    private static final Set<String> STOP = new HashSet<String>(Arrays.asList(
            "is", "am", "are", "was", "were", "be", "been", "and", "or", "the", "of", "to", "in",
            "on", "at", "for", "you", "me", "my", "we", "they", "he", "she", "it", "us", "them",
            "his", "her", "your", "our", "says", "said", "say", "msg", "tell", "wait", "please",
            "hello", "hey", "hi", "gg", "lol", "ok", "okay", "online", "players", "player", "who",
            "list", "now", "here", "anyone", "anybody", "someone", "what", "why", "how", "was"));

    private WhoParser() {
    }

    /**
     * 试着把一行聊天当 {@code /who} 结果解析。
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
     * 的回显（发出几秒内），可以传 {@code true}。
     *
     * @param plainLine   聊天原文
     * @param allowSingle 是否接受单个名字
     */
    public static List<String> parse(String plainLine, boolean allowSingle) {
        if (plainLine == null) {
            return Collections.emptyList();
        }
        String line = COLOR.matcher(plainLine).replaceAll("").trim();
        line = LABEL.matcher(line).replaceFirst("").trim();
        line = SQUARE.matcher(line).replaceAll(" ").trim();
        if (line.isEmpty()) {
            return Collections.emptyList();
        }

        // 1) 有逗号：按逗号切，每段都必须是合法名字（非名字段 = 普通聊天里有逗号）
        if (line.indexOf(',') >= 0) {
            List<String> parts = new ArrayList<String>();
            boolean ok = true;
            for (String raw : line.split(",")) {
                String part = raw.trim();
                if (part.isEmpty()) {
                    continue;
                }
                if (!NAME.matcher(part).matches()) {
                    ok = false;
                    break;
                }
                parts.add(part);
            }
            if (ok && !parts.isEmpty() && !hasDuplicate(parts)) {
                return accept(parts, allowSingle);
            }
        }

        // 2) 逗号被删了 / 本来就是空格分隔：按空白+逗号切，只留像名字的词
        List<String> names = new ArrayList<String>();
        for (String raw : SEP.split(line)) {
            String tok = raw.trim();
            if (tok.isEmpty()) {
                continue;
            }
            if (TAG.matcher(tok).matches()) {
                continue;
            }
            if (!WORD.matcher(tok).matches()) {
                return Collections.emptyList();
            }
            if (STOP.contains(tok.toLowerCase(Locale.ROOT))) {
                return Collections.emptyList();
            }
            if (!names.contains(tok)) {
                names.add(tok);
            }
        }
        return accept(names, allowSingle);
    }

    /** 数量不足（1 个且不允许单人）就当没解析出来。 */
    private static List<String> accept(List<String> names, boolean allowSingle) {
        if (names.size() >= 2 || (allowSingle && names.size() == 1)) {
            return names;
        }
        return Collections.emptyList();
    }

    /** 名单里重复名字 -> 当作普通聊天（防止把别的东西当名单）。 */
    private static boolean hasDuplicate(List<String> names) {
        Set<String> seen = new HashSet<String>();
        for (String n : names) {
            if (!seen.add(n)) {
                return true;
            }
        }
        return false;
    }
}
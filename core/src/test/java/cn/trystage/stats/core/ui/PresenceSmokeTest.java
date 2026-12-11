package cn.trystage.stats.core.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link PresenceParser} 的离线冒烟测试：{@code ./gradlew :core:runPresenceSmoke}
 */
public final class PresenceSmokeTest {

    private static int passed;
    private static final List<String> failures = new ArrayList<String>();

    public static void main(String[] args) {
        join("Steve joined the game", "Steve");
        join("\u00a7eAlex 加入了游戏", "Alex");
        join("player123 进入", "player123");
        join("Trystage4C01 加入了游戏.", "Trystage4C01");
        join("Steve joined the game!", "Steve");
        join("Herobrine entered the game", "Herobrine");

        // 名字后面/前面带颜色码（§ 和 & 两种写法）、带称号前缀的情况
        join("&7Steve &e进入了游戏", "Steve");
        join("\u00a77Steve\u00a7e 进入了游戏", "Steve");
        join("Steve\u00a7r进入了游戏", "Steve");
        join("[VIP] &cAlex 加入了游戏", "Alex");
        join("az09_ 进入了游戏", "az09_");

        leave("【管理】Notch 离开了游戏", "Notch");
        leave("Alex left the game", "Alex");
        leave("Notch 离开了游戏", "Notch");
        leave("player123 quit", "player123");
        leave("Steve 退出", "Steve");
        leave("Alex disconnected", "Alex");

        none("Steve 加入我们吧");
        none("Steve joined the game 一起玩吗");
        none("abcdefghijklmnopq joined the game");
        none("Steve");
        none("");
        none(null);
        none("Welcome Steve");

        System.out.println("presence ok: " + passed + "/" + (passed + failures.size()));
        for (String f : failures) {
            System.out.println("  FAIL " + f);
        }
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    private static void join(String line, String name) {
        PresenceParser.Event e = PresenceParser.parse(line);
        if (e != null && e.kind == PresenceParser.Kind.JOIN && name.equals(e.name)) {
            passed++;
        } else {
            failures.add("JOIN " + line + " -> " + describe(e));
        }
    }

    private static void leave(String line, String name) {
        PresenceParser.Event e = PresenceParser.parse(line);
        if (e != null && e.kind == PresenceParser.Kind.LEAVE && name.equals(e.name)) {
            passed++;
        } else {
            failures.add("LEAVE " + line + " -> " + describe(e));
        }
    }

    private static void none(String line) {
        PresenceParser.Event e = PresenceParser.parse(line);
        if (e == null) {
            passed++;
        } else {
            failures.add("NONE " + line + " -> " + describe(e));
        }
    }

    private static String describe(PresenceParser.Event e) {
        return e == null ? "null" : e.kind + ":" + e.name;
    }
}

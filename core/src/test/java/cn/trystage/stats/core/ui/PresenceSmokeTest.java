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
        join("Herobrine entered the server", "Herobrine");
        join("Steve has joined the game", "Steve");
        join("Steve joined the server", "Steve");

        // 空格有无两种写法都要吃
        join("Steve加入了游戏", "Steve");
        join("Steve 加入了游戏", "Steve");
        join("Steve加入了服务器", "Steve");
        join("Steve 已加入游戏", "Steve");
        join("Steve已加入服务器", "Steve");
        join("Steve上线了", "Steve");

        // 引导词：玩家 / 欢迎 / Welcome
        join("玩家 Steve 加入了游戏", "Steve");
        join("玩家Steve加入了游戏", "Steve");
        join("玩家 [VIP] Steve 进入了服务器", "Steve");
        join("欢迎 Steve 加入游戏", "Steve");

        // 真实服务器刷屏格式：>>> [MVP++] k05 进入了大厅 <<<
        join(">>> [MVP++] k05 进入了大厅 <<<", "k05");
        join(">>> [MVP++] k05 第一次加入了练习 <<<", "k05");
        join(">>> k05 第一次加入了练习 <<<", "k05");
        join("k05 第一次加入了练习", "k05");
        join("lllwow_15进入了大厅", "lllwow_15");
        join("yt114514qwq进入了大厅", "yt114514qwq");
        join(">>> [MVP++] k05 进入了游戏 <<<", "k05");
        join("» Steve entered the lobby «", "Steve");

        // "进入了<任意地点>"：不再写死 游戏/服务器/大厅
        join("Steve 进入了生存大厅", "Steve");
        join("Steve进入了第3号房间", "Steve");
        join("Steve 加入了1区", "Steve");
        join("k05 进入了某个很远的地方", "k05");
        join("Steve 加入了Hypixel大厅", "Steve");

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
        leave("Steve 下线了", "Steve");
        leave("玩家 Steve 离开了服务器", "Steve");
        leave(">>> [MVP++] k05 离开了大厅 <<<", "k05");
        leave("yt114514qwq退出了大厅", "yt114514qwq");

        none("Steve 加入我们吧");
        none("Steve 加入了我们");
        none("Steve 进入了这个房间吧");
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

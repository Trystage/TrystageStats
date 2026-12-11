package cn.trystage.stats.core;

import cn.trystage.stats.core.ui.WhoParser;

import java.util.List;

/**
 * {@link WhoParser} 的冒烟测试：只跑 main，不依赖测试框架。
 */
public final class WhoParserSmokeTest {

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        // 插件默认样式：颜色码 + 黄色逗号
        List<String> a = WhoParser.parse("§aSteve§e, §bAlex§e, §6Notch");
        check("三个名字", a.size() == 3 && a.contains("Steve") && a.contains("Notch"));

        // 单人
        List<String> b = WhoParser.parse("§aSteve");
        check("单人无逗号 -> 不认", b.isEmpty());

        // 单人 + 后缀逗号（插件不该这么输出，但别崩）
        List<String> c = WhoParser.parse("§aSteve§e,");
        check("尾逗号 -> 不认", c.isEmpty());

        // 普通聊天不能被当成名单
        List<String> d = WhoParser.parse("Steve, 你在哪");
        check("普通聊天 -> 不认", d.isEmpty());

        // 带下划线和数字
        List<String> e = WhoParser.parse("§aTrystage4C01§e, §a_xX_Noob_Xx");
        check("合法名字", e.size() == 2);

        // 超过 16 位不是 MC 名字
        List<String> f = WhoParser.parse("abcdefghijklmnopq, Steve");
        check("超长名字 -> 不认", f.isEmpty());

        // 空行 / null
        check("null -> 空", WhoParser.parse(null).isEmpty());
        check("空串 -> 空", WhoParser.parse("").isEmpty());

        // 名单里重复名字 -> 不认（防止把别的东西当名单）
        List<String> g = WhoParser.parse("Steve, Steve");
        check("重复名字 -> 不认", g.isEmpty());

        System.out.println("WhoParserSmokeTest: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String what, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  ok   " + what);
        } else {
            failed++;
            System.out.println("  FAIL " + what);
        }
    }
}

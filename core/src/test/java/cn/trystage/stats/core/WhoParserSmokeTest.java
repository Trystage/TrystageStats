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

        // 逗号被删了，只剩空格
        List<String> h = WhoParser.parse("Steve Alex Notch");
        check("无逗号空格名单", h.size() == 3 && h.contains("Alex"));

        // 带行首标签
        List<String> i = WhoParser.parse("在线玩家: Steve Alex");
        check("带标签的空格名单", i.size() == 2 && i.get(0).equals("Steve"));

        // 带称号标签 + 无逗号
        List<String> j = WhoParser.parse("\u00a77[MVP] \u00a7aSteve \u00a77[VIP] \u00a7bAlex");
        check("带称号标签的无逗号名单", j.size() == 2 && j.get(1).equals("Alex"));

        // 普通英文句子不能被当成名单（is / to / say 这些短词是判据）
        check("英文句子 -> 不认", WhoParser.parse("Steve is coming to say hi").isEmpty());
        check("英文句子(2) -> 不认", WhoParser.parse("What to do now").isEmpty());

        // 允许单人时，单个名字才认
        check("单人 + allowSingle", WhoParser.parse("\u00a7aSteve", true).size() == 1);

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

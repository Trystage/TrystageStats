package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.Platform;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.HttpTransport;
import cn.trystage.stats.core.json.Json;
import cn.trystage.stats.core.model.PlayerStats;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Overlay 配色 / 称号 / 行文本 / 排序的离线断言。不联网。
 */
public final class OverlaySmokeTest {

    private static int pass;
    private static int fail;

    public static void main(String[] args) throws Exception {
        testRanks();
        testPalette();
        testRowText();
        testTypes();
        testSortAndUnknown();
        testMaxRows();

        System.out.println();
        System.out.println("pass=" + pass + " fail=" + fail);
        if (fail > 0) {
            System.exit(1);
        }
    }

    // ---------------- 称号 ----------------

    private static void testRanks() {
        eq("VIP", RankFormatter.prefix("", "VIP", ""), "§a[VIP]");
        eq("VIP_PLUS", RankFormatter.prefix("", "VIP_PLUS", ""), "§a[VIP§6+§a]");
        eq("MVP", RankFormatter.prefix("", "MVP", ""), "§b[MVP]");
        eq("MVP_PLUS", RankFormatter.prefix("", "MVP_PLUS", ""), "§b[MVP§c+§b]");
        eq("MVP_PLUS_PLUS", RankFormatter.prefix("", "MVP_PLUS_PLUS", ""), "§6[MVP§c++§6]");
        eq("MVP++ 深蓝+", RankFormatter.prefix("", "MVP_PLUS_PLUS", "DARK_BLUE"), "§6[MVP§1++§6]");
        eq("MVP+ 淡紫+", RankFormatter.prefix("", "MVP_PLUS", "LIGHT_PURPLE"), "§b[MVP§d+§b]");
        eq("OWNER->[T]", RankFormatter.prefix("OWNER", "", ""), "§c[§9T§c]");
        eq("rank 优先于 packageRank", RankFormatter.prefix("OWNER", "MVP_PLUS", ""), "§c[§9T§c]");
        eq("ADMIN->[T]", RankFormatter.prefix("ADMIN", "", ""), "§c[§9T§c]");
        eq("GM->[T]", RankFormatter.prefix("GM", "", ""), "§c[§9T§c]");
        eq("YOUTUBE", RankFormatter.prefix("YOUTUBE", "", ""), "§c[§fYOUTUBE§c]");
        eq("BILIBILI", RankFormatter.prefix("BILIBILI", "", ""), "§d[Bilibili]");
        eq("HELPER 无组级前缀", RankFormatter.prefix("HELPER", "", ""), "");
        eq("DEFAULT 回退 packageRank", RankFormatter.prefix("DEFAULT", "MVP", ""), "§b[MVP]");
        eq("default", RankFormatter.prefix("", "", ""), "");
        eq("null-safe", RankFormatter.prefix(null, null, null), "");

        eq("name MVP+ 青色名", RankFormatter.nameWithPrefix("", "MVP_PLUS", "", "Trystage4C01"),
                "§b[MVP§c+§b] §bTrystage4C01");
        eq("name MVP++ 金色名", RankFormatter.nameWithPrefix("", "MVP_PLUS_PLUS", "", "Starg"),
                "§6[MVP§c++§6] §6Starg");
        eq("name [T] 红色名", RankFormatter.nameWithPrefix("OWNER", "", "", "Boss"), "§c[§9T§c] §cBoss");
        eq("name plain", RankFormatter.nameWithPrefix("", "", "", "Steve"), "§7Steve");
        eq("label MVP++", RankFormatter.label("", "MVP_PLUS_PLUS"), "[MVP++]");
    }

    // ---------------- 配色 ----------------

    private static void testPalette() {
        eq("0.00", StatPalette.bucket(0.0D), "§7");
        eq("0.69", StatPalette.bucket(0.69D), "§7");
        eq("0.70", StatPalette.bucket(0.70D), "§f");
        eq("1.99", StatPalette.bucket(1.99D), "§f");
        eq("2.00", StatPalette.bucket(2.00D), "§e");
        eq("4.99", StatPalette.bucket(4.99D), "§e");
        eq("5.00", StatPalette.bucket(5.00D), "§9");
        eq("9.99", StatPalette.bucket(9.99D), "§9");
        eq("10.0", StatPalette.bucket(10.0D), "§5");
        eq("39.9", StatPalette.bucket(39.9D), "§5");
        eq("40.0", StatPalette.bucket(40.0D), "§c");
        eq("999", StatPalette.bucket(999.0D), "§c");
        eq("negative", StatPalette.bucket(-3.0D), "§7");

        eq("wins 1000", StatPalette.colorForWins(1000L), "§7");
        eq("wins 1001", StatPalette.colorForWins(1001L), "§f");
        eq("fk 2", StatPalette.colorForFk(2L), "§e");
        eq("fk 40", StatPalette.colorForFk(40L), "§c");
        eq("tier 3.0", StatPalette.tierName(3.0D), "yellow");
    }

    // ---------------- 行文本 ----------------

    private static void testRowText() {
        PlayerStats s = stats("Trystage4C01", "", "MVP_PLUS",
                412, 146, 411, 137, 800, 400, 22);
        OverlayLayout.Row row = OverlayLayout.ofStats(s);
        System.out.println("  样例行: " + row.text);
        contains("row prefix", row.text, "§b[MVP§c+§b] §bTrystage4C01");
        contains("row level badge", row.text, "★22");
        contains("row kills", row.text, "§7K 800");
        contains("row wins", row.text, "411 §7W");
        contains("row wlr", row.text, "3.00 §7WLR");
        contains("row fk", row.text, "§7FK §e412");
        contains("row fkdr", row.text, "2.82 §7FKDR");
        eq("row tier color", row.tierColor, "§e");
        eq("row sortKey", OverlayLayout.fmt2(row.sortKey), "2.82");
        eq("row known", Boolean.toString(row.known), "true");

        PlayerStats rich = stats("Whale", "", "MVP_PLUS", 4000, 100, 1200, 300, 9000, 225, 500);
        OverlayLayout.Row r2 = OverlayLayout.ofStats(rich);
        System.out.println("  红色行: " + r2.text);
        contains("rich kills", r2.text, "§7K 9000");
        contains("rich fkdr red", r2.text, "§c40.00");

        OverlayLayout.Row pending = OverlayLayout.ofPending("Nobody", null);
        contains("pending text", pending.text, "§7Nobody §8| §8查询中");
        eq("pending known", Boolean.toString(pending.known), "false");
        contains("pending 404", OverlayLayout.ofPending("Ghost", ApiResult.of(ApiResult.Status.NOT_FOUND, "x")).text, "无记录");
        contains("header", OverlayLayout.header(2, 5), "§l全局 §7(2/5)");
    }

    // ---------------- 面板类型 ----------------

    private static void testTypes() {
        PlayerStats s = stats("Trystage4C01", "", "MVP_PLUS", 412, 146, 411, 137, 800, 400, 22);
        // 默认 = bedwars（★等级|K|W|WLR|FK|FKDR）；未知 id / 旧 id / null 全部回落默认
        eq("default type", OverlayLayout.ofStats(s).text, OverlayLayout.ofStats(s, "bedwars").text);
        eq("unknown type falls back", OverlayLayout.ofStats(s, "nope").text, OverlayLayout.ofStats(s, "bedwars").text);
        eq("legacy id falls back", OverlayLayout.normalize("bedwars_wins"), "bedwars");
        eq("legacy stats id falls back", OverlayLayout.normalize("stats"), "bedwars");
        eq("null normalizes", OverlayLayout.normalize(null), "bedwars");

        // duels：ELO|K|D|KD|WLR（5/2 = 2.50，60 胜 40 负 = 1.50）
        OverlayLayout.Row du = OverlayLayout.ofStats(s, "duels");
        System.out.println("  Duels 行: " + du.text);
        contains("duels elo", du.text, "§7ELO §f1234");
        contains("duels kills", du.text, "§7K §f5");
        contains("duels deaths", du.text, "§7D §f2");
        contains("duels kd value", du.text, StatPalette.bucket(2.5) + "2.50 §7KD");
        contains("duels wlr", du.text, StatPalette.colorForWlr(1.5) + "1.50 §7WLR");
        eq("duels sortKey", OverlayLayout.fmt2(du.sortKey), "2.50");

        // practice：K|D|KD（11/4 = 2.75）
        OverlayLayout.Row pr = OverlayLayout.ofStats(s, "practice");
        System.out.println("  Practice 行: " + pr.text);
        contains("practice kills", pr.text, "§7K §f11");
        contains("practice deaths", pr.text, "§7D §f4");
        contains("practice kd value", pr.text, StatPalette.bucket(2.75) + "2.75 §7KD");
        eq("practice sortKey", OverlayLayout.fmt2(pr.sortKey), "2.75");
        eq("practice no elo", Boolean.toString(pr.text.contains("ELO")), "false");

        eq("header default", OverlayLayout.header(2, 5), "§l全局 §7(2/5)");
        eq("header bedwars", OverlayLayout.header("bedwars", 2, 5), "§l全局 §7(2/5)");
        eq("header duels", OverlayLayout.header("duels", 1, 1), "§lDuels §7(1/1)");
        eq("header practice", OverlayLayout.header("practice", 0, 1), "§l练习 §7(0/1)");
        eq("types size", Integer.toString(OverlayLayout.TYPES.size()), "3");
    }

    // ---------------- 排序 + 未知 ----------------

    private static void testSortAndUnknown() throws Exception {
        final Map<String, String> bodies = new java.util.HashMap<String, String>();
        bodies.put("alpha", playerJson("Alpha", "", "MVP_PLUS", 500, 100, 300, 100, 900, 180, 30));
        bodies.put("bravo", playerJson("Bravo", "", "VIP", 120, 120, 60, 200, 300, 300, 12));
        bodies.put("charlie", playerJson("Charlie", "", "", 9000, 100, 2000, 100, 20000, 400, 400));

        HttpTransport fake = new HttpTransport() {
            @Override
            public Response get(String url, int ct, int rt) throws IOException {
                String low = url.toLowerCase(java.util.Locale.ROOT);
                for (Map.Entry<String, String> e : bodies.entrySet()) {
                    if (low.contains("name=" + e.getKey())) {
                        return new Response(200, e.getValue());
                    }
                }
                if (low.contains("name=ghost")) {
                    return new Response(200, "{\"success\":true,\"player\":null}");
                }
                return new Response(200, "{\"success\":true,\"player\":null}");
            }
        };

        CoreSettings st = new CoreSettings();
        st.apiKey = "test-key";
        Platform pf = new Platform() {
            @Override
            public void runOnMainThread(Runnable r) {
                r.run();
            }

            @Override
            public void log(String msg) {
            }

            @Override
            public void chat(String msg) {
            }
        };
        StatsCache cache = new StatsCache(new StatsApi(st, fake, pf), pf, st);

        List<String> names = Arrays.asList("alpha", "bravo", "charlie", "ghost");
        for (String n : names) {
            cache.request(n);
        }
        long deadline = System.currentTimeMillis() + 3000L;
        while (System.currentTimeMillis() < deadline) {
            boolean all = true;
            for (String n : names) {
                if (cache.peek(n) == null) {
                    all = false;
                    break;
                }
            }
            if (all) {
                break;
            }
            Thread.sleep(20L);
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(names, cache, 0);
        List<String> order = new ArrayList<String>();
        for (OverlayLayout.Row r : rows) {
            order.add(r.name);
        }
        eq("order size", Integer.toString(order.size()), "4");
        eq("order = charlie,alpha,bravo,ghost", order.toString(), "[Charlie, Alpha, Bravo, ghost]");
        eq("charlie kd red", rows.get(0).tierColor, "§c");
        eq("alpha blue (kd 5.0)", rows.get(1).tierColor, "§9");
        eq("bravo white (kd 1.0)", rows.get(2).tierColor, "§f");
        eq("ghost unknown", Boolean.toString(rows.get(3).known), "false");
        // 名字大小写以接口返回为准，但未知玩家保留传入名
        eq("ghost keeps input name", rows.get(3).name, "ghost");

        cache.shutdown();
    }

    private static void testMaxRows() {
        PlayerStats a = stats("A", "", "", 400, 100, 100, 100, 400, 400, 10);
        PlayerStats b = stats("B", "", "", 10, 100, 10, 100, 10, 100, 1);
        StatsCache cache = null;
        List<OverlayLayout.Row> rows = new ArrayList<OverlayLayout.Row>();
        rows.add(OverlayLayout.ofStats(a));
        rows.add(OverlayLayout.ofStats(b));
        eq("manual rows", Integer.toString(rows.size()), "2");
        // 复用 build 的裁剪分支
        List<String> names = Arrays.asList("x1", "x2", "x3");
        List<OverlayLayout.Row> cut = null;
        try {
            // 空缓存 -> 全 unknown，按名排序
            cut = OverlayLayout.build(names, cache, 2);
        } catch (NullPointerException e) {
            fail("build(null cache) 不应 NPE");
        }
        if (cut != null) {
            eq("cut size", Integer.toString(cut.size()), "2");
            eq("cut keeps first two by name", cut.get(0).name + "," + cut.get(1).name, "x1,x2");
        }
    }

    // ---------------- 造数据 ----------------

    @SuppressWarnings("unchecked")
    private static PlayerStats stats(String name, String rank, String pkg,
                                     int fk, int fd, int wins, int losses,
                                     int kills, int deaths, int lvl) {
        Map<String, Object> obj = (Map<String, Object>) Json.parse(
                playerJson(name, rank, pkg, fk, fd, wins, losses, kills, deaths, lvl));
        Map<String, Object> player = Json.asObject(obj.get("player"));
        return PlayerStats.fromPlayerObject(player, null);
    }

    private static String playerJson(String name, String rank, String pkg,
                                     int fk, int fd, int wins, int losses,
                                     int kills, int deaths, int lvl) {
        return "{\"success\":true,\"player\":{"
                + "\"uuid\":\"00000000-0000-0000-0000-00000000" + String.format("%04d", Math.abs(name.hashCode()) % 10000) + "\","
                + "\"name\":\"" + name + "\","
                + "\"rank\":\"" + rank + "\","
                + "\"packageRank\":\"" + pkg + "\","
                + "\"premium\":true,"
                + "\"socialMedia\":{\"links\":{\"QQ\":\"12345\",\"BILIBILI\":\"trystage_awa\"}},"
                + "\"level\":{\"lastlevel\":" + (lvl * 4) + ",\"experience\":123456},"
                + "\"bedwarsLevel\":{\"level\":" + lvl + ",\"xp\":100,\"xpRequired\":5000},"
                + "\"stats\":{\"Bedwars\":{"
                + "\"final_kills_bedwars\":" + fk + ","
                + "\"final_deaths_bedwars\":" + fd + ","
                + "\"wins_bedwars\":" + wins + ","
                + "\"losses_bedwars\":" + losses + ","
                + "\"kills_bedwars\":" + kills + ","
                + "\"deaths_bedwars\":" + deaths + ","
                + "\"games_played_bedwars\":" + (wins + losses) + ","
                + "\"beds_broken_bedwars\":" + (wins / 2) + ","
                + "\"first_play_time_bedwars\":1700000000000,"
                + "\"last_play_time_bedwars\":1730000000000},"
                + "\"Duels\":{\"fights\":100,\"wins\":60,\"losses\":40,\"kills\":5,\"deaths\":2,\"elo\":1234},"
                + "\"Practice\":{\"kills\":11,\"deaths\":4}"
                + "}}}";
    }

    // ---------------- 断言工具 ----------------

    private static void eq(String label, String actual, String expected) {
        if (expected.equals(actual)) {
            pass++;
            System.out.println("PASS  " + label);
        } else {
            fail++;
            System.out.println("FAIL  " + label + "\n      expected [" + expected + "]\n      actual   [" + actual + "]");
        }
    }

    private static void contains(String label, String haystack, String needle) {
        if (haystack != null && haystack.contains(needle)) {
            pass++;
            System.out.println("PASS  " + label);
        } else {
            fail++;
            System.out.println("FAIL  " + label + "\n      needle [" + needle + "]\n      in     [" + haystack + "]");
        }
    }

    private static void fail(String label) {
        fail++;
        System.out.println("FAIL  " + label);
    }
}

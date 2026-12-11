package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.Platform;
import cn.trystage.stats.core.StatsApi;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.http.JdkHttpTransport;
import cn.trystage.stats.core.model.PlayerStats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 打真接口跑一遍 overlay：{@code java ... LiveOverlay Trystage4C01 Notch Technoblade}。
 * 输出把 § 换成 &amp; 方便看，MC 里其实直接就是颜色。
 */
public final class LiveOverlay {

    public static void main(String[] args) throws Exception {
        final List<String> names = new ArrayList<String>();
        for (String a : args) {
            if (a != null && !a.trim().isEmpty()) {
                names.add(a.trim());
            }
        }
        if (names.isEmpty()) {
            names.add("Trystage4C01");
        }

        CoreSettings st = new CoreSettings();
        st.apiKey = System.getProperty("tvst.key", "");
        final Platform pf = new Platform() {
            @Override
            public void runOnMainThread(Runnable r) {
                r.run();
            }

            @Override
            public void log(String msg) {
                System.out.println("[log] " + msg);
            }

            @Override
            public void chat(String msg) {
                System.out.println("[chat] " + msg);
            }
        };

        StatsCache cache = new StatsCache(new StatsApi(st, new JdkHttpTransport(), pf), pf, st);
        long t0 = System.currentTimeMillis();
        for (String n : names) {
            cache.request(n);
        }
        long deadline = System.currentTimeMillis() + 15000L;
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
            Thread.sleep(25L);
        }
        long spent = System.currentTimeMillis() - t0;

        System.out.println("base=" + st.resolveBase() + "  names=" + names.size()
                + "  requests=" + cache.requestCount() + "  " + spent + "ms");

        // 原始字段
        for (String n : names) {
            ApiResult r = cache.peek(n);
            PlayerStats s = r == null ? null : r.stats;
            if (s == null) {
                System.out.println("raw  " + n + " -> " + (r == null ? "no-result" : r.status + " " + r.message));
                continue;
            }
            Map<String, Object> kv = new LinkedHashMap<String, Object>();
            kv.put("rank", s.rank);
            kv.put("packageRank", s.packageRank);
            kv.put("plusColor", s.rankPlusColor);
            kv.put("netLv", s.networkLevel);
            kv.put("bwLv", s.bedwarsLevel);
            kv.put("FK", s.bwFinalKills);
            kv.put("FD", s.bwFinalDeaths);
            kv.put("FKDR", OverlayLayout.fmt2(s.finalKd()));
            kv.put("W", s.bwWins);
            kv.put("L", s.bwLosses);
            kv.put("K", s.bwKills);
            kv.put("games", s.bwGames);
            System.out.println("raw  " + n + " -> " + kv);
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(names, cache, 0);
        int known = 0;
        for (OverlayLayout.Row r : rows) {
            if (r.known) {
                known++;
            }
        }
        System.out.println();
        System.out.println("--- overlay ---");
        System.out.println(plain(OverlayLayout.header(known, rows.size())));
        for (OverlayLayout.Row r : rows) {
            System.out.println(plain(r.text) + "   [tier=" + r.tierColor + "]");
        }
        cache.shutdown();
    }

    private static String plain(String s) {
        return s.replace('§', '&');
    }
}

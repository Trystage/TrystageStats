package cn.trystage.stats.core;

import cn.trystage.stats.core.http.JdkHttpTransport;
import cn.trystage.stats.core.model.PlayerStats;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 离线冒烟测试：本地起一个假上游，把 core 的解析、状态映射、缓存、key 抓取全跑一遍。
 * 不需要 api.trystage.cn 在线。
 *
 * <p>跑法：{@code javac -d out $(sources)} 然后 {@code java -cp out cn.trystage.stats.core.CoreSmokeTest}
 */
public final class CoreSmokeTest {

    private static int pass;
    private static int fail;

    private static final String OK_BODY =
            "{\"success\":true,\"player\":{"
            + "\"uuid\":\"7ebbfd89-4095-4609-82c6-21b964469928\",\"name\":\"Trystage4C01\","
            + "\"premium\":true,\"rank\":\"OWNER\",\"packageRank\":\"ADMIN\","
            + "\"stats\":{\"Bedwars\":{"
            + "\"wins_bedwars\":411,\"kills_bedwars\":995,\"final_kills_bedwars\":412,"
            + "\"deaths_bedwars\":1582,\"final_deaths_bedwars\":146,"
            + "\"first_play_time_bedwars\":1745896251000,\"last_play_time_bedwars\":1796794367000,"
            + "\"beds_broken_bedwars\":396,\"losses_bedwars\":146,\"games_played_bedwars\":548},"
            + "\"Duels\":{\"fights\":485,\"wins\":308,\"losses\":177,\"kills\":600,\"deaths\":300,\"elo\":1500},"
            + "\"Practice\":{\"kills\":11,\"deaths\":4}},"
            + "\"socialMedia\":{\"links\":{\"BILIBILI\":\"bili_uid\"}},"
            + "\"bedwarsLevel\":{\"level\":22,\"xp\":3280,\"xpRequired\":5000},"
            + "\"level\":{\"experience\":13180970,\"lastlevel\":100},"
            + "\"economy\":{\"arcade\":35489},\"language\":\"zh_CN\"}}";

    private static final String NO_PLAYER_BODY = "{\"success\":false,\"player\":null}";
    private static final String BAD_KEY_BODY = "{\"success\":false,\"cause\":\"Invalid API Key\"}";
    private static final String BAD_JSON_BODY = "<html>not json</html>";

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        final AtomicReference<String> mode = new AtomicReference<String>("ok");
        server.createContext("/v1/player", new HttpHandler() {
            @Override
            public void handle(HttpExchange ex) throws java.io.IOException {
                String m = mode.get();
                int code = 200;
                String body;
                if ("noplayer".equals(m)) {
                    body = NO_PLAYER_BODY;
                } else if ("badkey".equals(m)) {
                    body = BAD_KEY_BODY;
                } else if ("forbidden".equals(m)) {
                    code = 403;
                    body = "";
                } else if ("notfound".equals(m)) {
                    code = 404;
                    body = "not found";
                } else if ("badjson".equals(m)) {
                    body = BAD_JSON_BODY;
                } else if ("ratelimit".equals(m)) {
                    code = 429;
                    body = "";
                } else {
                    body = OK_BODY;
                }
                byte[] b = body.getBytes(Charset.forName("UTF-8"));
                ex.getResponseHeaders().add("Content-Type", "application/json");
                ex.sendResponseHeaders(code, b.length == 0 ? -1 : b.length);
                if (b.length > 0) {
                    OutputStream os = ex.getResponseBody();
                    os.write(b);
                    os.close();
                }
                ex.close();
            }
        });
        server.start();
        int port = server.getAddress().getPort();

        CoreSettings settings = new CoreSettings();
        settings.baseUrl = "http://127.0.0.1:" + port;
        settings.apiKey = "test-key-0001";
        settings.cacheTtlSeconds = 300;

        Platform platform = new Platform() {
            @Override
            public void runOnMainThread(Runnable task) {
                task.run();   // 测试里没有游戏线程，直接同步执行
            }

            @Override
            public void log(String message) {
                System.out.println("  [log] " + message);
            }

            @Override
            public void chat(String message) {
            }
        };

        StatsApi api = new StatsApi(settings, new JdkHttpTransport(), platform);

        // ---------- 1. 正常解析 ----------
        mode.set("ok");
        ApiResult r = api.fetch("Trystage4C01");
        check("HTTP 200 -> OK", r.status == ApiResult.Status.OK, r.toString());
        PlayerStats s = r.stats;
        check("name", s != null && "Trystage4C01".equals(s.name), s == null ? "null" : s.name);
        check("rank=OWNER", s != null && "OWNER".equals(s.rank), s == null ? "" : s.rank);
        check("bedwarsLevel=22", s != null && s.bedwarsLevel == 22, String.valueOf(s == null ? -1 : s.bedwarsLevel));
        check("networkLevel=100", s != null && s.networkLevel == 100, String.valueOf(s == null ? -1 : s.networkLevel));
        check("bwGames=548", s != null && s.bwGames == 548, String.valueOf(s == null ? -1 : s.bwGames));
        check("finalKd=2.82", s != null && Math.abs(s.finalKd() - 412.0 / 146.0) < 0.0001, s == null ? "" : String.valueOf(s.finalKd()));
        check("winRate=0.75", s != null && Math.abs(s.winRate() - 411.0 / 548.0) < 0.0001, s == null ? "" : String.valueOf(s.winRate()));
        check("duelsFights=485", s != null && s.duelsFights == 485, String.valueOf(s == null ? -1 : s.duelsFights));
        check("duelsKills=600", s != null && s.duelsKills == 600, String.valueOf(s == null ? -1 : s.duelsKills));
        check("duelsKd=2.00", s != null && Math.abs(s.duelsKd() - 2.0) < 0.0001, s == null ? "" : String.valueOf(s.duelsKd()));
        check("duelsElo=1500", s != null && s.duelsElo == 1500, String.valueOf(s == null ? -1 : s.duelsElo));
        check("biliLink=bili_uid", s != null && "bili_uid".equals(s.biliLink), s == null ? "" : s.biliLink);
        if (s != null) {
            System.out.println("  tag: " + s.compactTag());
        }

        // ---------- 2. 状态映射 ----------
        mode.set("noplayer");
        check("success=false -> NO_PLAYER", api.fetch("Ghost").status == ApiResult.Status.NO_PLAYER, "");
        mode.set("badkey");
        ApiResult badKey = api.fetch("X");
        check("200+cause=Invalid API Key -> UNAUTHORIZED", badKey.status == ApiResult.Status.UNAUTHORIZED, badKey.status + " " + badKey.message);
        check("bad key 的 message 带上游原因", badKey.message != null && badKey.message.contains("Invalid API Key"), String.valueOf(badKey.message));
        mode.set("forbidden");
        check("403 -> UNAUTHORIZED", api.fetch("X").status == ApiResult.Status.UNAUTHORIZED, "");
        mode.set("notfound");
        check("404 -> NOT_FOUND", api.fetch("X").status == ApiResult.Status.NOT_FOUND, "");
        mode.set("ratelimit");
        check("429 -> RATE_LIMITED", api.fetch("X").status == ApiResult.Status.RATE_LIMITED, "");
        mode.set("badjson");
        check("html body -> BAD_RESPONSE", api.fetch("X").status == ApiResult.Status.BAD_RESPONSE, "");

        // ---------- 3. 无 key ----------
        settings.apiKey = "";
        check("空 key -> NO_KEY", api.fetch("X").status == ApiResult.Status.NO_KEY, "");

        // ---------- 4. 网络失败 ----------
        CoreSettings dead = new CoreSettings();
        dead.baseUrl = "http://127.0.0.1:1";
        dead.apiKey = "k";
        dead.connectTimeoutMs = 300;
        dead.readTimeoutMs = 300;
        StatsApi deadApi = new StatsApi(dead, new JdkHttpTransport(), platform);
        check("连不上 -> NETWORK_ERROR", deadApi.fetch("X").status == ApiResult.Status.NETWORK_ERROR, "");

        // ---------- 5. key 自动抓取 ----------
        KeyStore ks = new KeyStore("");
        final AtomicReference<String> captured = new AtomicReference<String>();
        ks.setPersist(new KeyStore.Persist() {
            @Override
            public void save(String key) {
                captured.set(key);
            }
        });
        boolean got = ks.acceptChatLine("§8[§bAPI§8] §7新的 API Key: §a46046f7c-49e9-4071-82c8-243aad3fee88");
        check("抓取 /api new 回显", got && ks.has(), ks.get());
        check("持久化回调被调用", captured.get() != null, String.valueOf(captured.get()));
        check("重复行不重复写入", !ks.acceptChatLine("API key: 46046f7c-49e9-4071-82c8-243aad3fee88"), "");
        check("无 key 关键词不误抓", !ks.acceptChatLine("<Steve> 我的世界种子是 46046f7c-49e9-4071-82c8-243aad3fee88"), "");

        // 新格式：try- 前缀的长 token（不是 UUID）
        check("try- 形态被识别", KeyStore.isKeyShape("try-lZvlxyzQzKzkGcuACxc51E0XGUBxi677EFWlmJt5"), "");
        check("UUID 形态被识别", KeyStore.isKeyShape("46046f7c-49e9-4071-82c8-243aad3fee88"), "");
        check("普通词不是 key", !KeyStore.isKeyShape("hello-world"), "");
        KeyStore ks2 = new KeyStore("");
        check("抓 try- 回显", ks2.acceptChatLine("§7你的 API Key 是 §etry-lZvlxyzQzKzkGcuACxc51E0XGUBxi677EFWlmJt5")
                && "try-lZvlxyzQzKzkGcuACxc51E0XGUBxi677EFWlmJt5".equals(ks2.get()), ks2.get());
        check("click payload 直接是 key", "try-lZvlxyzQzKzkGcuACxc51E0XGUBxi677EFWlmJt5".equals(
                KeyStore.extractKey("try-lZvlxyzQzKzkGcuACxc51E0XGUBxi677EFWlmJt5")), "");
        KeyStore ks3 = new KeyStore("");
        ks3.set("try-lZvlxyzQzKzkGcuACxc51E0XGUBxi677EFWlmJt5", false);
        check("set 接受 try-", ks3.has() && ks3.get().startsWith("try-"), ks3.get());

        // ---------- 6. 缓存与并发去重 ----------
        mode.set("ok");
        settings.apiKey = "test-key-0001";
        StatsCache cache = new StatsCache(api, platform, settings);
        final CountDownLatch latch = new CountDownLatch(1);
        cache.request("CacheMe", true, new StatsCache.Callback() {
            @Override
            public void onResult(String name, ApiResult result) {
                latch.countDown();
            }
        });
        check("首次回调到达", latch.await(5, TimeUnit.SECONDS), "");
        int before = cache.requestCount();
        cache.request("CacheMe", false, null);
        cache.request("CacheMe", false, null);
        Thread.sleep(120);
        check("TTL 内命中缓存不打接口", cache.requestCount() == before, before + " -> " + cache.requestCount());
        check("peek 可读", cache.peek("CacheMe") != null && cache.peekStats("CacheMe") != null, "");
        cache.shutdown();

        // ---------- 7. URL 组装 ----------
        CoreSettings u = new CoreSettings();
        check("默认走线上地址", "https://api.trystage.cn".equals(u.resolveBase()), u.resolveBase());
        u.baseUrl = "https://api.trystage.cn/";
        check("去尾斜杠", "https://api.trystage.cn/v1/player".equals(u.resolveBase() + "/v1/player"), u.resolveBase());

        server.stop(0);

        System.out.println();
        System.out.println("RESULT: pass=" + pass + " fail=" + fail);
        if (fail > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            System.out.println("  PASS  " + name + (detail == null || detail.isEmpty() ? "" : "   [" + detail + "]"));
        } else {
            fail++;
            System.out.println("  FAIL  " + name + (detail == null || detail.isEmpty() ? "" : "   [" + detail + "]"));
        }
    }
}

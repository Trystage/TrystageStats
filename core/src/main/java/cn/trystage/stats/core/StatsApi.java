package cn.trystage.stats.core;

import cn.trystage.stats.core.http.HttpTransport;
import cn.trystage.stats.core.json.Json;
import cn.trystage.stats.core.model.PlayerStats;

import java.io.IOException;
import java.util.Map;

/**
 * 上游接口客户端。只做一件事：给定玩家名，返回 {@link ApiResult}，永不抛异常。
 */
public final class StatsApi {

    private final CoreSettings settings;
    private final HttpTransport transport;
    private final Platform platform;

    /** 平台可以挂一个"实时 settings"引用，避免 Config 重载后这里抓着旧实例。 */
    private java.util.function.Supplier<CoreSettings> liveSettings;

    public void useLiveSettings(java.util.function.Supplier<CoreSettings> supplier) {
        this.liveSettings = supplier;
    }

    private CoreSettings current() {
        CoreSettings s = liveSettings == null ? null : liveSettings.get();
        return s == null ? settings : s;
    }


    public StatsApi(CoreSettings settings, HttpTransport transport, Platform platform) {
        this.settings = settings;
        this.transport = transport;
        this.platform = platform;
    }

    /**
     * 同步查询，必须在后台线程调用。
     */
    public ApiResult fetch(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ApiResult.of(ApiResult.Status.BAD_REQUEST, "empty name");
        }
        CoreSettings settings = current();
        String key = settings.apiKey;
        if (key == null || key.trim().isEmpty()) {
            return ApiResult.of(ApiResult.Status.NO_KEY, "api key not set");
        }

        String url = settings.playerUrl(name.trim());
        HttpTransport.Response res;
        try {
            res = transport.get(url, settings.connectTimeoutMs, settings.readTimeoutMs);
        } catch (IOException e) {
            return ApiResult.of(ApiResult.Status.NETWORK_ERROR, shortReason(e));
        } catch (RuntimeException e) {
            return ApiResult.of(ApiResult.Status.NETWORK_ERROR, shortReason(e));
        }

        ApiResult mapping = mapHttp(res.code);
        if (mapping != null) {
            return mapping;
        }

        Object root;
        try {
            root = Json.parse(res.body);
        } catch (RuntimeException e) {
            return ApiResult.of(ApiResult.Status.BAD_RESPONSE, "json: " + shortReason(e));
        }
        if (!(root instanceof Map)) {
            return ApiResult.of(ApiResult.Status.BAD_RESPONSE, "root is not object");
        }
        Map<String, Object> obj = Json.asObject(root);
        if (!Json.asBool(obj.get("success"), false)) {
            // 上游把鉴权失败也塞进 200 响应里：{"success":false,"cause":"Invalid API Key"}。
            // 不认 cause 的话所有人都会被画成"无记录"，key 过期了也看不出来。
            String cause = Json.asString(obj.get("cause"), "");
            if (cause != null && cause.toLowerCase(java.util.Locale.ROOT).contains("key")) {
                return ApiResult.of(ApiResult.Status.UNAUTHORIZED, res.code, cause);
            }
            return ApiResult.of(ApiResult.Status.NO_PLAYER, cause == null || cause.isEmpty() ? "success=false" : cause);
        }
        Map<String, Object> player = Json.asObject(obj.get("player"));
        if (player.isEmpty()) {
            return ApiResult.of(ApiResult.Status.NO_PLAYER, "player=null");
        }
        try {
            return ApiResult.ok(PlayerStats.fromPlayerObject(player, Json.asObject(obj.get("settings"))));
        } catch (RuntimeException e) {
            return ApiResult.of(ApiResult.Status.BAD_RESPONSE, "model: " + shortReason(e));
        }
    }

    /** 非 2xx 的状态码映射；返回 null 表示 2xx，可以继续解析 body。 */
    private static ApiResult mapHttp(int code) {
        if (code >= 200 && code < 300) {
            return null;
        }
        if (code == 400) {
            return ApiResult.of(ApiResult.Status.BAD_REQUEST, code, "bad request");
        }
        if (code == 401 || code == 403) {
            return ApiResult.of(ApiResult.Status.UNAUTHORIZED, code, "api key rejected");
        }
        if (code == 404) {
            return ApiResult.of(ApiResult.Status.NOT_FOUND, code, "endpoint not found");
        }
        if (code == 429) {
            return ApiResult.of(ApiResult.Status.RATE_LIMITED, code, "rate limited");
        }
        return ApiResult.of(ApiResult.Status.HTTP_ERROR, code, "http " + code);
    }

    private static String shortReason(Throwable t) {
        String m = t.getMessage();
        if (m == null || m.isEmpty()) {
            m = t.getClass().getSimpleName();
        }
        return m.length() > 80 ? m.substring(0, 80) : m;
    }
}

package cn.trystage.stats.core;

import cn.trystage.stats.core.model.PlayerStats;

/**
 * 一次查询的结果封装。所有失败路径都必须落成这里的一个状态，不允许把异常抛给渲染线程。
 */
public final class ApiResult {

    public enum Status {
        /** 200 + success=true + player 非空 */
        OK,
        /** 200 + success=false，或 player 为 null */
        NO_PLAYER,
        /** 未配置 key */
        NO_KEY,
        /** 401 / 403，key 失效 */
        UNAUTHORIZED,
        /** 400，参数非法 */
        BAD_REQUEST,
        /** 404，接口路径不存在（当前线上就是这种） */
        NOT_FOUND,
        /** 429 限流 */
        RATE_LIMITED,
        /** 其它非 2xx */
        HTTP_ERROR,
        /** 连接/读取超时、DNS 失败 */
        NETWORK_ERROR,
        /** 2xx 但 body 不是合法 JSON 结构 */
        BAD_RESPONSE
    }

    public final Status status;
    public final PlayerStats stats;
    public final int httpCode;
    public final String message;
    public final long fetchedAt;

    private ApiResult(Status status, PlayerStats stats, int httpCode, String message) {
        this.status = status;
        this.stats = stats;
        this.httpCode = httpCode;
        this.message = message == null ? "" : message;
        this.fetchedAt = System.currentTimeMillis();
    }

    public static ApiResult ok(PlayerStats stats) {
        return new ApiResult(Status.OK, stats, 200, "");
    }

    public static ApiResult of(Status status, int httpCode, String message) {
        return new ApiResult(status, null, httpCode, message);
    }

    public static ApiResult of(Status status, String message) {
        return new ApiResult(status, null, -1, message);
    }

    public boolean isOk() {
        return status == Status.OK && stats != null;
    }

    /** 网络抖动类失败：值得短 TTL 后重试，不应写进长期失败缓存。 */
    public boolean isTransient() {
        return status == Status.NETWORK_ERROR || status == Status.HTTP_ERROR || status == Status.RATE_LIMITED;
    }

    /** 该玩家确实没有数据：可以正常展示“无数据”，不需要告警日志。 */
    public boolean isNoData() {
        return status == Status.NO_PLAYER || status == Status.OK && stats == null;
    }

    @Override
    public String toString() {
        return "ApiResult{" + status + (httpCode > 0 ? " http=" + httpCode : "") + (message.isEmpty() ? "" : " " + message) + "}";
    }
}

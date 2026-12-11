package cn.trystage.stats.core;

import cn.trystage.stats.core.model.PlayerStats;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 带 TTL 的查询缓存 + 后台请求池。渲染线程只允许调 {@link #peek(String)}，永不阻塞。
 */
public final class StatsCache {

    public interface Callback {
        /** 一定在平台主线程回调。 */
        void onResult(String name, ApiResult result);
    }

    private static final class Entry {
        final ApiResult result;
        final long at;
        final boolean inFlight;
        final long requestId;

        Entry(ApiResult result, long at, boolean inFlight, long requestId) {
            this.result = result;
            this.at = at;
            this.inFlight = inFlight;
            this.requestId = requestId;
        }
    }

    private final Map<String, Entry> map = new ConcurrentHashMap<String, Entry>();
    private final StatsApi api;
    private final Platform platform;
    private final CoreSettings settings;
    private final ThreadPoolExecutor pool;
    private final AtomicInteger hits = new AtomicInteger();
    private final AtomicInteger requests = new AtomicInteger();
    private volatile long generation;
    private final AtomicInteger requestIds = new AtomicInteger();

    public StatsCache(StatsApi api, Platform platform, CoreSettings settings) {
        this.api = api;
        this.platform = platform;
        this.settings = settings;
        int threads = Math.max(1, settings.maxConcurrentRequests);
        this.pool = new ThreadPoolExecutor(threads, threads, 30L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(256),
                new ThreadFactory() {
                    private final AtomicInteger n = new AtomicInteger();

                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "trystage-stats-" + n.incrementAndGet());
                        t.setDaemon(true);
                        t.setPriority(Thread.MIN_PRIORITY + 1);
                        return t;
                    }
                },
                new ThreadPoolExecutor.DiscardOldestPolicy());
    }

    /** 只读，渲染线程安全。 */
    public ApiResult peek(String name) {
        Entry e = map.get(key(name));
        return e == null ? null : e.result;
    }

    /** 只读，渲染线程安全。 */
    public PlayerStats peekStats(String name) {
        ApiResult r = peek(name);
        return r == null ? null : r.stats;
    }

    public void request(String name) {
        request(name, false, null);
    }

    public void request(final String name, final boolean force, final Callback callback) {
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        final String k = key(name);
        long now = System.currentTimeMillis();

        Entry cur = map.get(k);
        if (!force && cur != null && cur.result != null && now - cur.at < ttlFor(cur.result)) {
            hits.incrementAndGet();
            if (callback != null) {
                dispatch(name, cur.result, callback);
            }
            return;
        }

        final long requestGeneration;
        final int requestId;
        synchronized (this) {
            Entry again = map.get(k);
            if (!force && again != null && again.inFlight) {
                return;
            }
            requestId = requestIds.incrementAndGet();
            requestGeneration = generation;
            map.put(k, new Entry(again == null ? null : again.result, again == null ? 0L : again.at, true, requestId));
        }

        try {
            pool.execute(new Runnable() {
                @Override
                public void run() {
                    requests.incrementAndGet();
                    ApiResult r = api.fetch(name);
                    synchronized (StatsCache.this) {
                        Entry current = map.get(k);
                        if (generation == requestGeneration && current != null && current.inFlight
                                && current.requestId == requestId) {
                            map.put(k, new Entry(r, System.currentTimeMillis(), false, requestId));
                        } else {
                            return;
                        }
                    }
                    if (callback != null) {
                        dispatch(name, r, callback);
                    }
                }
            });
        } catch (RejectedExecutionException e) {
            map.remove(k);
        }
    }

    public synchronized void clear() {
        generation++;
        map.clear();
    }

    public void shutdown() {
        pool.shutdownNow();
    }

    public int cachedCount() {
        return map.size();
    }

    /** 真正打到接口的次数（排除命中缓存）。测试用。 */
    public int requestCount() {
        return requests.get();
    }

    public int cacheHitCount() {
        return hits.get();
    }

    private void dispatch(final String name, final ApiResult r, final Callback cb) {
        platform.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                try {
                    cb.onResult(name, r);
                } catch (RuntimeException e) {
                    platform.log("[TrystageStats] callback failed: " + e);
                }
            }
        });
    }

    private long ttlFor(ApiResult r) {
        if (r == null) {
            return 15_000L;
        }
        // 查到过就一直留着：同一个玩家的战绩一次就够，内存里放着比反复打接口划算得多
        if (r.isOk() || r.isNoData()) {
            return Long.MAX_VALUE / 4;
        }
        if (r.isTransient()) {
            return 15_000L;
        }
        return 300_000L;
    }

    private static String key(String name) {
        return name == null ? "" : name.trim().toLowerCase(java.util.Locale.ROOT);
    }
}

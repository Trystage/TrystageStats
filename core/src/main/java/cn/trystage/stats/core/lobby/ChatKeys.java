package cn.trystage.stats.core.lobby;

import cn.trystage.stats.core.KeyStore;

import java.util.List;

/**
 * 聊天里的 key 自动抓取：服务器把 key 塞在"点击复制"里，平台负责把该行的纯文本和所有
 * 点击负载都扒成字符串，抓取规则（形状校验、去重、节流、落盘回调）都在这里。
 */
public final class ChatKeys {

    /** 抓到 key 之后怎么落盘 + 怎么通知别处（平台实现）。 */
    public interface Sink {
        void save(String key);
    }

    /** 抓到 key 后的附加动作（清缓存、重查名单之类）；可以为 null。 */
    public interface AfterCapture {
        void run(String key);
    }

    private final KeyStore store;
    private final Sink sink;
    private AfterCapture afterCapture;

    public ChatKeys(KeyStore store, Sink sink) {
        this.store = store;
        this.sink = sink;
    }

    public KeyStore store() {
        return store;
    }

    public void setAfterCapture(AfterCapture afterCapture) {
        this.afterCapture = afterCapture;
    }

    /**
     * 按顺序尝试候选字符串（通常是：整行纯文本 → 各层点击负载），第一个能解析出 key 的生效。
     *
     * @return 这次是否真的写入了一个新 key
     */
    public boolean onChatValues(List<String> values) {
        if (values == null || values.isEmpty()) {
            return false;
        }
        for (String value : values) {
            if (value == null || value.isEmpty()) {
                continue;
            }
            if (store.acceptChatLine(value)) {
                persist();
                return true;
            }
        }
        return false;
    }

    private void persist() {
        String key = store.get();
        Sink writer = sink;
        if (writer != null) {
            writer.save(key);
        }
        AfterCapture after = afterCapture;
        if (after != null) {
            after.run(key);
        }
    }
}

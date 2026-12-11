package cn.trystage.stats.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * API key 管理。key 永远不写死，取值优先级：
 *
 * <ol>
 *   <li>配置文件里已经存的 key</li>
 *   <li>游戏内 {@code /tvs key <uuid>} 手动设置</li>
 *   <li>聊天里出现 {@code /api new} 的回显 —— 自动抓取并持久化</li>
 *   <li>服务端 plugin message 下发（平台层直接调 {@link #set(String, boolean)}）</li>
 * </ol>
 *
 * 第 3 条是关键：服务器侧一执行 {@code /api new}，模组就把新 key 收进兜里，用户不用手抄。
 */
public final class KeyStore {

    /** 持久化回调，平台层实现成写自己的配置文件。 */
    public interface Persist {
        void save(String key);
    }

    private static final Pattern UUID = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    private static final Pattern HINT = Pattern.compile(
            "(?i)(api[ _-]?key|apikey|\\bkey\\b|密钥|令牌)");
    private static final Pattern PLACEHOLDER = Pattern.compile("(?i)^(?:key|<key>|\\{key}|\\[key])$");
    private static final Pattern COLOR = Pattern.compile("\\u00a7[0-9a-fk-orA-FK-OR]");

    private volatile String key = "";
    private volatile Persist persist;
    private volatile long lastCaptureAt;

    public KeyStore(String initial) {
        if (initial != null) {
            this.key = normalize(initial);
        }
    }

    /**
     * 把粘贴进来的东西洗成 key：去掉颜色码、尖括号/花括号/引号/空白，只留字母数字和连字符。
     *
     * <p>玩家常常是从 {@code <click:copy_to_clipboard:...>} 里手选、或者连着引号一起粘，
     * 直接丢进 URL 就是 401，所以入库前统一洗一遍。
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = COLOR.matcher(raw).replaceAll("");
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean keep = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z') || c == '-';
            if (keep) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public void setPersist(Persist persist) {
        this.persist = persist;
    }

    public String get() {
        return key;
    }

    public boolean has() {
        return !key.isEmpty();
    }

    public void set(String newKey, boolean save) {
        String k = normalize(newKey);
        if (!k.isEmpty() && !UUID.matcher(k).matches()) {
            return;
        }
        this.key = k;
        if (save && persist != null) {
            persist.save(k);
        }
    }

    /** 最近一次自动抓取的时间戳，平台层可用来提示“已从 /api new 更新 key”。 */
    public long lastCaptureAt() {
        return lastCaptureAt;
    }

    /**
     * 喂一条聊天原文。命中 key 就写入并返回 true。
     *
     * <p>识别规则：去掉颜色码后，行内含 key 关键词 <b>且</b> 含 UUID 形态字符串，取最后一个 UUID。
     * 这样既能吃 {@code [API] new key: xxxx-...}，也能吃 {@code 你的 API Key 是 xxxx-...}。
     */
    public boolean acceptChatLine(String plainLine) {
        if (plainLine == null || plainLine.isEmpty()) {
            return false;
        }
        String line = COLOR.matcher(plainLine).replaceAll("");
        if (!HINT.matcher(line).find()) {
            return false;
        }
        Matcher m = UUID.matcher(line);
        String found = null;
        while (m.find()) {
            found = m.group();
        }
        if (found == null || !UUID.matcher(found).matches()) {
            return false;
        }
        if (found.equalsIgnoreCase(key)) {
            return false;
        }
        set(found, true);
        lastCaptureAt = System.currentTimeMillis();
        return true;
    }
}

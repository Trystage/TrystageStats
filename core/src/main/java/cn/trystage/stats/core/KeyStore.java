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
    /**
     * key 的合法形态：老式 UUID，或 {@code try-}/{@code key-}/{@code api-} 前缀的长 token
     * （服务端现在发的是 {@code try-xxxx} 这种，不是 UUID）。
     */
    private static final Pattern TOKEN = Pattern.compile(
            "(?i)(?:[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
                    + "|(?:try|key|api)[-_][A-Za-z0-9]{16,})");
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
        if (!k.isEmpty() && !isKeyShape(k)) {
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

    /** 这段文本本身是不是一个完整 key（洗过之后整串匹配）。 */
    public static boolean isKeyShape(String s) {
        return s != null && !s.isEmpty() && TOKEN.matcher(s.trim()).matches();
    }

    /**
     * 从任意文本里抠 key：行内有"密钥/key/api key"关键词时取最后一个 token；
     * 整行本身就是一串 key（点击复制 payload 常见）时直接返回它。
     */
    public static String extractKey(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        String line = COLOR.matcher(text).replaceAll("");
        String trimmed = line.trim();
        if (isKeyShape(trimmed)) {
            return normalize(trimmed);
        }
        if (!HINT.matcher(line).find()) {
            return null;
        }
        Matcher m = TOKEN.matcher(line);
        String found = null;
        while (m.find()) {
            found = m.group();
        }
        return found == null ? null : normalize(found);
    }

    /**
     * 喂一条聊天原文。命中 key 就写入并返回 true。
     *
     * <p>识别规则：行内带 key 关键词 <b>且</b> 带合法 token（UUID 或 {@code try-} 前缀），取最后一个。
     */
    public boolean acceptChatLine(String plainLine) {
        String found = extractKey(plainLine);
        if (found == null || found.isEmpty() || found.equalsIgnoreCase(key)) {
            return false;
        }
        set(found, true);
        lastCaptureAt = System.currentTimeMillis();
        return true;
    }
}

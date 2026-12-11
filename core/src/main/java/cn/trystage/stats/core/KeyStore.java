package cn.trystage.stats.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** API key management and chat capture. */
public final class KeyStore {

    public interface Persist {
        void save(String key);
    }

    private static final Pattern TOKEN = Pattern.compile(
            "(?i)(?:[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
                    + "|(?:try|key|api)[-_][A-Za-z0-9]{16,})");
    private static final Pattern HINT = Pattern.compile(
            "(?i)(api[ _-]?key|apikey|\\bkey\\b|密钥|令牌)");
    private static final Pattern COLOR = Pattern.compile("\\u00a7[0-9a-fk-orA-FK-OR]");

    private volatile String key = "";
    private volatile Persist persist;
    private volatile long lastCaptureAt;

    public KeyStore(String initial) {
        if (initial != null) {
            this.key = normalize(initial);
        }
    }

    /** Remove formatting and surrounding punctuation from a pasted key. */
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

    public long lastCaptureAt() {
        return lastCaptureAt;
    }

    public String get() {
        return key;
    }

    public boolean has() {
        return !key.isEmpty();
    }

    public void set(String raw, boolean persistNow) {
        String normalized = normalize(raw);
        if (!normalized.isEmpty() && !isKeyShape(normalized)) {
            return;
        }
        key = normalized;
        Persist writer = persist;
        if (persistNow && writer != null) {
            writer.save(normalized);
        }
    }

    public static boolean isKeyShape(String s) {
        return s != null && TOKEN.matcher(s).matches();
    }

    public static String extractKey(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String line = COLOR.matcher(text).replaceAll("").trim();
        if (isKeyShape(line)) {
            return normalize(line);
        }
        if (!HINT.matcher(line).find()) {
            return "";
        }
        Matcher matcher = TOKEN.matcher(line);
        String found = "";
        while (matcher.find()) {
            found = matcher.group();
        }
        return found;
    }

    public boolean acceptChatLine(String plainLine) {
        if (plainLine == null || plainLine.isEmpty()) {
            return false;
        }
        String captured = extractKey(plainLine);
        if (captured.isEmpty() || captured.equalsIgnoreCase(key)) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (now - lastCaptureAt < 1_000L) {
            return false;
        }
        lastCaptureAt = now;
        set(captured, true);
        return true;
    }
}

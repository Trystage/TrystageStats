package cn.trystage.stats.core.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 基于 {@link HttpURLConnection} 的默认实现。零第三方依赖，1.7.10 起所有目标版本都能用。
 */
public final class JdkHttpTransport implements HttpTransport {

    public static final String USER_AGENT = "TrystageStats/1.0";
    private static final int MAX_BODY_BYTES = 512 * 1024;

    @Override
    public Response get(String url, int connectTimeoutMs, int readTimeoutMs) throws IOException {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setInstanceFollowRedirects(false);
            conn.setUseCaches(false);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Accept-Encoding", "identity");
            conn.setRequestProperty("User-Agent", USER_AGENT);

            int code = conn.getResponseCode();
            InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            return new Response(code, readAll(in));
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                int keep = Math.min(n, MAX_BODY_BYTES - total);
                if (keep <= 0) {
                    break;
                }
                out.write(buf, 0, keep);
                total += keep;
                if (total >= MAX_BODY_BYTES) {
                    break;
                }
            }
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            try {
                in.close();
            } catch (IOException ignored) {
                // 关流失败不影响结果
            }
        }
    }
}

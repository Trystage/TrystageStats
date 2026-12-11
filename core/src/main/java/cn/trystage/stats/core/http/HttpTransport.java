package cn.trystage.stats.core.http;

import java.io.IOException;

/**
 * HTTP 传输层抽象。core 只依赖这个接口，平台模块可以换成 OkHttp / java.net.http 等实现。
 */
public interface HttpTransport {

    Response get(String url, int connectTimeoutMs, int readTimeoutMs) throws IOException;

    final class Response {
        public final int code;
        public final String body;

        public Response(int code, String body) {
            this.code = code;
            this.body = body == null ? "" : body;
        }

        @Override
        public String toString() {
            return "HTTP " + code + " (" + body.length() + " chars)";
        }
    }
}

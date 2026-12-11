package cn.trystage.stats.fabric1201;

import net.minecraft.text.ClickEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * 聊天抓 key：玩家执行 {@code /api new}，服务器把 key 塞在聊天里发回来。
 * 按顺序喂给 core 的 {@link cn.trystage.stats.core.lobby.ChatKeys#onChatValues(List)}：
 * 整行纯文本 → 各层"点击复制"负载。整段 click 解析包 {@code catch (Throwable)}，
 * 映射对不上只丢这一次，不影响聊天显示。
 */
final class ChatCapture {

    private ChatCapture() {
    }

    static void accept(String line) {
        if (line == null || line.isEmpty()) {
            return;
        }
        List<String> values = new ArrayList<String>(1);
        values.add(line);
        ClientRuntime.CHAT_KEYS.onChatValues(values);
    }

    static void acceptText(Text message) {
        if (message == null) {
            return;
        }
        List<String> values = new ArrayList<String>(4);
        values.add(message.getString());
        collectClickValues(message, values, 0);
        ClientRuntime.CHAT_KEYS.onChatValues(values);
    }

    private static void collectClickValues(Text text, List<String> out, int depth) {
        if (text == null || depth > 6) {
            return;
        }
        try {
            Style style = text.getStyle();
            ClickEvent click = style == null ? null : style.getClickEvent();
            if (click != null) {
                String v = click.getValue();
                if (v != null && !v.isEmpty()) {
                    out.add(v);
                }
            }
        } catch (Throwable ignored) {
            // 映射对不上就这一层跳过
        }
        for (Text child : text.getSiblings()) {
            collectClickValues(child, out, depth + 1);
        }
    }
}

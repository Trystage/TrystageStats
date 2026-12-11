package cn.trystage.stats.fabric1211;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;

/**
 * 从聊天里抓 API key 候选值。
 *
 * <p>key 往往藏在「点击复制」的 {@link ClickEvent} 里，{@code getString()} 看不到，
 * 所以这里除了整行文本，还会递归翻 {@link Style#getClickEvent()}；整段包
 * {@code catch (Throwable)}——映射对不上时只会抛 {@link NoSuchMethodError}，兜住就不影响聊天。
 */
final class ChatCapture {

    /** 递归层数上限，防止畸形消息把栈吃穿。 */
    private static final int MAX_DEPTH = 6;

    private ChatCapture() {
    }

    static void accept(Component message) {
        List<String> values = new ArrayList<>();
        values.add(message.getString());
        collect(message, 0, values);
        ClientRuntime.CHAT_KEYS.onChatValues(values);
    }

    private static void collect(Component component, int depth, List<String> out) {
        if (component == null || depth > MAX_DEPTH) {
            return;
        }
        try {
            Style style = component.getStyle();
            ClickEvent click = style == null ? null : style.getClickEvent();
            if (click instanceof ClickEvent.CopyToClipboard copy) {
                out.add(copy.value());
            } else if (click instanceof ClickEvent.RunCommand run) {
                out.add(run.command());
            } else if (click instanceof ClickEvent.SuggestCommand suggest) {
                out.add(suggest.command());
            }
        } catch (Throwable ignored) {
            // 映射对不上（dev=official 名、线上=SRG）时 getStyle() 会抛 NoSuchMethodError，这里兜住。
            return;
        }
        for (Component sibling : component.getSiblings()) {
            collect(sibling, depth + 1, out);
        }
    }
}

package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.KeyStore;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 聊天里出现 {@code /api new} 的回显时，自动把 key 收进配置。
 *
 * <p>平台只负责"能从哪里拿字"：可见文字 {@code getString()}，以及"点击复制"里的 payload
 * {@code Style.getClickEvent().getValue()}。哪串算 key、怎么去重、怎么落盘，全在 core 的
 * {@code ChatKeys} 里。
 *
 * <p>翻 Style 的整段包在 {@code catch (Throwable)} 里：1.20.1 的 dev 运行时是 official 名字、
 * 线上是 SRG，万一映射错配（比如把 reobf 的 jar 塞进 dev 跑），这里只会抛
 * {@code NoSuchMethodError}，被兜住，绝不把聊天监听打断。
 */
final class ChatKeyCapture {

    /** 组件树最多翻几层，防恶意外暴。 */
    private static final int MAX_DEPTH = 6;

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        Component message = event.getMessage();
        if (message == null) {
            return;
        }
        List<String> values = new ArrayList<String>(4);
        values.add(message.getString());
        scanClick(message, 0, values);
        ClientRuntime.CHAT_KEYS.onChatValues(values);
    }

    /** 递归收集组件树里的 click payload；任何映射/版本差异都当没找到。 */
    private static void scanClick(Component c, int depth, List<String> out) {
        if (c == null || depth > MAX_DEPTH) {
            return;
        }
        String hit = clickValue(c);
        if (hit != null && !hit.isEmpty()) {
            out.add(hit);
        }
        for (Component sib : c.getSiblings()) {
            scanClick(sib, depth + 1, out);
        }
    }

    private static String clickValue(Component c) {
        try {
            Style style = c.getStyle();
            if (style == null) {
                return null;
            }
            ClickEvent click = style.getClickEvent();
            if (click == null) {
                return null;
            }
            return KeyStore.extractKey(click.getValue());
        } catch (Throwable ignored) {
            // NoSuchMethodError / NoClassDefFoundError 之类：这个运行时上翻不了 payload，静默放弃
            return null;
        }
    }
}

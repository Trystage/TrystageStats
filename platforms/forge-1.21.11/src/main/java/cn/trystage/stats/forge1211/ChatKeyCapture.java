package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.KeyStore;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.SystemMessageReceivedEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 聊天里出现 {@code /api new} 的回显时，自动把 key 收进配置（1.21.11）。
 *
 * <p>1.21.11 的 {@link ClickEvent} 是带子类型的接口，复制 payload 在
 * {@code ClickEvent.CopyToClipboard} 里。挑哪段算 key、去重、落盘都在 core 的 {@code ChatKeys}；
 * 翻 Style 的整段包 {@code catch (Throwable)}，映射对不上也不会打断聊天监听。
 *
 * <p>1.21.1 起 {@code ClientChatReceivedEvent.BUS} 这条父总线不再派发：系统消息走
 * {@link SystemMessageReceivedEvent}，玩家消息走 {@code ClientChatReceivedEvent.Player}。
 * 两边都订，才收得到“你的 API key 是 …”这种系统行。
 */
final class ChatKeyCapture {

    private static final int MAX_DEPTH = 6;
    private static int seen;

    static void install() {
        SystemMessageReceivedEvent.BUS.addListener((SystemMessageReceivedEvent event) -> {
            if (!event.isOverlay()) {
                onChat(event.getMessage(), true);
            }
        });
        ClientChatReceivedEvent.Player.BUS.addListener(
                (ClientChatReceivedEvent.Player event) -> onChat(event.getMessage(), false));
    }

    private static void onChat(Component message, boolean system) {
        if (message == null) {
            return;
        }
        List<String> values = new ArrayList<String>(4);
        values.add(message.getString());
        scanClick(message, 0, values);
        if (seen < 10) {
            seen++;
            System.out.println("[trystagestats][dbg] key scan system=" + system
                    + " raw=" + message.getString() + " values=" + values);
        }
        ClientRuntime.CHAT_KEYS.onChatValues(values);
    }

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
            if (click instanceof ClickEvent.CopyToClipboard) {
                return KeyStore.extractKey(((ClickEvent.CopyToClipboard) click).value());
            }
            if (click instanceof ClickEvent.RunCommand) {
                return KeyStore.extractKey(((ClickEvent.RunCommand) click).command());
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
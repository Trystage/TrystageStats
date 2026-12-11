package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.KeyStore;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 聊天里出现 {@code /api new} 的回显时，自动把 key 收进配置。
 *
 * <p>服务器那边的回显是 {@code 密钥创建成功: <click:copy_to_clipboard:{key}>{key}</click>}，
 * 点一下能复制，但没人愿意手抄 36 位 UUID，所以这里直接抓。
 * 识别逻辑在 core 的 {@link KeyStore#acceptChatLine(String)}，规则是"有密钥/key 关键词 + UUID 形态"。
 */
final class ChatKeyCapture {

    private final KeyStore keys = new KeyStore("");

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        Component message = event.getMessage();
        if (message == null) {
            return;
        }
        KeyText keyText = new KeyText();
        collect(message, keyText);
        if (!keys.acceptChatLine(message.getString() + " " + keyText.value)) {
            return;
        }
        String key = keys.get();
        StatsConfig.setApiKey(key);
        StatsConfig.save();
        ClientRuntime.SETTINGS.apiKey = key;
        ClientRuntime.CACHE.clear();
        WhoTracker.refreshAll();
    }

    private static void collect(Component component, KeyText text) {
        if (component == null) {
            return;
        }
        Style style = component.getStyle();
        ClickEvent click = style.getClickEvent();
        if (click != null && click.getAction() == ClickEvent.Action.COPY_TO_CLIPBOARD) {
            text.value.append(' ').append(click.getValue());
        }
        HoverEvent hover = style.getHoverEvent();
        if (hover != null) {
            Component tooltip = hover.getValue(HoverEvent.Action.SHOW_TEXT);
            if (tooltip != null && tooltip != component) {
                text.value.append(' ').append(tooltip.getString());
                collect(tooltip, text);
            }
        }
        for (Component sibling : component.getSiblings()) {
            collect(sibling, text);
        }
    }

    private static final class KeyText {
        final StringBuilder value = new StringBuilder();
    }
}

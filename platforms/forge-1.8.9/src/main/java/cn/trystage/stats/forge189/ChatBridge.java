package cn.trystage.stats.forge189;

import net.minecraft.util.ChatStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.8.9 的聊天桥：presence 行交给 core，key 抓取把「整行文本 + 悬浮文本 + 点击负载」都喂给 ChatKeys。
 *
 * <p>1.8.9 的服务器经常把 key 直接写成彩色文本（不在 click 里），所以整行纯文本必须排在候选第一位。
 */
final class ChatBridge {

    /** 调试日志只打这么多行，免得刷屏。 */

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.message == null) {
            return;
        }
        String line = event.message.getUnformattedText();
        if (line == null) {
            return;
        }
        ClientRuntime.session.onChatLine(line, true);

        List<String> values = new ArrayList<>();
        values.add(line);
        collectValues(event.message, values, 0);
        boolean captured = ClientRuntime.chatKeys.onChatValues(values);
        if (captured) {
            notifyCaptured();
        }
    }

    /** 抓到 key 就在聊天栏回一句，免得主人不知道到底存没存上。 */
    private static void notifyCaptured() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer == null) {
                return;
            }
            String key = ClientRuntime.settings == null ? "" : ClientRuntime.settings.apiKey;
            String shown = key.length() <= 4 ? key : "…" + key.substring(key.length() - 4);
            mc.thePlayer.addChatMessage(new ChatComponentText("§a[TrystageStats] 已保存 API 密钥 " + shown));
        } catch (Throwable ignored) {
            // 提示失败不影响主流程
        }
    }

    private static void collectValues(IChatComponent component, List<String> out, int depth) {
        if (component == null || depth > 8) {
            return;
        }
        try {
            ChatStyle style = component.getChatStyle();
            if (style != null) {
                if (style.getChatClickEvent() != null) {
                    String value = style.getChatClickEvent().getValue();
                    if (value != null && !value.isEmpty()) {
                        out.add(value);
                    }
                }
                // 1.8.9 的 key 也常塞在「悬浮显示」里（"点击复制" 的 tooltip）
                if (style.getChatHoverEvent() != null) {
                    Object hovered = style.getChatHoverEvent().getValue();
                    if (hovered instanceof IChatComponent) {
                        String text = ((IChatComponent) hovered).getUnformattedText();
                        if (text != null && !text.isEmpty()) {
                            out.add(text);
                        }
                    }
                }
            }
            for (Object sibling : component.getSiblings()) {
                if (sibling instanceof IChatComponent) {
                    collectValues((IChatComponent) sibling, out, depth + 1);
                }
            }
        } catch (Throwable ignored) {
            // 映射对不上时也不能打断聊天监听
        }
    }
}

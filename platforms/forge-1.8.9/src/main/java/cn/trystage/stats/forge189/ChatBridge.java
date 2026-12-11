package cn.trystage.stats.forge189;

import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/** Chat bridge for 1.8.9: presence lines and click-payload key capture both live in core. */
final class ChatBridge {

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
        collectValues(event.message, values, 0);
        if (!values.isEmpty()) {
            ClientRuntime.chatKeys.onChatValues(values);
        }
    }

    private static void collectValues(IChatComponent component, List<String> out, int depth) {
        if (component == null || depth > 8) {
            return;
        }
        try {
            ChatStyle style = component.getChatStyle();
            if (style != null && style.getChatClickEvent() != null) {
                String value = style.getChatClickEvent().getValue();
                if (value != null && !value.isEmpty()) {
                    out.add(value);
                }
            }
            for (Object sibling : component.getSiblings()) {
                if (sibling instanceof IChatComponent) {
                    collectValues((IChatComponent) sibling, out, depth + 1);
                }
            }
        } catch (Throwable ignored) {
            // mapping mismatch must never break the chat listener
        }
    }
}

package cn.trystage.stats.fabric263.mixin;

import cn.trystage.stats.fabric263.ChatEvents;
import cn.trystage.stats.core.lobby.ServerText;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 截服务器系统消息（26.3 的入口是 {@code ChatComponent#addServerSystemMessage}）：
 * 先把原文翻成人话，再交给 LobbySession 解析 /who 与进出消息。
 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @Inject(method = "addServerSystemMessage", at = @At("HEAD"))
    private void trystagestats$onSystemMessage(Component message, CallbackInfo ci) {
        if (message == null) {
            return;
        }
        String raw = message.getString();
        String friendly = ServerText.friendly(raw);
        if (friendly != null) {
            ChatEvents.onMessage(Component.literal(friendly), true);
            return;
        }
        ChatEvents.onMessage(message, true);
    }
}
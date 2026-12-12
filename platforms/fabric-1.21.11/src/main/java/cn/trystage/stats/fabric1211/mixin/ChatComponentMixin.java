package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.core.lobby.ServerText;
import cn.trystage.stats.fabric1211.ChatEvents;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 聊天栏加消息时：喂给 LobbySession（名单 / join-leave）并顺手抓 API key。
 *
 * <p>1.21.11 的系统消息走三参重载 {@code addMessage(Component, MessageSignature, GuiMessageTag)}
 * （{@code ChatListener} 直接调它，一参重载只是转调），所以挂三参；挂一参会一条系统消息都收不到。
 *
 * <p>服务器有时直接把翻译 key 当正文发（客户端 lang 里没有就原样显示），这里把认识的 key
 * 换成中文，省得聊天栏出现 {@code player-key-replaced} 这种看不懂的行。
 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void trystagestats$onMessage(Component message, MessageSignature signature, GuiMessageTag tag,
                                         CallbackInfo ci) {
        if (message == null) {
            return;
        }
        String raw = message.getString();
        String friendly = ServerText.friendly(raw);
        if (friendly != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui != null) {
                mc.gui.getChat().addMessage(Component.literal(friendly));
            }
            ci.cancel();
            return;
        }
        ChatEvents.onMessage(message, signature == null);
    }
}

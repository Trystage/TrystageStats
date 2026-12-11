package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.ChatCapture;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 聊天栏加消息时顺手看一眼是不是 API key（替代 fabric-api 的 ClientReceiveMessageEvents）。 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"))
    private void trystagestats$captureKey(Component message, CallbackInfo ci) {
        ChatCapture.accept(message.getString());
    }
}

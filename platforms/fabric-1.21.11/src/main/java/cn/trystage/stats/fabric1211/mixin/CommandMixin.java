package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.CommandHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端命令：命令以 overlay / moveui / levelhead / tvs 开头就本地处理并取消发包。
 *
 * <p>不依赖 fabric-api 的 {@code ClientCommandRegistrationCallback}，也不用改客户端的
 * Brigadier dispatcher——只截"发命令"这一步，最省事也最稳。
 */
@Mixin(ClientPacketListener.class)
public abstract class CommandMixin {

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void trystagestats$localCommand(String command, CallbackInfo ci) {
        if (CommandHandler.handle(command)) {
            ci.cancel();
        }
    }
}

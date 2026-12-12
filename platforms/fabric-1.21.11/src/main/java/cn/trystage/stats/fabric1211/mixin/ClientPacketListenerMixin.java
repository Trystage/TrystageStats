package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.ClientCommandTree;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 服务端命令树一到，就把我们自己的根命令挂进同一个 dispatcher，这样聊天栏能 Tab 补全。
 */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Inject(method = "handleCommands", at = @At("TAIL"))
    private void trystagestats$installClientCommands(ClientboundCommandsPacket packet, CallbackInfo ci) {
        ClientCommandTree.install(((ClientPacketListener) (Object) this).getCommands());
    }
}

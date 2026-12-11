package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.NetWatcher;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 客户端 tick：看连接对象进出服务器（替代 fabric-api 的 join/disconnect 事件）。 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void trystagestats$tick(CallbackInfo ci) {
        NetWatcher.tick();
    }
}

package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.OnlinePlayers;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 客户端 tick 驱动：每秒把在线玩家灌进缓存（替代 fabric-api 的 END_CLIENT_TICK）。 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void trystagestats$tick(CallbackInfo ci) {
        OnlinePlayers.tick();
    }
}

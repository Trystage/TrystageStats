package cn.trystage.stats.fabric1201.mixin;

import cn.trystage.stats.fabric1201.LevelHead;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric 侧没有名牌渲染事件，唯一干净的挂点是 {@code EntityRenderer#render} 的开头：
 * 此时矩阵已经平移到实体脚底，直接往上抬一截画字即可。
 *
 * <p>挂 HEAD 而不是改原版名牌逻辑：原版那块代码在 1.20.1 里是 {@code renderLabelIfPresent}，
 * 参数和内部结构跨版本漂移大，HEAD 的签名反而稳定。
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void trystagestats$levelHead(Entity entity, float yaw, float tickDelta,
                                         MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                         int light, CallbackInfo ci) {
        LevelHead.draw(entity, matrices, vertexConsumers, light);
    }
}

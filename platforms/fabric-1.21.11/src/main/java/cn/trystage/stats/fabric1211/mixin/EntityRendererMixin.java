package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.LevelHead;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@code EntityRenderer#submit} 结尾补一个名字牌提交任务。
 * 挂结尾而不是改 {@code submitNameTag}：原版逻辑一行不动，我们只是多提交一条。
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(method = "submit", at = @At("TAIL"))
    private void trystagestats$levelHead(EntityRenderState state, PoseStack pose,
                                         SubmitNodeCollector collector, CameraRenderState camera,
                                         CallbackInfo ci) {
        LevelHead.draw(state, pose, collector, camera);
    }
}

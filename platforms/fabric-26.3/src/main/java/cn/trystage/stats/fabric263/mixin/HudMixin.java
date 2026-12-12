package cn.trystage.stats.fabric263.mixin;

import cn.trystage.stats.fabric263.HudOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3 的 HUD：{@code Hud#extractRenderState(GuiGraphicsExtractor, DeltaTracker)} 是整块 HUD 的出图入口，
 * 在它结尾接一层，面板就画在原生 HUD 之上。
 */
@Mixin(Hud.class)
public abstract class HudMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void trystagestats$hud(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        HudOverlay.render(graphics);
    }
}
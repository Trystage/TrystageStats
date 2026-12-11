package cn.trystage.stats.fabric1211.mixin;

import cn.trystage.stats.fabric1211.HudOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在 {@code Gui#render} 结尾画战绩面板，等价于 Forge 侧的 {@code AddGuiOverlayLayersEvent}。 */
@Mixin(Gui.class)
public abstract class GuiMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void trystagestats$hud(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        HudOverlay.render(graphics);
    }
}

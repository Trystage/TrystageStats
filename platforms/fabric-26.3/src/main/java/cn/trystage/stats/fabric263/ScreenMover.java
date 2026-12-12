package cn.trystage.stats.fabric263;

import net.minecraft.client.Minecraft;

/**
 * 26.3 的 GUI 状态搬到了 {@code Gui#screen()}，且该平台暂未接 LWJGL 拖动输入，
 * 这里保留调用点，拖动逻辑先停用（/overlay x y 仍可精确定位）。
 */
final class ScreenMover {

    private ScreenMover() {
    }

    static void poll(Minecraft mc) {
    }
}
package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.CoreSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;

/** 1.8.9  LWJGL2  {@link Mouse} */
final class ScreenMover {

    private boolean wasDown;
    private boolean dragging;
    private int grabX;
    private int grabY;

    private ScreenMover() {
    }

    static void poll(Minecraft mc) {
        if (HudOverlay.boundsW() <= 0 || HudOverlay.boundsH() <= 0) {
            return;
        }
        INSTANCE.tick(mc);
    }

    private static final ScreenMover INSTANCE = new ScreenMover();

    private void tick(Minecraft mc) {
        CoreSettings s = ClientRuntime.settings;
        if (s == null) {
            return;
        }
        ScaledResolution res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int mx = Mouse.getX() * res.getScaledWidth() / mc.displayWidth;
        int my = res.getScaledHeight() - Mouse.getY() * res.getScaledHeight() / mc.displayHeight - 1;
        boolean down = Mouse.isButtonDown(0);

        if (down && !wasDown && inside(mx, my)) {
            dragging = true;
            grabX = mx - s.hudX;
            grabY = my - s.hudY;
        }
        if (dragging && down) {
            s.hudX = mx - grabX;
            s.hudY = my - grabY;
        }
        if (!down && wasDown && dragging) {
            StatsConfig.setPosition(s.hudX, s.hudY);
        }
        dragging = down && dragging;
        wasDown = down;
    }

    private boolean inside(int mx, int my) {
        int x = HudOverlay.boundsX();
        int y = HudOverlay.boundsY();
        return mx >= x && mx <= x + HudOverlay.boundsW()
                && my >= y && my <= y + HudOverlay.boundsH();
    }
}

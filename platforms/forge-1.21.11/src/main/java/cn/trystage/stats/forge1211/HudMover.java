package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.client.event.ScreenEvent;

/**
 * 聊天栏打开时拖面板（1.21.11）：逻辑与 1.20.1 一致，只换成 BUS 订阅。
 * 按住右下角 = 缩放；按住其他位置 = 挪位置（带吸附）；松手才落盘。
 */
final class HudMover {

    private boolean dragging;
    private boolean resizing;
    private double grabX;
    private double grabY;
    private double anchorX;
    private double anchorY;
    private double startDist;
    private float startScale;
    private String snapAnchor;

    static void install() {
        HudMover mover = new HudMover();
        ScreenEvent.MouseButtonPressed.Pre.BUS.addListener(mover::onPress);
        ScreenEvent.MouseDragged.Pre.BUS.addListener(mover::onDrag);
        ScreenEvent.MouseButtonReleased.Pre.BUS.addListener(mover::onRelease);
    }

    private void onPress(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0 || !(event.getScreen() instanceof ChatScreen)) {
            return;
        }
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.overlay || !inside(event.getMouseX(), event.getMouseY())) {
            return;
        }
        if (insideCorner(event.getMouseX(), event.getMouseY())) {
            resizing = true;
            anchorX = HudOverlay.boundsX;
            anchorY = HudOverlay.boundsY;
            startScale = OverlayGeometry.clampScale(s.hudScale);
            startDist = Math.hypot(event.getMouseX() - anchorX, event.getMouseY() - anchorY);
            if (startDist < 0.5) {
                startDist = 0.5;
            }
            return;
        }
        if (!"free".equals(s.hudAnchor)) {
            s.hudX = HudOverlay.boundsX;
            s.hudY = HudOverlay.boundsY;
            s.hudAnchor = "free";
        }
        dragging = true;
        snapAnchor = null;
        grabX = event.getMouseX() - s.hudX;
        grabY = event.getMouseY() - s.hudY;
    }

    private void onDrag(ScreenEvent.MouseDragged.Pre event) {
        if (resizing) {
            CoreSettings s = ClientRuntime.SETTINGS;
            double dist = Math.hypot(event.getMouseX() - anchorX, event.getMouseY() - anchorY);
            s.hudScale = OverlayGeometry.clampScale((float) (startScale * dist / startDist));
            return;
        }
        if (!dragging) {
            return;
        }
        CoreSettings s = ClientRuntime.SETTINGS;
        double titleX = Math.max(0, event.getMouseX() - grabX);
        double titleY = Math.max(0, event.getMouseY() - grabY);
        Minecraft mc = Minecraft.getInstance();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        int[] axes = OverlayGeometry.snapAxes(titleX, titleY, screenW, screenH);
        snapAnchor = OverlayGeometry.anchorName(axes[0], axes[1]);
        s.hudX = axes[0] > 0 ? (int) Math.round(OverlayGeometry.axisX(axes[0], screenW))
                : (int) Math.round(titleX);
        s.hudY = axes[1] > 0 ? (int) Math.round(OverlayGeometry.axisY(axes[1], screenH))
                : (int) Math.round(titleY);
    }

    private void onRelease(ScreenEvent.MouseButtonReleased.Pre event) {
        if (resizing) {
            resizing = false;
            StatsConfig.setScale(ClientRuntime.SETTINGS.hudScale);
            return;
        }
        if (!dragging) {
            return;
        }
        dragging = false;
        CoreSettings s = ClientRuntime.SETTINGS;
        StatsConfig.setPosition(s.hudX, s.hudY);
        StatsConfig.setAnchor(snapAnchor != null ? snapAnchor : "free");
        snapAnchor = null;
    }

    private static boolean inside(double mx, double my) {
        int x = HudOverlay.boundsX;
        int y = HudOverlay.boundsY;
        int w = HudOverlay.boundsW;
        int h = HudOverlay.boundsH;
        if (w <= 0 || h <= 0) {
            return false;
        }
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static boolean insideCorner(double mx, double my) {
        int x = HudOverlay.boundsX;
        int y = HudOverlay.boundsY;
        int w = HudOverlay.boundsW;
        int h = HudOverlay.boundsH;
        return mx >= x + w - OverlayGeometry.CORNER_GRAB && mx <= x + w
                && my >= y + h - OverlayGeometry.CORNER_GRAB && my <= y + h;
    }
}

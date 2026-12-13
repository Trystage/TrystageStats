package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import org.lwjgl.glfw.GLFW;

/**
 * 聊天栏里拖面板：按住面板 = 挪位置（拖动中吸附轴线），按住右下角 = 径向缩放。
 *
 * <p>不挂鼠标事件 mixin：每帧画 HUD 时用 GLFW 轮询左键状态，聊天栏开着时鼠标本来就有光标、
 * 不被 GLFW 捕获，轮询到的坐标正好是 GUI 坐标。逻辑与 Forge 模块一致。
 */
final class ScreenMover {

    private static boolean dragging;
    private static boolean resizing;
    private static boolean wasDown;
    private static double grabX;
    private static double grabY;
    private static double anchorX;
    private static double anchorY;
    private static double startDist;
    private static float startScale;
    private static String snapAnchor;

    private ScreenMover() {
    }

    /** 每帧调用（HUD 渲染时），落在聊天栏里的鼠标操作在这里被吃掉。 */
    static boolean dragScreen(Minecraft mc) {
        return mc.screen instanceof ChatScreen && cn.trystage.stats.fabric1211.oneconfig.OneConfigCompat.hud() == null;
    }

    static void poll(Minecraft mc) {
        if (!dragScreen(mc)) {
            wasDown = false;
            dragging = false;
            resizing = false;
            return;
        }
        long handle = mc.getWindow().handle();
        boolean down = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        double[] mx = new double[1];
        double[] my = new double[1];
        GLFW.glfwGetCursorPos(handle, mx, my);
        double guiScale = mc.getWindow().getGuiScale();
        double x = mx[0] / guiScale;
        double y = my[0] / guiScale;

        if (down && !wasDown) {
            press(x, y);
        } else if (down && (dragging || resizing)) {
            drag(x, y);
        } else if (!down && wasDown) {
            release();
        }
        wasDown = down;
    }

    private static void press(double mx, double my) {
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.overlay || !inside(mx, my)) {
            return;
        }
        if (insideCorner(mx, my)) {
            resizing = true;
            anchorX = HudOverlay.boundsX();
            anchorY = HudOverlay.boundsY();
            startScale = OverlayGeometry.clampScale(s.hudScale);
            startDist = Math.hypot(mx - anchorX, my - anchorY);
            if (startDist < 0.5) {
                startDist = 0.5;
            }
            return;
        }

        if (!"free".equals(s.hudAnchor)) {
            s.hudX = HudOverlay.boundsX();
            s.hudY = HudOverlay.boundsY();
            s.hudAnchor = "free";
        }
        dragging = true;
        snapAnchor = null;
        grabX = mx - s.hudX;
        grabY = my - s.hudY;
    }

    private static void drag(double mx, double my) {
        if (resizing) {
            CoreSettings s = ClientRuntime.SETTINGS;
            double dist = Math.hypot(mx - anchorX, my - anchorY);
            s.hudScale = OverlayGeometry.clampScale((float) (startScale * dist / startDist));
            return;
        }
        if (!dragging) {
            return;
        }
        CoreSettings s = ClientRuntime.SETTINGS;
        double titleX = Math.max(0, mx - grabX);
        double titleY = Math.max(0, my - grabY);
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

    private static void release() {
        if (resizing) {
            resizing = false;
            FabricConfig.setScale(ClientRuntime.SETTINGS.hudScale);
            return;
        }
        if (!dragging) {
            return;
        }
        dragging = false;
        CoreSettings s = ClientRuntime.SETTINGS;
        FabricConfig.setPosition(s.hudX, s.hudY);
        FabricConfig.setAnchor(snapAnchor != null ? snapAnchor : "free");
        snapAnchor = null;
    }

    private static boolean inside(double mx, double my) {
        int x = HudOverlay.boundsX();
        int y = HudOverlay.boundsY();
        int w = HudOverlay.boundsW();
        int h = HudOverlay.boundsH();
        if (w <= 0 || h <= 0) {
            return false;
        }
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static boolean insideCorner(double mx, double my) {
        int x = HudOverlay.boundsX();
        int y = HudOverlay.boundsY();
        int w = HudOverlay.boundsW();
        int h = HudOverlay.boundsH();
        return mx >= x + w - OverlayGeometry.CORNER_GRAB && mx <= x + w
                && my >= y + h - OverlayGeometry.CORNER_GRAB && my <= y + h;
    }
}

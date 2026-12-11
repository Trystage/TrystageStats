package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 聊天栏打开时，按住面板左键操作，两种模式按按住的位置区分：
 * <ul>
 *   <li>按住面板其他位置拖动 = 挪位置：拖动中自动吸附吸附轴，
 *       松手保存锚点名（窗口改大小后自动对齐回去），没吸到轴就保存自由坐标。</li>
 *   <li>按住右下角小方块拖拽 = 改大小：缩放随鼠标离标题（面板左上角，即锚点）的
 *       距离径向变化，夹在 0.5~2.0，松手落盘。</li>
 * </ul>
 *
 * <p>吸附/锚点/夹取全在 core 的 {@link OverlayGeometry}；这里只把鼠标坐标喂进去。
 * 只在 {@link ChatScreen} 里生效：聊天栏开着时鼠标本来就有光标，不会和准星抢操作。
 * 命中范围取上一帧画出来的矩形（{@link HudOverlay} 记录的 {@code bounds*}），拖动过程只改内存，
 * 松手才落盘，避免拖一次写几十次配置文件。
 *
 * <p>注意 {@code ScreenEvent} 的鼠标坐标是 {@code double}（GUI 缩放下有小数），
 * 内部统一用 double 算，落盘前再取整。
 */
final class HudMover {

    private boolean dragging;
    private boolean resizing;
    private double grabX;
    private double grabY;
    /** 改大小模式：锚点（标题）位置、按下时鼠标到锚点的距离、按下时的缩放。 */
    private double anchorX;
    private double anchorY;
    private double startDist;
    private float startScale;
    /** 本次拖动当前吸附到的锚点；"free" 或 null 表示没吸附。 */
    private String snapAnchor;

    @SubscribeEvent
    public void onPress(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0 || !(event.getScreen() instanceof ChatScreen)) {
            return;
        }
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.overlay || !inside(event.getMouseX(), event.getMouseY())) {
            return;
        }
        if (insideCorner(event.getMouseX(), event.getMouseY())) {
            // 右下角：改大小模式。锚点=标题（面板左上角），缩放随鼠标到锚点的距离变化
            resizing = true;
            anchorX = HudOverlay.boundsX;
            anchorY = HudOverlay.boundsY;
            startScale = OverlayGeometry.clampScale(s.hudScale);
            startDist = Math.hypot(event.getMouseX() - anchorX, event.getMouseY() - anchorY);
            if (startDist < 0.5) {
                startDist = 0.5; // 防鼠标恰好压在锚点上除零
            }
            return;
        }
        // 其他位置：挪位置模式
        if (!"free".equals(s.hudAnchor)) {
            // 从锚点模式起拖：先落到当前实际画出来的位置，再切回自由坐标
            s.hudX = HudOverlay.boundsX;
            s.hudY = HudOverlay.boundsY;
            s.hudAnchor = "free";
        }
        dragging = true;
        snapAnchor = null;
        grabX = event.getMouseX() - s.hudX;
        grabY = event.getMouseY() - s.hudY;
    }

    @SubscribeEvent
    public void onDrag(ScreenEvent.MouseDragged.Pre event) {
        if (resizing) {
            CoreSettings s = ClientRuntime.SETTINGS;
            double dist = Math.hypot(event.getMouseX() - anchorX, event.getMouseY() - anchorY);
            // 径向缩放：缩放 = 按下时缩放 × (当前距离 / 按下时距离)，右下角跟着鼠标走
            s.hudScale = OverlayGeometry.clampScale((float) (startScale * dist / startDist));
            return;
        }
        if (!dragging) {
            return;
        }
        CoreSettings s = ClientRuntime.SETTINGS;
        // 标题（面板左上角）位置：面板向下自动扩展，这个点是稳定的，吸附检测只看它
        double titleX = Math.max(0, event.getMouseX() - grabX);
        double titleY = Math.max(0, event.getMouseY() - grabY);
        Minecraft mc = Minecraft.getInstance();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        // X/Y 各自独立吸到最近的竖/横轴，离开半径又跟回鼠标
        int[] axes = OverlayGeometry.snapAxes(titleX, titleY, screenW, screenH);
        snapAnchor = OverlayGeometry.anchorName(axes[0], axes[1]);
        s.hudX = axes[0] > 0 ? (int) Math.round(OverlayGeometry.axisX(axes[0], screenW))
                : (int) Math.round(titleX);
        s.hudY = axes[1] > 0 ? (int) Math.round(OverlayGeometry.axisY(axes[1], screenH))
                : (int) Math.round(titleY);
    }

    @SubscribeEvent
    public void onRelease(ScreenEvent.MouseButtonReleased.Pre event) {
        if (resizing) {
            resizing = false;
            CoreSettings s = ClientRuntime.SETTINGS;
            StatsConfig.setScale(s.hudScale); // 夹到 0.5~2.0 并同步内存
            StatsConfig.save();
            return;
        }
        if (!dragging) {
            return;
        }
        dragging = false;
        CoreSettings s = ClientRuntime.SETTINGS;
        // 坐标永远存（部分吸附时没吸的轴要用）；吸到轴就存锚点名，窗口改大小后由 anchorPos 自动对齐回去
        StatsConfig.setPosition(s.hudX, s.hudY);
        StatsConfig.setAnchor(snapAnchor != null ? snapAnchor : "free");
        StatsConfig.save();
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

    /** 右下角手柄命中区：面板矩形的右下角 CORNER_GRAB × CORNER_GRAB。 */
    private static boolean insideCorner(double mx, double my) {
        int x = HudOverlay.boundsX;
        int y = HudOverlay.boundsY;
        int w = HudOverlay.boundsW;
        int h = HudOverlay.boundsH;
        return mx >= x + w - OverlayGeometry.CORNER_GRAB && mx <= x + w
                && my >= y + h - OverlayGeometry.CORNER_GRAB && my <= y + h;
    }
}

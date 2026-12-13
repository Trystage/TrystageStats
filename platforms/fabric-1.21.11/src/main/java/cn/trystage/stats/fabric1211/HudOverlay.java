package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.i18n.Localizers;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.fabric1211.oneconfig.HudLocation;
import cn.trystage.stats.fabric1211.oneconfig.OneConfigCompat;
import cn.trystage.stats.core.ui.StatPalette;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;

import java.util.List;

/**
 * HUD 面板（Fabric 1.21.11）：由 {@code GuiMixin} 在 {@code Gui#render} 结尾调用。
 * 布局/缩放/锚点/颜色全部来自 core，这里只负责画和记 bounds。
 */
public final class HudOverlay {

    private static long lastMirror;

    private static volatile int boundsX;
    private static volatile int boundsY;
    private static volatile int boundsW;
    private static volatile int boundsH;

    public static int boundsX() {
        return boundsX;
    }

    public static int boundsY() {
        return boundsY;
    }

    public static int boundsW() {
        return boundsW;
    }

    public static int boundsH() {
        return boundsH;
    }

    private HudOverlay() {
    }

    public static void render(GuiGraphics g) {
        CoreSettings s = ClientRuntime.SETTINGS;
        Minecraft mc = Minecraft.getInstance();
        if (!s.overlay || mc.level == null || mc.options.hideGui) {
            return;
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(
                ClientRuntime.SESSION.names(), ClientRuntime.CACHE, s.hudMaxRows, s.overlayType);
        // 名字还没来时也画一块占位，保证 OneConfig 编辑器和游戏里都能看到、能拖。
        boolean waiting = rows.isEmpty();

        Font font = mc.font;
        String header = OverlayGeometry.header(s, s.overlayType, rows);
        int content = font.width(header);
        for (OverlayLayout.Row row : rows) {
            content = Math.max(content, font.width(row.text));
        }
        if (waiting) {
            content = Math.max(content, font.width(Localizers.tr("trystagestats.overlay.waiting")));
        }

        int pw = OverlayGeometry.panelWidth(content);
        int ph = OverlayGeometry.panelHeight(Math.max(1, rows.size()));
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        HudLocation oc = OneConfigCompat.hud();
        // 装了 OneConfig 就交给我们注册的 Hud 实例说了算：实例还没就绪、或被关掉，就整块不画，
        // 不要再退回"自己的坐标"去渲染，否则会凭空在左上角冒出个 overlay。
        if (OneConfigCompat.present() && (oc == null || !oc.enabled())) {
            return;
        }
        float scale;
        int[] pos;
        boolean shadow = false;
        if (oc != null) {
            // OneConfig 是缩放的唯一来源：编辑器里改 customScale、拖角改 staticW/H 都以它为准，
            // 这里只把它的值抄回我们的配置（用于下次启动播种），绝不反向覆盖。
            // 配置页那个缩放滑块就是 customScale，直接用它最直观
            scale = oc.rawScale() * oc.textScale();
            shadow = oc.textShadow();
            float frameW = oc.frameW();
            float frameH = oc.frameH();
            if (frameW > 0.0F && frameH > 0.0F) {
                // 编辑器拖过角：按静态框等比缩放，并且不要再上报自然尺寸把它盖掉
                if (pw > 0 && ph > 0) {
                    scale *= Math.min(frameW / pw, frameH / ph);
                }
            }
            boolean dirty = false;
            if (Math.abs(oc.configScale() - s.hudScale) > 0.01F) {
                s.hudScale = oc.configScale();
                dirty = true;
            }
            // 边框尺寸 = 自然尺寸 × 实际缩放，交给 OneConfig 的编辑器画框
            oc.size((int) Math.round(pw * scale), (int) Math.round(ph * scale));
            // 框的左上角就是我们的绘制原点：OneConfig 已经按 anchor/alignment 算好了 frame 坐标。
            // frame 还没就绪时退一步，用 x/y 减掉对齐分量自己算。
            float fx = oc.frameX();
            float fy = oc.frameY();
            if (fx <= 0.0F && fy <= 0.0F && (oc.x() > 0 || oc.y() > 0)) {
                fx = oc.x() - pw * scale * oc.pivotX();
                fy = oc.y() - ph * scale * oc.pivotY();
            }
            pos = new int[]{Math.round(fx), Math.round(fy)};
            // 编辑器里拖过位置就抄回配置，下次启动重新播种，避免回到左上角
            if (Math.abs(pos[0] - s.hudX) > 1 || Math.abs(pos[1] - s.hudY) > 1) {
                s.hudX = pos[0];
                s.hudY = pos[1];
                dirty = true;
            }
            // 1.5s 节流落盘：拖拽时不要每帧写文件
            if (dirty && System.currentTimeMillis() - lastMirror > 1500L) {
                lastMirror = System.currentTimeMillis();
                FabricConfig.setPosition(s.hudX, s.hudY);
                FabricConfig.setScale(s.hudScale);
            }

            // 边框尺寸 = 自然尺寸 × 我们实际用的缩放，交给 OneConfig 的编辑器画框
            oc.size((int) Math.round(pw * scale), (int) Math.round(ph * scale));
        } else {
            scale = OverlayGeometry.effectiveScale(typedChatText(mc), s.hudScale);
            pos = OverlayGeometry.anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);
        }

        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(pos[0], pos[1]);
        pose.scale(scale, scale);
        g.fill(0, 0, pw, ph, 0x66000000);
        g.drawString(font, header, OverlayGeometry.PADDING + 1, OverlayGeometry.PADDING, 0xFFFFFFFF, shadow);

        int rowY = OverlayGeometry.PADDING + OverlayGeometry.LINE_HEIGHT + 1;
        if (waiting) {
            g.drawString(font, Localizers.tr("trystagestats.overlay.waiting"), OverlayGeometry.PADDING + 4, rowY, 0xFFAAAAAA, shadow);
        }
        for (OverlayLayout.Row row : rows) {
            g.fill(0, rowY, 1, rowY + OverlayGeometry.LINE_HEIGHT - 2, StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, OverlayGeometry.PADDING + 4, rowY, 0xFFFFFFFF, shadow);
            rowY += OverlayGeometry.LINE_HEIGHT;
        }

        if (ScreenMover.dragScreen(mc)) {
            g.fill(pw - 4, ph - 4, pw, ph, 0x99FFFFFF);
        }
        pose.popMatrix();

        boundsX = pos[0];
        boundsY = pos[1];
        boundsW = (int) (pw * scale);
        boundsH = (int) (ph * scale);
        ScreenMover.poll(mc);
    }

    private static String typedChatText(Minecraft mc) {
        // ChatScreen#input 是 protected，缩放预览只走指令/拖角
        return null;
    }
}

package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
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
        if (rows.isEmpty()) {
            return;
        }

        Font font = mc.font;
        String header = OverlayGeometry.header(s, s.overlayType, rows);
        int content = font.width(header);
        for (OverlayLayout.Row row : rows) {
            content = Math.max(content, font.width(row.text));
        }

        int pw = OverlayGeometry.panelWidth(content);
        int ph = OverlayGeometry.panelHeight(rows.size());
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        float scale = OverlayGeometry.effectiveScale(typedChatText(mc), s.hudScale);
        int[] pos = OverlayGeometry.anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);

        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(pos[0], pos[1]);
        pose.scale(scale, scale);
        g.fill(0, 0, pw, ph, 0x66000000);
        g.drawString(font, header, OverlayGeometry.PADDING + 1, OverlayGeometry.PADDING, 0xFFFFFFFF, false);

        int rowY = OverlayGeometry.PADDING + OverlayGeometry.LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            g.fill(0, rowY, 1, rowY + OverlayGeometry.LINE_HEIGHT - 2, StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, OverlayGeometry.PADDING + 4, rowY, 0xFFFFFFFF, false);
            rowY += OverlayGeometry.LINE_HEIGHT;
        }
        g.fill(pw - 4, ph - 4, pw, ph, 0x99FFFFFF);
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

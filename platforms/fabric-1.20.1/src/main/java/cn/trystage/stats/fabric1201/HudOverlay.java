package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.List;

/**
 * HUD 面板（Fabric 1.20.1）：布局/缩放/锚点/颜色全部来自 core，这里只负责画和记 bounds。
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

    static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> render(drawContext));
    }

    private static void render(DrawContext g) {
        CoreSettings s = ClientRuntime.SETTINGS;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!s.overlay || mc.world == null || mc.options.hudHidden) {
            return;
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(
                ClientRuntime.SESSION.names(), ClientRuntime.CACHE, s.hudMaxRows, s.overlayType);
        if (rows.isEmpty()) {
            return;
        }

        TextRenderer font = mc.textRenderer;
        String header = OverlayGeometry.header(s, s.overlayType, rows);
        int content = font.getWidth(header);
        for (OverlayLayout.Row row : rows) {
            content = Math.max(content, font.getWidth(row.text));
        }

        int pw = OverlayGeometry.panelWidth(content);
        int ph = OverlayGeometry.panelHeight(rows.size());
        int screenW = mc.getWindow().getScaledWidth();
        int screenH = mc.getWindow().getScaledHeight();
        float scale = OverlayGeometry.effectiveScale(typedChatText(mc), s.hudScale);
        int[] pos = OverlayGeometry.anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);

        MatrixStack mats = g.getMatrices();
        mats.push();
        mats.translate(pos[0], pos[1], 0.0D);
        mats.scale(scale, scale, 1.0F);
        g.fill(0, 0, pw, ph, 0x66000000);
        g.drawText(font, header, OverlayGeometry.PADDING + 1, OverlayGeometry.PADDING, 0xFFFFFF, false);

        int rowY = OverlayGeometry.PADDING + OverlayGeometry.LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            g.fill(0, rowY, 1, rowY + OverlayGeometry.LINE_HEIGHT - 2, StatPalette.argb(row.tierColor, 0xFF));
            g.drawText(font, row.text, OverlayGeometry.PADDING + 4, rowY, 0xFFFFFF, false);
            rowY += OverlayGeometry.LINE_HEIGHT;
        }
        g.fill(pw - 4, ph - 4, pw, ph, 0x99FFFFFF);
        mats.pop();

        boundsX = pos[0];
        boundsY = pos[1];
        boundsW = (int) (pw * scale);
        boundsH = (int) (ph * scale);
        ScreenMover.poll(mc);
    }

    private static String typedChatText(MinecraftClient mc) {
        // Fabric 侧 ChatScreen#chatField 是 protected，缩放预览只走指令/拖角，不在输入框里试
        return null;
    }
}


package cn.trystage.stats.forge189;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.i18n.Localizers;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * HUD 面板（1.8.9）：布局/缩放/锚点/颜色全部来自 core，这边只负责画和记 bounds。
 * 1.8.9 没有 GuiGraphics，直接用 {@link FontRenderer} + GL11。
 */
final class HudOverlay {

    private static volatile int boundsX;
    private static volatile int boundsY;
    private static volatile int boundsW;
    private static volatile int boundsH;

    HudOverlay() {
    }

    static int boundsX() {
        return boundsX;
    }

    static int boundsY() {
        return boundsY;
    }

    static int boundsW() {
        return boundsW;
    }

    static int boundsH() {
        return boundsH;
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) {
            return;
        }
        if (OneConfigBridge.hudActive()) {
            // OneConfig 的 HUD Editor 接管了这块面板
            boundsW = 0;
            boundsH = 0;
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        CoreSettings s = ClientRuntime.settings;
        if (s == null || !s.overlay || mc.thePlayer == null) {
            boundsW = 0;
            boundsH = 0;
            return;
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(
                ClientRuntime.session.names(), ClientRuntime.cache, s.hudMaxRows, s.overlayType);
        // 名单空 / 还没回显时也要画：否则玩家以为面板坏了（主人 2026-12-14 反馈）
        String hint = rows.isEmpty() ? Localizers.tr("trystagestats.overlay.waiting") : null;

        FontRenderer font = mc.fontRendererObj;
        String header = OverlayGeometry.header(s, s.overlayType, rows);
        int content = font.getStringWidth(header);
        for (OverlayLayout.Row row : rows) {
            content = Math.max(content, font.getStringWidth(row.text));
        }
        if (hint != null) {
            content = Math.max(content, font.getStringWidth(hint));
        }

        int pw = OverlayGeometry.panelWidth(content);
        int ph = OverlayGeometry.panelHeight(Math.max(1, rows.size()));
        ScaledResolution res = new ScaledResolution(mc);
        int screenW = res.getScaledWidth();
        int screenH = res.getScaledHeight();
        float scale = OverlayGeometry.effectiveScale(typedChatText(mc), s.hudScale);
        int[] pos = OverlayGeometry.anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);

        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(pos[0] / scale, pos[1] / scale, 0.0F);
        drawRect(0, 0, pw, ph, 0x66000000);
        font.drawStringWithShadow(header, OverlayGeometry.PADDING + 1, OverlayGeometry.PADDING, 0xFFFFFF);

        int rowY = OverlayGeometry.PADDING + OverlayGeometry.LINE_HEIGHT + 1;
        if (hint != null) {
            font.drawStringWithShadow(hint, OverlayGeometry.PADDING + 1, rowY, 0xFFFFFF);
        } else {
            for (OverlayLayout.Row row : rows) {
                drawRect(0, rowY, 1, rowY + OverlayGeometry.LINE_HEIGHT - 2, StatPalette.argb(row.tierColor, 0xFF));
                font.drawStringWithShadow(row.text, OverlayGeometry.PADDING + 4, rowY, 0xFFFFFF);
                rowY += OverlayGeometry.LINE_HEIGHT;
            }
        }
        drawRect(pw - 4, ph - 4, pw, ph, 0x99FFFFFF);
        GL11.glPopMatrix();

        boundsX = pos[0];
        boundsY = pos[1];
        boundsW = (int) (pw * scale);
        boundsH = (int) (ph * scale);
        ScreenMover.poll(mc);
    }

    private static String typedChatText(Minecraft mc) {
        // 1.8.9 ChatGUI#inputField 是 protected，缩放预览只走指令
        return null;
    }

    private static void drawRect(int left, int top, int right, int bottom, int color) {
        float a = ((color >> 24) & 0xFF) / 255.0F;
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(left, bottom);
        GL11.glVertex2f(right, bottom);
        GL11.glVertex2f(right, top);
        GL11.glVertex2f(left, top);
        GL11.glEnd();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

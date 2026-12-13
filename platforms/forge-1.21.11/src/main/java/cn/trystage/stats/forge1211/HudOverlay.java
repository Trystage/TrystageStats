package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import org.joml.Matrix3x2fStack;

import java.lang.reflect.Field;
import java.util.List;

/**
 * HUD 面板（1.21.11）：订阅 {@link AddGuiOverlayLayersEvent} 往图层表塞一层，
 * 层的回调里拿 {@link GuiGraphics} 画。尺寸/吸附/锚点/缩放/文案全在 core。
 */
final class HudOverlay {

    static volatile int boundsX;
    static volatile int boundsY;
    static volatile int boundsW;
    static volatile int boundsH;

    private static int dbgLayer;

    private static Field chatInputField;
    private static boolean chatInputLookupDone;

    static void install() {
        AddGuiOverlayLayersEvent.BUS.addListener(event -> event.getLayeredDraw().add(
                Identifier.fromNamespaceAndPath(TrystageStatsMod.MODID, "hud"),
                HudOverlay::renderLayer));
    }

    private static void renderLayer(GuiGraphics g, DeltaTracker delta) {
        if (dbgLayer++ < 3) {
            TrystageStatsMod.LOG.info("[dbg] hud layer called #{}", dbgLayer);
        }
        StatsConfig.bindOnce();
        CoreSettings s = ClientRuntime.SETTINGS;
        Minecraft mc = Minecraft.getInstance();
        if (!s.overlay || mc.level == null || mc.options.hideGui) {
            return;
        }
        List<String> names = WhoTracker.current();
        if (names.isEmpty()) {
            return;
        }
        String type = OverlayLayout.normalize(s.overlayType);
        List<OverlayLayout.Row> rows = OverlayLayout.build(names, ClientRuntime.CACHE, s.hudMaxRows, type);
        if (rows.isEmpty()) {
            return;
        }

        Font font = mc.font;
        String header = OverlayGeometry.header(s, type, rows);
        int width = font.width(header);
        for (OverlayLayout.Row row : rows) {
            width = Math.max(width, font.width(row.text));
        }

        float scale = OverlayGeometry.effectiveScale(typedChatText(mc), s.hudScale);
        int panelW = OverlayGeometry.panelWidth(width);
        int panelH = OverlayGeometry.panelHeight(rows.size());
        int pw = Math.round(panelW * scale);
        int ph = Math.round(panelH * scale);

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        int[] pos = OverlayGeometry.anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);
        int x = pos[0];
        int y = pos[1];
        boundsX = x;
        boundsY = y;
        boundsW = pw;
        boundsH = ph;

        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) x, (float) y);
        pose.scale(scale, scale);
        g.fill(0, 0, panelW, panelH, 0x66000000);
        g.drawString(font, header, OverlayGeometry.PADDING, OverlayGeometry.PADDING, 0xFFFFFFFF);

        int rowY = OverlayGeometry.rowY(0);
        for (OverlayLayout.Row row : rows) {
            g.fill(0, rowY, 1, rowY + OverlayGeometry.LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, OverlayGeometry.PADDING + 4, rowY, 0xFFFFFFFF);
            rowY += OverlayGeometry.LINE_HEIGHT;
        }
        g.fill(panelW - 4, panelH - 4, panelW, panelH, 0x99FFFFFF);
        pose.popMatrix();
    }

    /** 聊天栏正在输入的文字（缩放预览用）；ChatScreen 的 EditBox 按类型扫，不按名字。 */
    private static String typedChatText(Minecraft mc) {
        try {
            if (!(mc.screen instanceof ChatScreen)) {
                return null;
            }
            if (!chatInputLookupDone) {
                chatInputLookupDone = true;
                for (Field f : ChatScreen.class.getDeclaredFields()) {
                    if (EditBox.class.equals(f.getType())) {
                        f.setAccessible(true);
                        chatInputField = f;
                        break;
                    }
                }
            }
            if (chatInputField == null) {
                return null;
            }
            Object box = chatInputField.get(mc.screen);
            return box instanceof EditBox ? ((EditBox) box).getValue() : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}

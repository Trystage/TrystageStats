package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.List;

/**
 * HUD 面板：把 {@link OverlayLayout#build} 的结果按行画出来。
 * 尺寸、吸附、锚点、缩放、文案全部来自 core（{@link OverlayGeometry} / {@link OverlayLayout}），
 * 这里只剩"按算好的坐标画"和"读聊天栏正在输入的文字"。
 */
final class HudOverlay {

    /** 最近一帧面板占的矩形（GUI 坐标，已含缩放），聊天栏拖动用它做命中判定。 */
    static volatile int boundsX;
    static volatile int boundsY;
    static volatile int boundsW;
    static volatile int boundsH;

    /** ChatScreen 的输入框 EditBox：运行时字段名随映射（mojmap/SRG）变化，按类型找（唯一 EditBox 字段），不按名字。 */
    private static Field chatInputField;
    private static boolean chatInputLookupDone;

    @SubscribeEvent
    public void onRenderGui(RenderGuiEvent.Post event) {
        CoreSettings s = ClientRuntime.SETTINGS;
        Minecraft mc = Minecraft.getInstance();
        if (!s.overlay || mc.level == null || mc.options.hideGui) {
            return;
        }

        // 名单只来自 /who：服务端按世界取的真实玩家，NPC 进不来；没有数据就不画
        List<String> names = WhoTracker.current();
        if (names.isEmpty()) {
            return;
        }
        // 配置里可能是旧类型 id、大小写、空串：先收敛成合法 id，再决定画哪几栏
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

        // 未缩放的本地尺寸：背景板 = 内容 + 内边距；聊天栏正在输入缩放命令时用预览值
        float scale = OverlayGeometry.effectiveScale(typedChatText(mc), s.hudScale);
        int panelW = OverlayGeometry.panelWidth(width);
        int panelH = OverlayGeometry.panelHeight(rows.size());
        int pw = Math.round(panelW * scale);
        int ph = Math.round(panelH * scale);

        int screenW = event.getWindow().getGuiScaledWidth();
        int screenH = event.getWindow().getGuiScaledHeight();
        // 位置夹在屏幕里，手滑 /moveui 到屏幕外也不会整块消失
        int[] pos = OverlayGeometry.anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);
        int x = pos[0];
        int y = pos[1];
        boundsX = x;
        boundsY = y;
        boundsW = pw;
        boundsH = ph;

        GuiGraphics g = event.getGuiGraphics();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1.0F);
        g.fill(0, 0, panelW, panelH, 0x66000000);
        g.drawString(font, header, OverlayGeometry.PADDING, OverlayGeometry.PADDING, 0xFFFFFF);

        int rowY = OverlayGeometry.rowY(0);
        for (OverlayLayout.Row row : rows) {
            // 左侧 1px 色条：一眼看出这行的档位
            g.fill(0, rowY, 1, rowY + OverlayGeometry.LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, OverlayGeometry.PADDING + 4, rowY, 0xFFFFFF);
            rowY += OverlayGeometry.LINE_HEIGHT;
        }
        // 右下角改大小手柄：按住拖拽即缩放（命中区见 HudMover），画个小亮块提示可抓
        g.fill(panelW - 4, panelH - 4, panelW, panelH, 0x99FFFFFF);
        pose.popPose();
    }

    /**
     * 聊天栏当前正在输入的文字；聊天栏没开返回 null。
     * ChatScreen 的输入框是私有的，且运行时字段名随映射（mojmap/SRG）变化，
     * 所以不按名字反射，改为扫描唯一的 EditBox 类型字段。
     */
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

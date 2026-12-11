package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

import java.util.List;

/**
 * HUD 面板（1.21.11）。
 *
 * <p>这一代把 {@code RenderGuiEvent} 换成了图层表：订阅 {@link AddGuiOverlayLayersEvent}，
 * 往 {@code ForgeLayeredDraw} 里塞一层，层里拿到的还是 {@link GuiGraphics}，
 * 所以绘制代码与 1.20.1 版本逐行一致，只有注册方式变了。
 */
final class HudOverlay {

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 3;

    @SubscribeEvent
    public void onAddLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(
                Identifier.fromNamespaceAndPath(TrystageStatsMod.MODID, "hud"),
                this::renderLayer);
    }

    private void renderLayer(GuiGraphics g, DeltaTracker delta) {
        StatsConfig.bindOnce();
        CoreSettings s = ClientRuntime.SETTINGS;
        Minecraft mc = Minecraft.getInstance();
        if (!s.overlay || mc.level == null || mc.options.hideGui) {
            return;
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(OnlinePlayers.online(), ClientRuntime.CACHE, s.hudMaxRows);
        if (rows.isEmpty()) {
            return;
        }

        Font font = mc.font;
        String header = OverlayLayout.header(knownCount(rows), rows.size());
        int width = font.width(header);
        for (OverlayLayout.Row row : rows) {
            width = Math.max(width, font.width(row.text));
        }

        int x = s.hudX;
        int y = s.hudY;
        int bottom = y + (rows.size() + 1) * LINE_HEIGHT + PADDING;
        g.fill(x - PADDING, y - PADDING, x + width + PADDING, bottom, 0x66000000);
        g.drawString(font, header, x, y, 0xFFFFFF);

        int rowY = y + LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            g.fill(x - PADDING, rowY, x - PADDING + 1, rowY + LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, x + 4, rowY, 0xFFFFFF);
            rowY += LINE_HEIGHT;
        }
    }

    private static int knownCount(List<OverlayLayout.Row> rows) {
        int n = 0;
        for (OverlayLayout.Row row : rows) {
            if (row.known) {
                n++;
            }
        }
        return n;
    }
}

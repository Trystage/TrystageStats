package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.List;

/** HUD 面板（1.7.10）：没有图层事件，挂在 {@code RenderGameOverlayEvent.Post(TEXT)} 上直接画。 */
final class HudOverlay {

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 3;

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) {
            return;
        }
        CoreSettings s = TrystageStatsMod.settings;
        Minecraft mc = Minecraft.getMinecraft();
        if (!s.overlay || mc.theWorld == null || mc.currentScreen != null) {
            return;
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(OnlinePlayers.online(), TrystageStatsMod.cache, s.hudMaxRows);
        if (rows.isEmpty()) {
            return;
        }

        FontRenderer font = mc.fontRendererObj;
        String header = OverlayLayout.header(knownCount(rows), rows.size());
        int width = font.getStringWidth(header);
        for (OverlayLayout.Row row : rows) {
            width = Math.max(width, font.getStringWidth(row.text));
        }

        int x = s.hudX;
        int y = s.hudY;
        int bottom = y + (rows.size() + 1) * LINE_HEIGHT + PADDING;
        Gui.drawRect(x - PADDING, y - PADDING, x + width + PADDING, bottom, 0x66000000);
        font.drawStringWithShadow(header, x, y, 0xFFFFFF);

        int rowY = y + LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            Gui.drawRect(x - PADDING, rowY, x - PADDING + 1, rowY + LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            font.drawStringWithShadow(row.text, x + 4, rowY, 0xFFFFFF);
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

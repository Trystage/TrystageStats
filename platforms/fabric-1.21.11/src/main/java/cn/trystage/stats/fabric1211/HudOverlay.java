package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/**
 * HUD 面板（Fabric 1.21.11）：由 {@code GuiMixin} 在 {@code Gui#render} 结尾调用，
 * 绘制逻辑与 Forge 模块逐行一致。
 */
public final class HudOverlay {

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 3;

    private HudOverlay() {
    }

    public static void render(GuiGraphics g) {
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
        g.drawString(font, header, x, y, 0xFFFFFF, false);

        int rowY = y + LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            g.fill(x - PADDING, rowY, x - PADDING + 1, rowY + LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, x + 4, rowY, 0xFFFFFF, false);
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

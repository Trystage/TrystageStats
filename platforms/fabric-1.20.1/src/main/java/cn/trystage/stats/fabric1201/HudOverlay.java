package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

/**
 * HUD 面板（Fabric 1.20.1）：逻辑与 Forge 模块完全一致，只是把
 * {@code RenderGuiEvent.Post} 换成 {@link HudRenderCallback}。
 */
final class HudOverlay {

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 3;

    static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> render(drawContext));
    }

    private static void render(DrawContext g) {
        CoreSettings s = ClientRuntime.SETTINGS;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!s.overlay || mc.world == null || mc.options.hudHidden) {
            return;
        }

        List<OverlayLayout.Row> rows = OverlayLayout.build(OnlinePlayers.online(), ClientRuntime.CACHE, s.hudMaxRows);
        if (rows.isEmpty()) {
            return;
        }

        TextRenderer font = mc.textRenderer;
        String header = OverlayLayout.header(knownCount(rows), rows.size());
        int width = font.getWidth(header);
        for (OverlayLayout.Row row : rows) {
            width = Math.max(width, font.getWidth(row.text));
        }

        int x = s.hudX;
        int y = s.hudY;
        int bottom = y + (rows.size() + 1) * LINE_HEIGHT + PADDING;
        g.fill(x - PADDING, y - PADDING, x + width + PADDING, bottom, 0x66000000);
        g.drawText(font, header, x, y, 0xFFFFFF, false);

        int rowY = y + LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            g.fill(x - PADDING, rowY, x - PADDING + 1, rowY + LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            g.drawText(font, row.text, x + 4, rowY, 0xFFFFFF, false);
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

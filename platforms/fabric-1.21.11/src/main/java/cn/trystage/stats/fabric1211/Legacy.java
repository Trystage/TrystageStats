package cn.trystage.stats.fabric1211;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/**
 * {@code §} 彩色字符串 → {@link Component}。
 *
 * <p>1.21.11 起名字牌管线只收 Component，而 core 的文案统一是 {@code §} 码，
 * 所以这里按段切分，每段直接写死 RGB（不依赖 {@code ChatFormatting#getById}，
 * 少一层查表，颜色一定带得上去）。
 */
final class Legacy {

    /** 0-9a-f 十六个颜色码的 RGB，顺序同 MC 颜色 id。 */
    private static final int[] COLORS = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private Legacy() {
    }

    static MutableComponent toComponent(String text) {
        MutableComponent root = Component.empty();
        if (text == null || text.isEmpty()) {
            return root;
        }
        StringBuilder buffer = new StringBuilder();
        Style style = Style.EMPTY;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '\u00a7' || i + 1 >= text.length()) {
                buffer.append(c);
                continue;
            }
            if (buffer.length() > 0) {
                root.append(Component.literal(buffer.toString()).setStyle(style));
                buffer.setLength(0);
            }
            style = apply(style, Character.toLowerCase(text.charAt(++i)));
        }
        if (buffer.length() > 0) {
            root.append(Component.literal(buffer.toString()).setStyle(style));
        }
        return root;
    }

    private static Style apply(Style style, char code) {
        int index = "0123456789abcdef".indexOf(code);
        if (index >= 0) {
            return style.withColor(TextColor.fromRgb(COLORS[index]));
        }
        if (code == 'r') {
            return Style.EMPTY;
        }
        return style;
    }
}
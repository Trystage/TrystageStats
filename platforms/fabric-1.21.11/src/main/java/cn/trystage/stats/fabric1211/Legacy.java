package cn.trystage.stats.fabric1211;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** {@code §} 彩色字符串 → {@link MutableComponent}（1.21.11 的名字牌管线只收 Component）。 */
final class Legacy {

    private Legacy() {
    }

    static MutableComponent toComponent(String text) {
        MutableComponent out = Component.empty();
        MutableComponent current = out;
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                if (buffer.length() > 0) {
                    current.append(buffer.toString());
                    buffer.setLength(0);
                }
                char code = Character.toLowerCase(text.charAt(++i));
                ChatFormatting style = styleFor(code);
                if (style != null) {
                    current = current.append(Component.empty().withStyle(style));
                }
                continue;
            }
            buffer.append(c);
        }
        if (buffer.length() > 0) {
            current.append(buffer.toString());
        }
        return out;
    }

    private static ChatFormatting styleFor(char code) {
        int index = "0123456789abcdef".indexOf(code);
        if (index >= 0) {
            return ChatFormatting.getById(index);
        }
        switch (code) {
            case 'k': return ChatFormatting.OBFUSCATED;
            case 'l': return ChatFormatting.BOLD;
            case 'm': return ChatFormatting.STRIKETHROUGH;
            case 'n': return ChatFormatting.UNDERLINE;
            case 'o': return ChatFormatting.ITALIC;
            case 'r': return ChatFormatting.RESET;
            default: return null;
        }
    }
}

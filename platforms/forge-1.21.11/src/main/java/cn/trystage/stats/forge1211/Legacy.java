package cn.trystage.stats.forge1211;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/**
 * 把 core 产出的 {@code §} 彩色字符串转成 1.21.11 需要的 {@link Component}。
 *
 * <p>1.20.1 可以直接 {@code font.drawInBatch(String)} 让字体自己去解析 {@code §}；
 * 1.21.11 的新渲染管线只收 {@link Component}，所以这里做一次等价转换，
 * 保证两代屏幕上颜色完全一致（core 的文本格式没有任何改动）。
 */
final class Legacy {

    private Legacy() {
    }

    static Component toComponent(String text) {
        MutableComponent root = Component.empty();
        StringBuilder buf = new StringBuilder();
        Style style = Style.EMPTY;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean isCode = c == '§' && i + 1 < text.length();
            if (!isCode) {
                buf.append(c);
                continue;
            }
            if (buf.length() > 0) {
                root.append(Component.literal(buf.toString()).setStyle(style));
                buf.setLength(0);
            }
            char code = Character.toLowerCase(text.charAt(++i));
            ChatFormatting f = byCode(code);
            if (f == ChatFormatting.RESET) {
                style = Style.EMPTY;
            } else if (f != null) {
                style = style.applyFormat(f);
            }
        }
        if (buf.length() > 0) {
            root.append(Component.literal(buf.toString()).setStyle(style));
        }
        return root;
    }

    private static ChatFormatting byCode(char code) {
        if (code >= '0' && code <= '9') {
            return ChatFormatting.getById(code - '0');
        }
        if (code >= 'a' && code <= 'f') {
            return ChatFormatting.getById(code - 'a' + 10);
        }
        switch (code) {
            case 'k':
                return ChatFormatting.OBFUSCATED;
            case 'l':
                return ChatFormatting.BOLD;
            case 'm':
                return ChatFormatting.STRIKETHROUGH;
            case 'n':
                return ChatFormatting.UNDERLINE;
            case 'o':
                return ChatFormatting.ITALIC;
            case 'r':
                return ChatFormatting.RESET;
            default:
                return null;
        }
    }
}

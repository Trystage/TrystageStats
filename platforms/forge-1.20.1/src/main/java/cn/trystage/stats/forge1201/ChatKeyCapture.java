package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.KeyStore;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 聊天里出现 {@code /api new} 的回显时，自动把 key 收进配置。
 *
 * <p>两条路：
 *
 * <ol>
 *   <li>先看玩家肉眼能看到的那串字：{@code message.getString()}。</li>
 *   <li>看不到再翻"点击复制"的 payload：{@code Style.getClickEvent().getValue()}。
 *       服务端常把 key 藏在 {@code <click:copy_to_clipboard:xxx>} 里，可见文字只有"点击复制"。</li>
 * </ol>
 *
 * <p>第 2 步碰了 Style，所以整段包在 {@code catch (Throwable)} 里：1.20.1 的 dev 运行时是 official
 * 名字、线上是 SRG，万一映射错配（比如把 reobf 的 jar 塞进 dev 跑），这里只会抛
 * {@code NoSuchMethodError}，被兜住，绝不把聊天监听打断。
 */
final class ChatKeyCapture {

    /** 组件树最多翻几层，防恶意外暴。 */
    private static final int MAX_DEPTH = 6;

    private final KeyStore keys = new KeyStore("");

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        Component message = event.getMessage();
        if (message == null) {
            return;
        }
        if (capture(KeyStore.extractKey(message.getString()))) {
            return;
        }
        capture(scanClick(message, 0));
    }

    /** 收下 key 并立刻生效；同一条不重复处理。 */
    private boolean capture(String key) {
        if (key == null || key.isEmpty() || key.equalsIgnoreCase(keys.get())) {
            return false;
        }
        keys.set(key, false);
        StatsConfig.setApiKey(key);
        StatsConfig.save();
        ClientRuntime.SETTINGS.apiKey = key;
        ClientRuntime.CACHE.clear();
        WhoTracker.refreshAll();
        return true;
    }

    /** 递归翻组件树的 click payload；任何映射/版本差异都当没找到。 */
    private static String scanClick(Component c, int depth) {
        if (c == null || depth > MAX_DEPTH) {
            return null;
        }
        String hit = clickValue(c);
        if (hit != null) {
            return hit;
        }
        for (Component sib : c.getSiblings()) {
            hit = scanClick(sib, depth + 1);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    private static String clickValue(Component c) {
        try {
            Style style = c.getStyle();
            if (style == null) {
                return null;
            }
            ClickEvent click = style.getClickEvent();
            if (click == null) {
                return null;
            }
            return KeyStore.extractKey(click.getValue());
        } catch (Throwable ignored) {
            // NoSuchMethodError / NoClassDefFoundError 之类：这个运行时上翻不了 payload，静默放弃
            return null;
        }
    }
}
package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Forge 侧的 {@link Platform} 实现：主线程队列用 {@code Minecraft#execute}，
 * 日志走 slf4j，聊天栏用 {@code Component}。
 */
final class ForgePlatform implements Platform {

    static final ForgePlatform INSTANCE = new ForgePlatform();

    private ForgePlatform() {
    }

    @Override
    public void runOnMainThread(Runnable task) {
        Minecraft.getInstance().execute(task);
    }

    @Override
    public void log(String message) {
        TrystageStatsMod.LOG.info(message);
    }

    @Override
    public void chat(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            mc.gui.getChat().addMessage(Component.literal(message));
        }
    }
}

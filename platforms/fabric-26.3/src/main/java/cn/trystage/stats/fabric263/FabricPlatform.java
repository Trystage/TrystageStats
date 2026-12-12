package cn.trystage.stats.fabric263;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Fabric 侧的 {@link Platform}：主线程队列用 {@code Minecraft#execute}，
 * 聊天栏用 {@code Component}，日志先走 stdout。
 */
final class FabricPlatform implements Platform {

    static final FabricPlatform INSTANCE = new FabricPlatform();

    private FabricPlatform() {
    }

    @Override
    public void runOnMainThread(Runnable task) {
        Minecraft.getInstance().execute(task);
    }

    @Override
    public void log(String message) {
        TrystageStatsFabric.LOG(message);
    }

    @Override
    public void chat(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            mc.gui.hud.getChat().addServerSystemMessage(Component.literal(message));
        }
    }
}

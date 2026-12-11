package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Fabric 侧 {@link Platform}：主线程队列、聊天栏、日志。 */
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
        System.out.println("[trystagestats] " + message);
    }

    @Override
    public void chat(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            mc.gui.getChat().addMessage(Component.literal(message));
        }
    }
}

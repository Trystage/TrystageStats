package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Fabric 侧的 {@link Platform}：主线程队列用 {@code MinecraftClient#execute}，
 * 聊天栏用 {@code Text}，日志先走 stdout（Fabric 侧没有 Forge 的 LogUtils 门面）。
 */
final class FabricPlatform implements Platform {

    static final FabricPlatform INSTANCE = new FabricPlatform();

    private FabricPlatform() {
    }

    @Override
    public void runOnMainThread(Runnable task) {
        MinecraftClient.getInstance().execute(task);
    }

    @Override
    public void log(String message) {
        TrystageStatsFabric.LOG(message);
    }

    @Override
    public void chat(String message) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.inGameHud != null) {
            mc.inGameHud.getChatHud().addMessage(Text.literal(message));
        }
    }
}

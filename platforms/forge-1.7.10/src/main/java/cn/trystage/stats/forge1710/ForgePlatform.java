package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import org.apache.logging.log4j.LogManager;

/** 1.7.10 的 {@link Platform}：没有 {@code mc.addScheduledTask} 之外的干净队列，这里直接用调度任务。 */
final class ForgePlatform implements Platform {

    static final ForgePlatform INSTANCE = new ForgePlatform();

    private ForgePlatform() {
    }

    @Override
    public void runOnMainThread(Runnable task) {
        Minecraft.getMinecraft().addScheduledTask(task);
    }

    @Override
    public void log(String message) {
        LogManager.getLogger(TrystageStatsMod.MODID).info(message);
    }

    @Override
    public void chat(String message) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(message));
        }
    }
}

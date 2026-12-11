package cn.trystage.stats.forge189;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

/** {@link Platform} 的 1.8.9 实现：主线程队列走 {@code Minecraft#addScheduledTask}。 */
final class ForgeStatsPlatform implements Platform {

    static final ForgeStatsPlatform INSTANCE = new ForgeStatsPlatform();

    private ForgeStatsPlatform() {
    }

    @Override
    public void runOnMainThread(Runnable task) {
        Minecraft.getMinecraft().addScheduledTask(task);
    }

    @Override
    public void log(String message) {
        System.out.println("[trystagestats] " + message);
    }

    @Override
    public void chat(String message) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(message));
        }
    }
}

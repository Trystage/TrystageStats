package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Platform impl for 1.7.10. 1.7.10 has no addScheduledTask, so main-thread work is queued and
 * drained from the client tick.
 */
final class ForgeStatsPlatform implements Platform {

    static final ForgeStatsPlatform INSTANCE = new ForgeStatsPlatform();
    private static final ConcurrentLinkedQueue<Runnable> MAIN_QUEUE = new ConcurrentLinkedQueue<>();

    private ForgeStatsPlatform() {
    }

    static void drainMainQueue() {
        Runnable r;
        while ((r = MAIN_QUEUE.poll()) != null) {
            try {
                r.run();
            } catch (Throwable ignored) {
                // never let a queued task kill the tick loop
            }
        }
    }

    @Override
    public void runOnMainThread(Runnable task) {
        MAIN_QUEUE.add(task);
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

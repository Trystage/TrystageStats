package cn.trystage.stats.fabric1201;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 每秒把 TAB 列表里的玩家名灌进缓存（Fabric）。Fabric 没有 TickEvent.Phase，
 * 直接订阅 {@code END_CLIENT_TICK}。
 */
final class OnlinePlayers {

    private static final int INTERVAL_TICKS = 20;

    private static int ticks;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    private static void tick() {
        if (++ticks < INTERVAL_TICKS) {
            return;
        }
        ticks = 0;
        for (String name : online()) {
            ClientRuntime.CACHE.request(name);
        }
    }

    static List<String> online() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getNetworkHandler() == null) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<String>();
        for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
            String name = entry.getProfile().getName();
            if (name != null && !name.isEmpty()) {
                out.add(name);
            }
        }
        return out;
    }
}

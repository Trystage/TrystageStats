package cn.trystage.stats.fabric1211;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 每秒把 TAB 列表里的玩家名灌进缓存。由 {@code MinecraftMixin} 在 {@code Minecraft#tick}
 * 结尾驱动，不依赖 fabric-api 的生命周期回调。
 */
public final class OnlinePlayers {

    private static final int INTERVAL_TICKS = 20;

    private static int ticks;

    private OnlinePlayers() {
    }

    public static void tick() {
        if (++ticks < INTERVAL_TICKS) {
            return;
        }
        ticks = 0;
        for (String name : online()) {
            ClientRuntime.CACHE.request(name);
        }
    }

    public static List<String> online() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<String>();
        for (PlayerInfo info : connection.getOnlinePlayers()) {
            String name = info.getProfile().name();
            if (name != null && !name.isEmpty()) {
                out.add(name);
            }
        }
        return out;
    }
}

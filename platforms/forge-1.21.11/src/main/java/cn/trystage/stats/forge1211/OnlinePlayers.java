package cn.trystage.stats.forge1211;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 每秒把 TAB 列表里的玩家名灌进缓存（1.21.11）。
 *
 * <p>总线迁移后 tick 事件没有 {@code Phase} 字段了，直接拆成 {@code Pre} / {@code Post} 两个类，
 * 这里订阅 Post（相当于旧版的 END）。
 */
final class OnlinePlayers {

    private static final int INTERVAL_TICKS = 20;

    private int ticks;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent.Post event) {
        StatsConfig.bindOnce();
        if (++ticks < INTERVAL_TICKS) {
            return;
        }
        ticks = 0;
        for (String name : online()) {
            ClientRuntime.CACHE.request(name);
        }
    }

    /** 当前世界的玩家名快照；渲染线程可调。 */
    static List<String> online() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<String>();
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
            // 1.21.11 的 GameProfile 是 record，getName() 变成 name()
            String name = info.getProfile().name();
            if (name != null && !name.isEmpty()) {
                out.add(name);
            }
        }
        return out;
    }
}

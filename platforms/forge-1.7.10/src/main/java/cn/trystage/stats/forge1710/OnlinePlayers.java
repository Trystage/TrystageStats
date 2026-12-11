package cn.trystage.stats.forge1710;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 每秒把 TAB 列表里的玩家名灌进缓存（1.7.10 的 ClientTickEvent 没有 Phase，按计数节流）。 */
final class OnlinePlayers {

    private static final int INTERVAL_TICKS = 20;

    private int ticks;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (++ticks < INTERVAL_TICKS) {
            return;
        }
        ticks = 0;
        for (String name : online()) {
            TrystageStatsMod.cache.request(name);
        }
    }

    static List<String> online() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getNetHandler() == null) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<String>();
        for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
            String name = info.getGameProfile().getName();
            if (name != null && !name.isEmpty()) {
                out.add(name);
            }
        }
        return out;
    }
}

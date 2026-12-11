package cn.trystage.stats.fabric1211;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

/**
 * 连接状态观察：1.21.11 模块不依赖 fabric-api 的 {@code ClientPlayConnectionEvents}，
 * 这里在客户端 tick 里比较 {@code getConnection()} 引用，借用"连接对象变了"判断进出服务器。
 */
public final class NetWatcher {

    private static ClientPacketListener last;

    private NetWatcher() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener conn = mc.getConnection();
        if (conn == last) {
            return;
        }
        if (last != null) {
            ClientRuntime.SESSION.onLogout();
        }
        if (conn != null) {
            ClientRuntime.SESSION.onLogin();
        }
        last = conn;
    }
}

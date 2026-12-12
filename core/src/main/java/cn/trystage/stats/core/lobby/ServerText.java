package cn.trystage.stats.core.lobby;

import java.util.HashMap;
import java.util.Map;

/**
 * 服务器直接把「翻译 key」当正文发过来时（客户端没有对应 lang，就会原样显示 key），
 * 这里把常见的几个换成能看懂的中文。
 */
public final class ServerText {

    private static final Map<String, String> FRIENDLY = new HashMap<String, String>();

    static {
        FRIENDLY.put("player-key-replaced", "§a已更换新的查询 KEY");
        FRIENDLY.put("player-key-invalid", "§c查询 KEY 无效");
        FRIENDLY.put("player-key-missing", "§c还没有查询 KEY，先用 /api new 申请");
        FRIENDLY.put("player-not-found", "§c游戏内查不到这个玩家");
        FRIENDLY.put("api-error", "§c查询服务暂时不可用");
    }

    private ServerText() {
    }

    /**
     * @param line 一行原始聊天（可带 {@code §} 颜色码）
     * @return 有对照就返回中文，没有就返回 {@code null}
     */
    public static String friendly(String line) {
        if (line == null) {
            return null;
        }
        String key = line.trim();
        if (key.isEmpty() || key.length() > 64) {
            return null;
        }
        return FRIENDLY.get(key);
    }
}

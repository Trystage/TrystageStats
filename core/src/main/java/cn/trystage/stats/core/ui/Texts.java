package cn.trystage.stats.core.ui;

import java.util.Locale;

/**
 * 所有给玩家看的硬编码文案。平台模块不许再自己拼 § 字符串，统一从这里取，
 * 这样 Forge / Fabric / 以后的版本模块看到的字完全一样。
 */
public final class Texts {

    private Texts() {
    }

    // ===== 面板 =====

    public static final String KEY_MISSING_HEADER = "§c未设置 key §7— 输入 §f/tvs key <key>";

    // ===== /levelhead =====

    public static String levelHeadShow(boolean on, String mode) {
        return "§7头顶战绩：" + (on ? "§a开" : "§7关") + " §7指标：§f" + mode;
    }

    public static final String LEVEL_HEAD_USAGE =
            "§7/levelhead <bedwars_level|bedwars_fkdr|bedwars_wins|bedwars_games"
                    + "|duels_kd|duels_wins|practice_kills|on|off>";

    public static String levelHeadToggled(boolean on) {
        return on ? "§a头顶战绩：开" : "§7头顶战绩：关";
    }

    public static String levelHeadMode(String mode) {
        return "§a头顶战绩已切换为 §f" + mode;
    }

    // ===== /overlay =====

    public static String overlayToggled(boolean on) {
        return on ? "§a战绩面板：开" : "§7战绩面板：关";
    }

    public static String scaleShow(float scale) {
        return "§7面板缩放：§f" + f2(scale) + "§7；聊天栏里输入 §f/overlay scale <0.5~2.0>§7 实时预览，回车生效";
    }

    public static String scaleSet(float scale) {
        return "§a面板缩放已改为 §f" + f2(scale);
    }

    public static String typeShow(String type) {
        return "§7面板类型：§f" + type;
    }

    public static final String TYPE_OPTIONS = "§7可选：§fbedwars§7/§fduels§7/§fpractice";

    public static final String TYPE_HINT = "§7切换用 §f/overlay type <类型>";

    public static String typeSet(String now, String header) {
        return "§a面板类型已切换为 §f" + now + " §7→ 表头将显示 §f" + header;
    }

    // ===== /moveui =====

    public static String positionShow(int x, int y, String anchor, float scale) {
        return "§7当前面板：位置 §f" + x + " " + y + "§7，对齐 §f" + anchor + "§7，缩放 §f" + f2(scale);
    }

    public static final String POSITION_HELP =
            "§7聊天栏打开后：按住面板拖动=挪位置（标题靠近吸附轴——屏幕 1/4、1/2、3/4 横竖线，"
                    + "交点 9 个——自动吸附）；按住右下角小方块拖拽=改大小；"
                    + "§f/moveui <x> <y>§7 手动位置，§f/moveui center§7 回默认";

    public static String positionMoved(int x, int y) {
        return "§a面板位置已改为 §f" + x + " " + y + "§7（对齐切回 free）";
    }

    // ===== /tvs key =====

    public static final String KEY_USAGE = "§c用法：/tvs key <key>";

    public static String keySaved(String masked, String configFileName) {
        return "§a接口 key 已保存：§f" + masked + " §7（已写入 " + configFileName + "）";
    }

    public static String verifying(String self) {
        return "§7正在用 §f" + self + "§7 校验 key…";
    }

    // ===== /tvs status =====

    public static String statusKey(String maskedOrNull) {
        return "§7key：" + (maskedOrNull == null ? "§c未设置 §7用 §f/tvs key <key>" : "§a已设置 §f" + maskedOrNull);
    }

    public static String statusRequests(int requests, int cached, int hits) {
        return "§7接口请求 §f" + requests + " §7次，缓存 §f" + cached + " §7人，命中 §f" + hits + " §7次";
    }

    public static String statusPanel(boolean overlay, int x, int y, String anchor,
                                     float scale, String type, int maxRows, boolean levelHead) {
        return "§7面板：" + (overlay ? "§a开" : "§7关") + " §7位置 §f" + x + " " + y
                + " §7对齐 §f" + anchor + " §7缩放 §f" + scale + " §7类型 §f" + type
                + " §7最多 §f" + maxRows + " §7行；头顶：" + (levelHead ? "§a开" : "§7关");
    }

    public static String statusSelf(String self, String desc) {
        return "§7自己（§f" + self + "§7）：" + desc;
    }

    public static final String NOT_QUERIED = "§8还没查过";

    // ===== key 校验结果 =====

    public static final String VERIFY_NO_RESULT = "§7校验没拿到结果，稍后敲 §f/tvs status§7 看";
    public static final String VERIFY_OK = "§akey 有效 §7（已查到该玩家的数据）";
    public static final String VERIFY_UNAUTHORIZED = "§ckey 无效 §7（接口返回 401/403，去服务器 §f/api new§7 重新要一个）";
    public static final String VERIFY_NO_KEY = "§ckey 是空的 §7，用 §f/tvs key <key>";
    public static final String VERIFY_NO_DATA = "§akey 有效 §7（只是这个名字没有起床数据）";
    public static final String VERIFY_RATE_LIMITED = "§ekey 有效但被限流 §7，过一会儿再试";

    public static String verifyNetworkError(String message) {
        return "§ckey 校验时网络不通 §7：" + message;
    }

    public static String verifyFailed(String status, String message) {
        return "§ckey 校验失败 §7：" + status
                + (message == null || message.isEmpty() ? "" : " " + message);
    }

    /** 只露头尾，中间用点：46046f7c…f21a。 */
    public static String mask(String key) {
        if (key == null || key.length() <= 12) {
            return "****";
        }
        return key.substring(0, 8) + "…" + key.substring(key.length() - 4);
    }

    public static String f2(float v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}

package cn.trystage.stats.core.i18n;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 全局翻译表。平台层装好 {@link Localizer} 之前（比如单元测试）用内置中文表兜底。
 */
public final class Localizers {

    private static final Map<String, String> FALLBACK = new HashMap<String, String>();

    static {
        // 面板
        FALLBACK.put("trystagestats.key.missing_header", "§c未设置 key §7— 输入 §f/tvs key <key>");
        FALLBACK.put("trystagestats.overlay.title.bedwars", "起床战争");
        FALLBACK.put("trystagestats.overlay.title.duels", "决斗游戏");
        FALLBACK.put("trystagestats.overlay.title.practice", "现代决斗");
        FALLBACK.put("trystagestats.overlay.title.unknown", "未知");
        FALLBACK.put("trystagestats.overlay.waiting", "等待 /who");
        FALLBACK.put("trystagestats.overlay.pending.querying", "§8查询中");
        FALLBACK.put("trystagestats.overlay.pending.empty", "§8无起床数据");
        FALLBACK.put("trystagestats.overlay.pending.no_record", "§8无记录");
        FALLBACK.put("trystagestats.overlay.pending.rate_limited", "§8被限流");
        FALLBACK.put("trystagestats.overlay.pending.network", "§8网络错误");
        FALLBACK.put("trystagestats.overlay.pending.bad_key", "§8Key 无效");
        FALLBACK.put("trystagestats.overlay.pending.failed", "§8查询失败");

        // /levelhead
        FALLBACK.put("trystagestats.levelhead.show", "§7头顶战绩：%s §7指标：§f%s");
        FALLBACK.put("trystagestats.levelhead.on", "§a开");
        FALLBACK.put("trystagestats.levelhead.off", "§7关");
        FALLBACK.put("trystagestats.levelhead.usage",
                "§7/levelhead <bedwars_level|bedwars_fkdr|bedwars_wins|bedwars_games"
                        + "|duels_kd|duels_wins|practice_kills|on|off>");
        FALLBACK.put("trystagestats.levelhead.toggled_on", "§a头顶战绩：开");
        FALLBACK.put("trystagestats.levelhead.toggled_off", "§7头顶战绩：关");
        FALLBACK.put("trystagestats.levelhead.mode", "§a头顶战绩已切换为 §f%s");

        // 头顶行
        FALLBACK.put("trystagestats.levelhead.line.level", "§f起床等级：%s[%s✩] ");
        FALLBACK.put("trystagestats.levelhead.line.fkdr", "§f起床 FKDR：%s%s");
        FALLBACK.put("trystagestats.levelhead.line.wins", "§f起床胜场：%s%s");
        FALLBACK.put("trystagestats.levelhead.line.games", "§f起床场次：§e%s");
        FALLBACK.put("trystagestats.levelhead.line.duels_kd", "§f决斗 KD：§e%s");
        FALLBACK.put("trystagestats.levelhead.line.duels_wins", "§f决斗胜场：%s%s");
        FALLBACK.put("trystagestats.levelhead.line.practice_kills", "§f现代决斗击杀：§e%s");

        // /overlay
        FALLBACK.put("trystagestats.overlay.toggled_on", "§a战绩面板：开");
        FALLBACK.put("trystagestats.overlay.toggled_off", "§7战绩面板：关");
        FALLBACK.put("trystagestats.overlay.scale.show", "§7面板缩放：§f%s§7；聊天栏里输入 §f/overlay scale <0.5~2.0>§7 实时预览，回车生效");
        FALLBACK.put("trystagestats.overlay.scale.set", "§a面板缩放已改为 §f%s");
        FALLBACK.put("trystagestats.overlay.type.show", "§7面板类型：§f%s");
        FALLBACK.put("trystagestats.overlay.type.options", "§7可选：§fbedwars§7/§fduels§7/§fpractice");
        FALLBACK.put("trystagestats.overlay.type.hint", "§7切换用 §f/overlay type <类型>");
        FALLBACK.put("trystagestats.overlay.type.set", "§a面板类型已切换为 §f%s §7→ 表头将显示 §f%s");

        // /moveui
        FALLBACK.put("trystagestats.moveui.show", "§7当前面板：位置 §f%s %s§7，对齐 §f%s§7，缩放 §f%s");
        FALLBACK.put("trystagestats.moveui.help",
                "§7聊天栏打开后：按住面板拖动=挪位置（标题靠近吸附轴——屏幕 1/4、1/2、3/4 横竖线，"
                        + "交点 9 个——自动吸附）；按住右下角小方块拖拽=改大小；"
                        + "§f/moveui <x> <y>§7 手动位置，§f/moveui center§7 回默认");
        FALLBACK.put("trystagestats.moveui.moved", "§a面板位置已改为 §f%s %s§7（对齐切回 free）");

        // /tvs key
        FALLBACK.put("trystagestats.key.usage", "§c用法：/tvs key <key>");
        FALLBACK.put("trystagestats.key.saved", "§a接口 key 已保存：§f%s §7（已写入 %s）");
        FALLBACK.put("trystagestats.key.verifying", "§7正在用 §f%s§7 校验 key…");

        // /tvs status
        FALLBACK.put("trystagestats.status.key_set", "§7key：§a已设置 §f%s");
        FALLBACK.put("trystagestats.status.key_missing", "§7key：§c未设置 §7用 §f/tvs key <key>");
        FALLBACK.put("trystagestats.status.requests", "§7接口请求 §f%s §7次，缓存 §f%s §7人，命中 §f%s §7次");
        FALLBACK.put("trystagestats.status.panel", "§7面板：%s §7位置 §f%s %s §7对齐 §f%s §7缩放 §f%s §7类型 §f%s §7最多 §f%s §7行；头顶：%s");
        FALLBACK.put("trystagestats.status.self", "§7自己（§f%s§7）：%s");
        FALLBACK.put("trystagestats.status.not_queried", "§8还没查过");

        // 校验结果
        FALLBACK.put("trystagestats.verify.no_result", "§7校验没拿到结果，稍后敲 §f/tvs status§7 看");
        FALLBACK.put("trystagestats.verify.ok", "§akey 有效 §7（已查到该玩家的数据）");
        FALLBACK.put("trystagestats.verify.unauthorized", "§ckey 无效 §7（接口返回 401/403，去服务器 §f/api new§7 重新要一个）");
        FALLBACK.put("trystagestats.verify.no_key", "§ckey 是空的 §7，用 §f/tvs key <key>");
        FALLBACK.put("trystagestats.verify.no_data", "§akey 有效 §7（只是这个名字没有起床数据）");
        FALLBACK.put("trystagestats.verify.rate_limited", "§ekey 有效但被限流 §7，过一会儿再试");
        FALLBACK.put("trystagestats.verify.network", "§ckey 校验时网络不通 §7：%s");
        FALLBACK.put("trystagestats.verify.failed", "§ckey 校验失败 §7：%s%s");

        // 通用
        FALLBACK.put("trystagestats.common.on", "§a开");
        FALLBACK.put("trystagestats.common.off", "§7关");
    }

    private static Localizer current = new FallbackLocalizer();

    private Localizers() {
    }

    /** 平台层在客户端初始化时调用一次。 */
    public static void set(Localizer localizer) {
        if (localizer != null) {
            current = localizer;
        }
    }

    /** 恢复内置中文表，主要给单元测试用。 */
    public static void reset() {
        current = new FallbackLocalizer();
    }

    /**
     * @param key  语言键
     * @param args {@code String.format} 风格的参数
     */
    public static String tr(String key, Object... args) {
        String s = current.tr(key, args);
        if (s != null) {
            return s;
        }
        return fallback(key, args);
    }

    private static String fallback(String key, Object... args) {
        String pattern = FALLBACK.get(key);
        if (pattern == null) {
            return key;
        }
        return args == null || args.length == 0
                ? pattern
                : String.format(Locale.ROOT, pattern, args);
    }

    /** 内置中文兜底：键缺失时返回键名。 */
    private static final class FallbackLocalizer implements Localizer {
        @Override
        public String tr(String key, Object... args) {
            String pattern = FALLBACK.get(key);
            if (pattern == null) {
                return key;
            }
            return args == null || args.length == 0
                    ? pattern
                    : String.format(Locale.ROOT, pattern, args);
        }
    }
}

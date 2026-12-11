package cn.trystage.stats.core.ui;

import java.util.HashMap;
import java.util.Map;

/**
 * 把上游 {@code rank} / {@code packageRank} / {@code rankPlusColor} 渲染成游戏内可见的段位前缀。
 *
 * <p>规则取自 LuckPerms 组级前缀：{@code _PLUS} 拆成 '+' 段，段位括号用各自主题色，
 * 「+」段颜色可被 {@code rankPlusColor} 覆盖。owner/admin/gm/build 在游戏内统一显示为
 * 红括号蓝字 {@code [T]}，不带段位字样；helper/staffalt 没有组级前缀，因此不显示。
 */
public final class RankFormatter {

    /** owner/admin/gm/build 共用的通用标记。 */
    private static final String T_MARK = "§c[§9T§c]";

    /** Hypixel 风格色名 → §色码。 */
    private static final Map<String, String> COLORS = new HashMap<String, String>(16);
    /** 段位值 → 前缀模板。 */
    private static final Map<String, String> TEMPLATES = new HashMap<String, String>(16);

    static {
        String[] names = {"BLACK", "DARK_BLUE", "DARK_GREEN", "DARK_AQUA", "DARK_RED", "DARK_PURPLE",
                "GOLD", "GRAY", "DARK_GRAY", "BLUE", "GREEN", "AQUA", "RED", "LIGHT_PURPLE", "YELLOW", "WHITE"};
        for (int i = 0; i < names.length; i++) {
            COLORS.put(names[i], "§" + "0123456789abcdef".charAt(i));
        }

        TEMPLATES.put("DEFAULT", "");
        TEMPLATES.put("V", "§a[VIP]");
        TEMPLATES.put("VIP", "§a[VIP]");
        TEMPLATES.put("VIP_PLUS", "§a[VIP§6+§a]");
        TEMPLATES.put("MVP", "§b[MVP]");
        TEMPLATES.put("MVP_PLUS", "§b[MVP§c+§b]");
        TEMPLATES.put("MVP_PLUS_PLUS", "§6[MVP§c++§6]");
        TEMPLATES.put("YOUTUBE", "§c[§fYOUTUBE§c]");
        TEMPLATES.put("BILIBILI", "§d[Bilibili]");
        TEMPLATES.put("OWNER", T_MARK);
        TEMPLATES.put("ADMIN", T_MARK);
        TEMPLATES.put("GM", T_MARK);
        TEMPLATES.put("GAME_MASTER", T_MARK);
        TEMPLATES.put("BUILD", T_MARK);
        TEMPLATES.put("BUILD_PLUS", T_MARK);
        TEMPLATES.put("BUILDER", T_MARK);
        TEMPLATES.put("HELPER", "");
        TEMPLATES.put("STAFFALT", "");
    }

    private RankFormatter() {
    }

    /** 段位前缀，无前缀返回 ""。{@code rank} 优先，取不到才回退 {@code packageRank}。 */
    public static String prefix(String rank, String packageRank, String plusColor) {
        String t = template(rank);
        if (t == null || t.isEmpty()) {
            String p = template(packageRank);
            if (p != null) {
                t = p;
            }
        }
        if (t == null || t.isEmpty()) {
            return "";
        }
        return applyPlusColor(t, plusColor);
    }

    /** 名字该用的颜色：前缀里最后一个生效色码；无前缀时用灰色。 */
    public static String nameColor(String rank, String packageRank, String plusColor) {
        String p = prefix(rank, packageRank, plusColor);
        int at = p.lastIndexOf('§');
        if (at < 0 || at + 1 >= p.length()) {
            return "§7";
        }
        return p.substring(at, at + 2);
    }

    /** 前缀 + 名字，中间一个空格；无前缀时名字灰色。 */
    public static String nameWithPrefix(String rank, String packageRank, String plusColor, String name) {
        String n = name == null ? "" : name;
        String p = prefix(rank, packageRank, plusColor);
        if (p.isEmpty()) {
            return "§7" + n;
        }
        return p + " " + nameColor(rank, packageRank, plusColor) + n;
    }

    /** 段位显示文本，如 {@code [MVP++]}；无段位返回 ""。只用于卡片/调试，不进游戏前缀。 */
    public static String label(String rank, String packageRank) {
        String t = template(rank);
        if (t == null || t.isEmpty()) {
            t = template(packageRank);
        }
        if (t == null || t.isEmpty()) {
            return "";
        }
        String plain = t.replaceAll("§.", "");
        return plain.trim();
    }

    private static String template(String value) {
        if (value == null) {
            return null;
        }
        String v = value.trim().toUpperCase(java.util.Locale.ROOT);
        return v.isEmpty() ? null : TEMPLATES.get(v);
    }

    /** 只覆盖紧邻「+」串的色码，无「+」段或色名未知时原样返回。 */
    private static String applyPlusColor(String text, String plusColor) {
        if (plusColor == null || plusColor.trim().isEmpty()) {
            return text;
        }
        String code = COLORS.get(plusColor.trim().toUpperCase(java.util.Locale.ROOT));
        if (code == null) {
            return text;
        }
        int plus = text.indexOf('+');
        if (plus < 0) {
            return text;
        }
        int at = text.lastIndexOf('§', plus);
        if (at < 0 || plus - at != 2) {
            return text;
        }
        return text.substring(0, at) + code + text.substring(plus);
    }
}

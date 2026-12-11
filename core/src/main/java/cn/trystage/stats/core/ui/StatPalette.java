package cn.trystage.stats.core.ui;

/**
 * 战绩数字的配色规则。
 *
 * <p>阈值完全按你给的规格（对 FK 数与 FKDR 都适用同一组数值）：
 * <pre>
 *   &lt; 0.7        §7 灰
 *   0.7 ~ 2       §f 白
 *   2 ~ 5         §e 黄
 *   5 ~ 10        §9 蓝
 *   10 ~ 40       §5 紫
 *   &gt;= 40        §c 红
 * </pre>
 * Wins 单独一条规则：超过 1000 用白色，否则灰色。WLR 与 FKDR 同一套桶。
 */
public final class StatPalette {

    public static final String GRAY = "§7";
    public static final String WHITE = "§f";
    public static final String YELLOW = "§e";
    public static final String BLUE = "§9";
    public static final String PURPLE = "§5";
    public static final String RED = "§c";

    /** 分桶边界，升序。 */
    public static final double B_GRAY = 0.7D;
    public static final double B_WHITE = 2.0D;
    public static final double B_YELLOW = 5.0D;
    public static final double B_BLUE = 10.0D;
    public static final double B_PURPLE = 40.0D;

    public static final int WINS_THRESHOLD = 1000;

    private StatPalette() {
    }

    /** 通用分桶：负数或 NaN 视为灰。 */
    public static String bucket(double v) {
        if (Double.isNaN(v) || v < B_GRAY) {
            return GRAY;
        }
        if (v < B_WHITE) {
            return WHITE;
        }
        if (v < B_YELLOW) {
            return YELLOW;
        }
        if (v < B_BLUE) {
            return BLUE;
        }
        if (v < B_PURPLE) {
            return PURPLE;
        }
        return RED;
    }

    /** FK 数（final kills）配色。 */
    public static String colorForFk(long fk) {
        return bucket((double) fk);
    }

    /** FKDR 配色。 */
    public static String colorForFkdr(double fkdr) {
        return bucket(fkdr);
    }

    /** WLR 配色，与 FKDR 同桶。 */
    public static String colorForWlr(double wlr) {
        return bucket(wlr);
    }

    /** Wins 配色：&gt;1000 白，否则灰。 */
    public static String colorForWins(long wins) {
        return wins > WINS_THRESHOLD ? WHITE : GRAY;
    }

    /**
     * 等级（★）配色：按服务器 prefix 等级表分段，与床Wars prefix-xp-rewards 一致。
     * <pre>
     *   1 ~ 99     §7 灰
     *   100 ~ 199  §f 白
     *   200 ~ 299  §6 金
     *   300 ~ 399  §b 浅蓝
     *   400 ~ 499  §2 深绿
     *   500 ~ 599  §3 深青
     *   600 ~ 699  §4 深红
     *   700 ~ 799  §d 浅紫
     *   800 ~ 899  §1 深蓝
     *   900 ~ 999  §5 紫
     *   其他       §7 灰
     * </pre>
     */
    public static String colorForLevel(int level) {
        if (level < 100 || level >= 1000) {
            return GRAY;
        }
        switch (level / 100) {
            case 1:
                return WHITE;
            case 2:
                return "§6";
            case 3:
                return "§b";
            case 4:
                return "§2";
            case 5:
                return "§3";
            case 6:
                return "§4";
            case 7:
                return "§d";
            case 8:
                return "§1";
            default:
                return PURPLE;
        }
    }

    /** 分档名，调试用。 */
    public static String tierName(double v) {
        String c = bucket(v);
        if (GRAY.equals(c)) {
            return "gray";
        }
        if (WHITE.equals(c)) {
            return "white";
        }
        if (YELLOW.equals(c)) {
            return "yellow";
        }
        if (BLUE.equals(c)) {
            return "blue";
        }
        if (PURPLE.equals(c)) {
            return "purple";
        }
        return "red";
    }

    /**
     * 把 {@code "§e"} 这类色码转成 ARGB，供面板底色条 / 高亮用；非法输入按灰色处理。
     */
    public static int argb(String code, int alpha) {
        int rgb = 0xAAAAAA;
        if (code != null && code.length() >= 2 && code.charAt(0) == '§') {
            int idx = "0123456789abcdef".indexOf(Character.toLowerCase(code.charAt(1)));
            if (idx >= 0) {
                int[] table = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
                        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
                rgb = table[idx];
            }
        }
        return (alpha << 24) | rgb;
    }
}

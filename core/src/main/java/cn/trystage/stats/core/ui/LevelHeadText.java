package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.i18n.Localizers;
import cn.trystage.stats.core.model.PlayerStats;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/** 头顶战绩那一行的文案与可选指标。平台模块只负责画，文案/配色全在这里。 */
public final class LevelHeadText {

    /** 一行名牌的间距（与世界里名牌堆叠的步进一致）。 */
    public static final double NAME_TAG_STEP = 0.25D;

    /** 指标 id，顺序即命令补全顺序。 */
    public static final Set<String> MODES;

    static {
        Set<String> m = new LinkedHashSet<String>();
        m.add("bedwars_level");
        m.add("bedwars_fkdr");
        m.add("bedwars_wins");
        m.add("bedwars_games");
        m.add("duels_kd");
        m.add("duels_wins");
        m.add("practice_kills");
        MODES = Collections.unmodifiableSet(m);
    }

    private LevelHeadText() {
    }

    public static boolean isMode(String mode) {
        return mode != null && MODES.contains(mode);
    }

    /** 指标 id → 完整一行（带 § 颜色）。未知值回落 bedwars_level，和旧配置兼容。 */
    public static String text(PlayerStats stats, String mode) {
        if (stats == null) {
            return "";
        }
        String m = mode == null ? "" : mode;
        switch (m) {
            case "bedwars_fkdr": {
                double fkdr = stats.finalKd();
                return Localizers.tr("trystagestats.levelhead.line.fkdr",
                        StatPalette.colorForFkdr(fkdr), String.format(Locale.ROOT, "%.2f", fkdr));
            }
            case "bedwars_wins":
                return Localizers.tr("trystagestats.levelhead.line.wins",
                        StatPalette.colorForWins(stats.bwWins), String.valueOf(stats.bwWins));
            case "bedwars_games":
                return Localizers.tr("trystagestats.levelhead.line.games", String.valueOf(stats.bwGames));
            case "duels_kd":
                return Localizers.tr("trystagestats.levelhead.line.duels_kd",
                        String.format(Locale.ROOT, "%.2f", stats.duelsKd()));
            case "duels_wins":
                return Localizers.tr("trystagestats.levelhead.line.duels_wins",
                        StatPalette.colorForWins(stats.duelsWins), String.valueOf(stats.duelsWins));
            case "practice_kills":
                return Localizers.tr("trystagestats.levelhead.line.practice_kills", String.valueOf(stats.practiceKills));
            default:
                return Localizers.tr("trystagestats.levelhead.line.level",
                        StatPalette.colorForLevel(stats.bedwarsLevel), String.valueOf(stats.bedwarsLevel));
        }
    }

    /**
     * 头顶渲染的抬高量：基础抬一个名牌间距；服务器用 belowname objective 在名牌下挂 ping 之类时，
     * 名牌区变高，再多让一个间距，避免叠字。
     */
    public static double offsetY(double nameTagOffsetY, boolean belowNameObjective) {
        return nameTagOffsetY + NAME_TAG_STEP + (belowNameObjective ? NAME_TAG_STEP : 0.0D);
    }

    /** 命令补全 / 帮助里用的指标列表（含 on/off 之外的顺序），用 "|" 拼。 */
    public static String joinModes(String separator) {
        StringBuilder sb = new StringBuilder();
        for (String m : MODES) {
            if (sb.length() > 0) {
                sb.append(separator);
            }
            sb.append(m);
        }
        return sb.toString();
    }
}

package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.model.PlayerStats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Overlay 列表的纯数据层：把"当前世界里的玩家名"变成一行行可直接绘制的 § 彩色文本。
 *
 * <p>每行结构（最左是称号+名字，和你给的规格一致）：
 * <pre>
 *   §b[MVP§c+§b] §bName §8| §7FK §e412 §8| §e2.82 §7FKDR §8| §f411 §7W
 *                §8| §e0.75 §7WLR §8| §7412 §7K §8| §7★22
 * </pre>
 *
 * <p>排序：有数据按 FKDR 降序，无数据沉底（按名字字母序）。平台层只负责拿坐标画字符串，
 * 不做任何判断，这样 8 个版本模块的渲染代码能压到几十行。
 */
public final class OverlayLayout {

    /**
     * Overlay 面板类型。id 是字符串（配置 overlayType 直接存它），
     * 之后接外置数据源时在这里加新类型即可，配置文件格式不变。
     */
    public static final Set<String> TYPES;

    static {
        Set<String> t = new LinkedHashSet<String>();
        t.add("stats");         // 全量行：★等级|K|W|WLR|FK|FKDR（默认）
        t.add("bedwars_fkdr");  // 起床聚焦：★等级|FK|FKDR
        t.add("bedwars_wins");  // 起床胜场：W|L|WLR
        t.add("bedwars_games"); // 起床场次：Games|W|L|WR
        t.add("duels_kd");      // Duels：ELO|K|D|KD
        t.add("practice_kills");// 练习：K|D|KD
        t.add("bilibili");      // Bilibili 绑定（socialMedia.links.BILIBILI）
        TYPES = Collections.unmodifiableSet(t);
    }

    /** 平台字形宽度测量，MC 侧用 {@code FontRenderer.getStringWidth} 实现。 */
    public interface Metrics {
        int width(String text);
    }

    /** 一行。 */
    public static final class Row {
        public final String name;
        /** 已带 § 颜色码的完整行文本。 */
        public final String text;
        /** 该行主色（按 FKDR 分桶），给左侧色条用。 */
        public final String tierColor;
        /** 排序键，FKDR；无数据为 -1。 */
        public final double sortKey;
        public final boolean known;

        Row(String name, String text, String tierColor, double sortKey, boolean known) {
            this.name = name;
            this.text = text;
            this.tierColor = tierColor;
            this.sortKey = sortKey;
            this.known = known;
        }

        public int width(Metrics m) {
            return m.width(text);
        }
    }

    private OverlayLayout() {
    }

    /** 生成列表（默认 stats 类型）。 */
    public static List<Row> build(Iterable<String> names, StatsCache cache, int maxRows) {
        return build(names, cache, maxRows, "stats");
    }

    /**
     * 按类型生成列表。
     *
     * @param names  当前世界玩家名（可含重复，自动去重并保持首次出现顺序）
     * @param cache  已发起过请求的缓存；没命中就显示"查询中"
     * @param maxRows 最多几行，&lt;=0 表示不限
     * @param type   面板类型，见 {@link #TYPES}；非法值回落 stats
     */
    public static List<Row> build(Iterable<String> names, StatsCache cache, int maxRows, String type) {
        String t = type == null || !TYPES.contains(type) ? "stats" : type;
        Set<String> seen = new LinkedHashSet<String>();
        for (String n : names) {
            if (n != null && !n.isEmpty()) {
                seen.add(n);
            }
        }
        List<Row> known = new ArrayList<Row>(seen.size());
        List<Row> unknown = new ArrayList<Row>(seen.size());
        for (String n : seen) {
            ApiResult r = cache == null ? null : cache.peek(n);
            if (r != null && r.isOk() && r.stats != null) {
                known.add(ofStats(r.stats, t));
            } else {
                unknown.add(ofPending(n, r));
            }
        }
        Collections.sort(known, new Comparator<Row>() {
            @Override
            public int compare(Row a, Row b) {
                int c = Double.compare(b.sortKey, a.sortKey);
                return c != 0 ? c : a.name.compareToIgnoreCase(b.name);
            }
        });
        Collections.sort(unknown, new Comparator<Row>() {
            @Override
            public int compare(Row a, Row b) {
                return a.name.compareToIgnoreCase(b.name);
            }
        });
        List<Row> out = new ArrayList<Row>(known.size() + unknown.size());
        out.addAll(known);
        out.addAll(unknown);
        if (maxRows > 0 && out.size() > maxRows) {
            return new ArrayList<Row>(out.subList(0, maxRows));
        }
        return out;
    }

    /** 单个玩家的行：称号+名字 + 战绩片段（默认 stats 类型）。 */
    public static Row ofStats(PlayerStats s) {
        return ofStats(s, "stats");
    }

    /** 按类型的单个玩家行：称号+名字 + 对应类型的战绩片段。 */
    public static Row ofStats(PlayerStats s, String type) {
        String head = line(s, type);
        String text = RankFormatter.nameWithPrefix(s.rank, s.packageRank, s.rankPlusColor, s.name) + " §8| " + head;
        return new Row(s.name, text, tierColor(s, type), sortKey(s, type), true);
    }

    /** 某类型的行内战绩片段（不带名字）。未知类型回落全量行。 */
    private static String line(PlayerStats s, String type) {
        if ("bedwars_fkdr".equals(type)) {
            double fkdr = s.finalKd();
            String c = StatPalette.colorForFkdr(fkdr);
            return StatPalette.colorForLevel(s.bedwarsLevel) + "★" + s.bedwarsLevel
                    + " §8| §7FK " + c + s.bwFinalKills
                    + " §8| " + c + fmt2(fkdr) + " §7FKDR";
        }
        if ("duels_kd".equals(type)) {
            double kd = s.duelsKd();
            String c = StatPalette.bucket(kd);
            return "§7ELO §f" + s.duelsElo
                    + " §8| §7K §f" + s.duelsKills
                    + " §8| §7D §f" + s.duelsDeaths
                    + " §8| " + c + fmt2(kd) + " §7KD";
        }
        if ("bilibili".equals(type)) {
            return s.biliLink == null || s.biliLink.isEmpty()
                    ? "§8未绑定"
                    : "§f" + s.biliLink;
        }
        if ("bedwars_wins".equals(type)) {
            return "§7W §f" + s.bwWins
                    + " §8| §7L §f" + s.bwLosses
                    + " §8| " + StatPalette.colorForWlr(wlr(s)) + fmt2(wlr(s)) + " §7WLR";
        }
        if ("bedwars_games".equals(type)) {
            return "§7Games §f" + s.bwGames
                    + " §8| §7W §f" + s.bwWins
                    + " §8| §7L §f" + s.bwLosses
                    + " §8| §e" + Math.round(s.winRate() * 100.0D) + "% §7WR";
        }
        if ("practice_kills".equals(type)) {
            double kd = s.practiceKd();
            return "§7K §f" + s.practiceKills
                    + " §8| §7D §f" + s.practiceDeaths
                    + " §8| " + StatPalette.bucket(kd) + fmt2(kd) + " §7KD";
        }
        return headLine(s);
    }

    /** 起床胜负比 W/L；0 阵亡按总胜场算（与全量行同一定义）。 */
    private static double wlr(PlayerStats s) {
        return s.bwLosses > 0 ? (double) s.bwWins / (double) s.bwLosses : (double) s.bwWins;
    }

    /** 行主色（左侧色条），按类型取桶。 */
    private static String tierColor(PlayerStats s, String type) {
        if ("duels_kd".equals(type)) {
            return StatPalette.bucket(s.duelsKd());
        }
        if ("bedwars_wins".equals(type)) {
            return StatPalette.colorForWlr(wlr(s));
        }
        if ("bedwars_games".equals(type)) {
            return StatPalette.colorForWins(s.bwGames);
        }
        if ("practice_kills".equals(type)) {
            return StatPalette.bucket(s.practiceKd());
        }
        if ("bilibili".equals(type)) {
            return s.biliLink == null || s.biliLink.isEmpty() ? StatPalette.GRAY : "§d";
        }
        return StatPalette.colorForFkdr(s.finalKd());
    }

    /** 排序键，全部降序：stats/fkdr=FKDR，wins=胜场，games=场次，kd 类=KD，bilibili=已绑定在前。 */
    private static double sortKey(PlayerStats s, String type) {
        if ("duels_kd".equals(type)) {
            return s.duelsKd();
        }
        if ("bedwars_wins".equals(type)) {
            return s.bwWins;
        }
        if ("bedwars_games".equals(type)) {
            return s.bwGames;
        }
        if ("practice_kills".equals(type)) {
            return s.practiceKd();
        }
        if ("bilibili".equals(type)) {
            return s.biliLink == null || s.biliLink.isEmpty() ? 0.0D : 1.0D;
        }
        return s.finalKd();
    }

    /**
     * 不带名字的战绩片段，头顶 LevelHead 与 Overlay 共用，保证两处数字和配色完全一致。
     */
    public static String headLine(PlayerStats s) {
        double fkdr = s.finalKd();
        double wlr = s.bwLosses > 0 ? (double) s.bwWins / (double) s.bwLosses : (double) s.bwWins;
        String fkdrColor = StatPalette.colorForFkdr(fkdr);
        // FK 数字跟 FKDR 同一档染色：这样"2 以上黄、5 以上蓝"说的是同一个人同一档，
        // 不会出现 412 个 FK 的号被按"数量 ≥40"判成红的怪事（colorForFk 保留纯粹按数量染色，供别处用）。

        StringBuilder sb = new StringBuilder(80);
        sb.append(StatPalette.colorForLevel(s.bedwarsLevel)).append('★').append(s.bedwarsLevel);
        sb.append(" §8| §7K ").append(s.bwKills);
        sb.append(" §8| ").append(StatPalette.colorForWins(s.bwWins)).append(s.bwWins).append(" §7W");
        sb.append(" §8| ").append(StatPalette.colorForWlr(wlr)).append(fmt2(wlr)).append(" §7WLR");
        sb.append(" §8| ").append("§7FK ").append(fkdrColor).append(s.bwFinalKills);
        sb.append(" §8| ").append(fkdrColor).append(fmt2(fkdr)).append(" §7FKDR");
        return sb.toString();
    }

    /** 查不到 / 还没查完的行。 */
    public static Row ofPending(String name, ApiResult r) {
        String tail;
        if (r == null) {
            tail = "§8查询中";
        } else if (r.isOk()) {
            tail = "§8无起床数据";
        } else {
            switch (r.status) {
                case NOT_FOUND:
                case NO_PLAYER:
                    tail = "§8无记录";
                    break;
                case RATE_LIMITED:
                    tail = "§8被限流";
                    break;
                case NETWORK_ERROR:
                    tail = "§8网络错误";
                    break;
                case UNAUTHORIZED:
                case NO_KEY:
                    tail = "§8Key 无效";
                    break;
                default:
                    tail = "§8查询失败";
                    break;
            }
        }
        return new Row(name, "§7" + name + " §8| " + tail, StatPalette.GRAY, -1.0D, false);
    }

    /** 表头，例如 {@code §l世界战绩 §7(2/8 已查)}（默认 stats 类型）。 */
    public static String header(int known, int total) {
        return header("stats", known, total);
    }

    /** 按类型的表头；标题随类型变。 */
    public static String header(String type, int known, int total) {
        return "§l" + title(type) + " §7(" + known + "/" + total + " 已查)";
    }

    /** 类型的表头标题。 */
    public static String title(String type) {
        if ("bedwars_fkdr".equals(type)) {
            return "起床 FKDR";
        }
        if ("duels_kd".equals(type)) {
            return "Duels KD";
        }
        if ("bedwars_wins".equals(type)) {
            return "起床 Wins";
        }
        if ("bedwars_games".equals(type)) {
            return "起床 Games";
        }
        if ("practice_kills".equals(type)) {
            return "Practice Kills";
        }
        if ("bilibili".equals(type)) {
            return "Bilibili";
        }
        return "世界战绩";
    }

    static String fmt2(double v) {
        long scaled = Math.round(v * 100.0D);
        long ip = scaled / 100L;
        long fp = Math.abs(scaled % 100L);
        return ip + "." + (fp < 10L ? "0" : "") + fp;
    }
}

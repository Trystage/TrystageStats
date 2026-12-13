package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.i18n.Localizers;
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
     * Overlay 面板类型：按游戏模式整行多指标。
     *
     * <p>不是"单个指标"的开关表——{@code /levelhead} 那套单指标 tag 不要照搬过来：
     * 面板要的是一屏能看全的多个数字，等级头衔那些单值交给头顶。
     */
    public static final String DEFAULT_TYPE = "bedwars";

    public static final Set<String> TYPES;

    static {
        Set<String> t = new LinkedHashSet<String>();
        t.add("bedwars");   // 起床：★等级|K|W|WLR|FK|FKDR（默认）
        t.add("duels");     // Duels：ELO|K|D|KD|WLR
        t.add("practice");  // 练习：K|D|KD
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
        public final double sortKey2;
        public final boolean known;

        Row(String name, String text, String tierColor, double sortKey, boolean known) {
            this(name, text, tierColor, sortKey, 0.0D, known);
        }

        Row(String name, String text, String tierColor, double sortKey, double sortKey2, boolean known) {
            this.name = name;
            this.text = text;
            this.tierColor = tierColor;
            this.sortKey = sortKey;
            this.sortKey2 = sortKey2;
            this.known = known;
        }

        public int width(Metrics m) {
            return m.width(text);
        }
    }

    private OverlayLayout() {
    }

    /** 把任意输入（可能来自旧配置、大小写差异、null）收敛成合法类型 id。 */
    public static String normalize(String type) {
        return type == null || !TYPES.contains(type) ? DEFAULT_TYPE : type;
    }

    /** 生成列表（默认类型）。 */
    public static List<Row> build(Iterable<String> names, StatsCache cache, int maxRows) {
        return build(names, cache, maxRows, DEFAULT_TYPE);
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
        String t = normalize(type);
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
                if (c != 0) {
                    return c;
                }
                int c2 = Double.compare(b.sortKey2, a.sortKey2);
                return c2 != 0 ? c2 : a.name.compareToIgnoreCase(b.name);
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
        return ofStats(s, DEFAULT_TYPE);
    }

    /** 按类型的单个玩家行：称号+名字 + 对应类型的战绩片段。 */
    public static Row ofStats(PlayerStats s, String type) {
        String head = line(s, type);
        String text = RankFormatter.nameWithPrefix(s.rank, s.packageRank, s.rankPlusColor, s.name) + " §8| " + head;
        return new Row(s.name, text, tierColor(s, type), sortKey(s, type), sortKey2(s, type), true);
    }

    /** 某类型的行内战绩片段（不带名字）。只留两三个关键数字，全部带标签。 */
    private static String line(PlayerStats s, String type) {
        if ("duels".equals(type)) {
            double kd = s.duelsKd();
            double wlr = duelsWlr(s);
            return "§7KD " + StatPalette.bucket(kd) + fmt2(kd)
                    + " §8· §7WLR " + StatPalette.colorForWlr(wlr) + fmt2(wlr)
                    + " §8· §7ELO §f" + s.duelsElo;
        }
        if ("practice".equals(type)) {
            double kd = s.practiceKd();
            return "§7K/D " + StatPalette.bucket(kd) + fmt2(kd)
                    + " §8· §7K §f" + s.practiceKills
                    + " §8· §7D §f" + s.practiceDeaths;
        }
        // 起床：等级 + FKDR + WLR，够一眼判断水平了，不再把 K/W/FK 全摊开。
        double fkdr = s.finalKd();
        double wlr = wlr(s);
        return "§7★" + StatPalette.colorForLevel(s.bedwarsLevel) + s.bedwarsLevel
                + " §8· §7FKDR " + StatPalette.colorForFkdr(fkdr) + fmt2(fkdr)
                + " §8· §7WLR " + StatPalette.colorForWlr(wlr) + fmt2(wlr);
    }

    /** 起床胜负比 W/L；0 阵亡按总胜场算（与全量行同一定义）。 */
    private static double wlr(PlayerStats s) {
        return s.bwLosses > 0 ? (double) s.bwWins / (double) s.bwLosses : (double) s.bwWins;
    }

    /** Duels 胜负比；0 败按总胜场算。 */
    private static double duelsWlr(PlayerStats s) {
        return s.duelsLosses > 0 ? (double) s.duelsWins / (double) s.duelsLosses : (double) s.duelsWins;
    }

    /** 行主色（左侧色条），按类型取桶。 */
    private static String tierColor(PlayerStats s, String type) {
        if ("duels".equals(type)) {
            return StatPalette.bucket(s.duelsKd());
        }
        if ("practice".equals(type)) {
            return StatPalette.bucket(s.practiceKd());
        }
        return StatPalette.colorForFkdr(s.finalKd());
    }

    /** 主排序键（全部降序）：起床=星级，Duels=击杀数，练习=击杀数。 */
    private static double sortKey(PlayerStats s, String type) {
        if ("duels".equals(type)) {
            return s.duelsKills;
        }
        if ("practice".equals(type)) {
            return s.practiceKills;
        }
        return s.bedwarsLevel;
    }

    /** 次排序键（主键相同再比，全部降序）：起床=击杀，Duels/练习=KD。 */
    private static double sortKey2(PlayerStats s, String type) {
        if ("duels".equals(type)) {
            return s.duelsKd();
        }
        if ("practice".equals(type)) {
            return s.practiceKd();
        }
        return s.bwKills;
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
        sb.append(StatPalette.colorForLevel(s.bedwarsLevel)
                + "[" + s.bedwarsLevel + "✩]");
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
            tail = Localizers.tr("trystagestats.overlay.pending.querying");
        } else if (r.isOk()) {
            tail = Localizers.tr("trystagestats.overlay.pending.empty");
        } else {
            switch (r.status) {
                case NOT_FOUND:
                case NO_PLAYER:
                    tail = Localizers.tr("trystagestats.overlay.pending.no_record");
                    break;
                case RATE_LIMITED:
                    tail = Localizers.tr("trystagestats.overlay.pending.rate_limited");
                    break;
                case NETWORK_ERROR:
                    tail = Localizers.tr("trystagestats.overlay.pending.network");
                    break;
                case UNAUTHORIZED:
                case NO_KEY:
                    tail = Localizers.tr("trystagestats.overlay.pending.bad_key");
                    break;
                default:
                    tail = Localizers.tr("trystagestats.overlay.pending.failed");
                    break;
            }
        }
        return new Row(name, "§7" + name + " §8| " + tail, StatPalette.GRAY, -1.0D, false);
    }

    /** 表头，例如 {@code §l起床战绩 §7(2/8)}（默认类型）。 */
    public static String header(int known, int total) {
        return header(DEFAULT_TYPE, known, total);
    }

    /**
     * 表头：只写类型名，不再挂 {@code (2/8)} 这种「查了几个人」的计数——面板不是进度条。
     * 参数保留是为了不打断调用方签名。
     */
    public static String header(String type, int known, int total) {
        return "§l" + title(type);
    }

    /** 类型的表头标题。 */
    public static String title(String type) {
        if ("duels".equals(type)) {
            return Localizers.tr("trystagestats.overlay.title.duels");
        }
        if ("practice".equals(type)) {
            return Localizers.tr("trystagestats.overlay.title.practice");
        }
        if ("bedwars".equals(type)) {
            return Localizers.tr("trystagestats.overlay.title.bedwars");
        }
        return Localizers.tr("trystagestats.overlay.title.unknown");
    }

    static String fmt2(double v) {
        long scaled = Math.round(v * 100.0D);
        long ip = scaled / 100L;
        long fp = Math.abs(scaled % 100L);
        return ip + "." + (fp < 10L ? "0" : "") + fp;
    }
}

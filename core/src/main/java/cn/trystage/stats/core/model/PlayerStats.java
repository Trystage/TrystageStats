package cn.trystage.stats.core.model;

import cn.trystage.stats.core.json.Json;
import cn.trystage.stats.core.ui.RankFormatter;
import cn.trystage.stats.core.ui.StatPalette;

import java.util.Collections;
import java.util.Map;

/**
 * 上游 {@code api.trystage.cn/v1/player} 的 {@code player} 节点模型。
 *
 * <p>字段名注意：上游是下划线风格（{@code wins_bedwars}），不是 Hypixel 的驼峰，
 * 所以这里保留原始 map 并用前缀拼装，避免为每个模式写死一堆字段。
 */
public final class PlayerStats {

    public final String uuid;
    public final String name;
    public final String rank;
    public final String packageRank;
    /** 「+」段颜色名（Hypixel 风格），段位无「+」段时为空。 */
    public final String rankPlusColor;
    public final boolean premium;

    /** 网络等级，取 {@code level.lastlevel}，缺失时 -1。 */
    public final int networkLevel;
    /** 原始经验值，{@code level.experience}。 */
    public final long networkExp;

    public final int bedwarsLevel;
    public final int bedwarsXp;
    public final int bedwarsXpRequired;

    public final Map<String, Object> rawBedwars;
    public final Map<String, Object> rawDuels;
    public final Map<String, Object> rawPractice;
    public final Map<String, Object> raw;

    // ---- 起床战争常用统计（已展开） ----
    public final int bwWins;
    public final int bwLosses;
    public final int bwKills;
    public final int bwDeaths;
    public final int bwGames;
    public final int bwFinalKills;
    public final int bwFinalDeaths;
    public final int bwBedsBroken;
    /** 首玩时间，毫秒时间戳，0 表示未知。 */
    public final long bwFirstPlay;
    public final long bwLastPlay;

    // ---- 决斗 / 练习 ----
    public final int duelsFights;
    public final int duelsWins;
    public final int duelsLosses;
    public final int practiceKills;
    public final int practiceDeaths;
    /** Duels 线上真实字段：上游实际返回 kills/deaths/elo（旧 fights/wins/losses 仍兼容解析）。 */
    public final int duelsKills;
    public final int duelsDeaths;
    public final int duelsElo;
    /** Bilibili 绑定（socialMedia.links.BILIBILI），空串=未绑定。 */
    public final String biliLink;

    private PlayerStats(Map<String, Object> player, Map<String, Object> settings) {
        this.raw = player;
        this.uuid = Json.asString(player.get("uuid"), "");
        this.name = Json.asString(player.get("name"), "");
        this.rank = Json.asString(player.get("rank"), "");
        this.packageRank = Json.asString(player.get("packageRank"), "");
        this.rankPlusColor = Json.asString(player.get("rankPlusColor"), "");
        this.premium = Json.asBool(player.get("premium"), false);

        Map<String, Object> stats = Json.asObject(player.get("stats"));
        Map<String, Object> bedwars = Json.asObject(stats.get("Bedwars"));
        Map<String, Object> duels = Json.asObject(stats.get("Duels"));
        Map<String, Object> practice = Json.asObject(stats.get("Practice"));
        this.rawBedwars = bedwars.isEmpty() ? Collections.<String, Object>emptyMap() : bedwars;
        this.rawDuels = duels;
        this.rawPractice = practice;

        Map<String, Object> level = Json.asObject(player.get("level"));
        this.networkExp = Json.asLong(level.get("experience"), 0L);
        this.networkLevel = Json.asInt(level.get("lastlevel"), -1);

        Map<String, Object> bwLevel = Json.asObject(player.get("bedwarsLevel"));
        this.bedwarsLevel = Json.asInt(bwLevel.get("level"), 0);
        this.bedwarsXp = Json.asInt(bwLevel.get("xp"), 0);
        this.bedwarsXpRequired = Json.asInt(bwLevel.get("xpRequired"), 0);

        this.bwWins = pick(bedwars, "wins_bedwars");
        this.bwLosses = pick(bedwars, "losses_bedwars");
        this.bwKills = pick(bedwars, "kills_bedwars");
        this.bwDeaths = pick(bedwars, "deaths_bedwars");
        this.bwGames = pick(bedwars, "games_played_bedwars");
        this.bwFinalKills = pick(bedwars, "final_kills_bedwars");
        this.bwFinalDeaths = pick(bedwars, "final_deaths_bedwars");
        this.bwBedsBroken = pick(bedwars, "beds_broken_bedwars");
        this.bwFirstPlay = Json.asLong(bedwars.get("first_play_time_bedwars"), 0L);
        this.bwLastPlay = Json.asLong(bedwars.get("last_play_time_bedwars"), 0L);

        this.duelsFights = Json.asInt(duels.get("fights"), 0);
        this.duelsWins = Json.asInt(duels.get("wins"), 0);
        this.duelsLosses = Json.asInt(duels.get("losses"), 0);
        this.duelsKills = Json.asInt(duels.get("kills"), 0);
        this.duelsDeaths = Json.asInt(duels.get("deaths"), 0);
        this.duelsElo = Json.asInt(duels.get("elo"), 0);
        this.practiceKills = Json.asInt(practice.get("kills"), 0);
        this.practiceDeaths = Json.asInt(practice.get("deaths"), 0);

        Map<String, Object> social = Json.asObject(player.get("socialMedia"));
        Map<String, Object> links = Json.asObject(social.get("links"));
        this.biliLink = Json.asString(links.get("BILIBILI"), "").trim();
    }

    public static PlayerStats fromPlayerObject(Map<String, Object> player, Map<String, Object> settings) {
        return new PlayerStats(player, settings);
    }

    private static int pick(Map<String, Object> bedwars, String key) {
        return Json.asInt(bedwars.get(key), 0);
    }

    /** 起床战争 FKDR。0 阵亡按 1 算，避免除零爆炸；无场次返回 0。 */
    public double finalKd() {
        if (bwFinalKills <= 0) {
            return 0.0D;
        }
        return (double) bwFinalKills / (double) Math.max(1, bwFinalDeaths);
    }

    /** Duels KD。0 击杀按 0 返回，0 阵亡按 1 算，避免除零爆炸。 */
    public double duelsKd() {
        if (duelsKills <= 0) {
            return 0.0D;
        }
        return (double) duelsKills / (double) Math.max(1, duelsDeaths);
    }

    /** 练习 KD。0 击杀按 0 返回，0 阵亡按 1 算，避免除零爆炸。 */
    public double practiceKd() {
        if (practiceKills <= 0) {
            return 0.0D;
        }
        return (double) practiceKills / (double) Math.max(1, practiceDeaths);
    }

    /** 起床战争整体胜率 0..1。 */
    public double winRate() {
        if (bwGames <= 0) {
            return 0.0D;
        }
        return (double) bwWins / (double) bwGames;
    }

    /** 首玩至今的天数；时间未知返回 -1。 */
    public long daysSinceFirstPlay(long nowMs) {
        if (bwFirstPlay <= 0L) {
            return -1L;
        }
        long d = (nowMs - bwFirstPlay) / 86400000L;
        return d < 0L ? 0L : d;
    }

    /**
     * 一行紧凑展示，用于 LevelHead / HUD / 聊天回显。MC 颜色码用 §。
     * 例：{@code §c[§9T§c] §7★22 §7| §a4.90 §7FKDR | §eWR 27%}
     */
    public String compactTag() {
        StringBuilder sb = new StringBuilder(64);
        String prefix = RankFormatter.prefix(rank, packageRank, rankPlusColor);
        if (!prefix.isEmpty()) {
            sb.append(prefix).append(' ');
        }
        sb.append(StatPalette.colorForLevel(bedwarsLevel)).append("[").append(bedwarsLevel).append("✩]");
        sb.append(" §7| §a").append(fmt2(finalKd())).append(" §7FKDR");
        if (bwGames > 0) {
            sb.append(" §7| §e").append(Math.round(winRate() * 100.0D)).append("%");
        }
        if (networkLevel > 0) {
            sb.append(" §7| §dLv.").append(networkLevel);
        }
        return sb.toString();
    }

    public String rankColor() {
        return RankFormatter.nameColor(rank, packageRank, rankPlusColor);
    }

    private static String fmt2(double v) {
        long scaled = Math.round(v * 100.0D);
        return (scaled / 100L) + "." + (scaled % 100L < 10L ? "0" : "") + Math.abs(scaled % 100L);
    }

    @Override
    public String toString() {
        return "PlayerStats{" + name + " ★" + bedwarsLevel + " fkdr=" + fmt2(finalKd())
                + " wr=" + Math.round(winRate() * 100.0D) + "% games=" + bwGames + "}";
    }
}

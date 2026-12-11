package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Forge 配置定义。字段名和 {@link CoreSettings} 一一对应，
 * 加载/重载时统一 {@link #bind()} 到 {@link ClientRuntime#SETTINGS}。
 */
final class StatsConfig {

    static final ForgeConfigSpec SPEC;

    /** 配置加载后由 {@link ModConfigEvent} 注入，命令改值时用它落盘。 */
    private static ModConfig config;

    private static final ForgeConfigSpec.ConfigValue<String> API_KEY;
    private static final ForgeConfigSpec.BooleanValue OVERLAY;
    private static final ForgeConfigSpec.BooleanValue LEVEL_HEAD;
    private static final ForgeConfigSpec.ConfigValue<String> LEVEL_HEAD_MODE;
    private static final ForgeConfigSpec.ConfigValue<String> OVERLAY_TYPE;
    private static final ForgeConfigSpec.BooleanValue SHOW_OWN_TAG;
    private static final ForgeConfigSpec.IntValue HUD_X;
    private static final ForgeConfigSpec.IntValue HUD_Y;
    private static final ForgeConfigSpec.IntValue HUD_MAX_ROWS;
    private static final ForgeConfigSpec.DoubleValue HUD_SCALE;
    private static final ForgeConfigSpec.ConfigValue<String> HUD_ANCHOR;
    private static final ForgeConfigSpec.IntValue CACHE_TTL_SECONDS;
    private static final ForgeConfigSpec.IntValue MAX_CONCURRENT_REQUESTS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("TryStage 战绩查询").push("trystage");

        API_KEY = b.comment("接口 key，向 TryStage 申请后填这里")
                .define("apiKey", "");
        OVERLAY = b.comment("显示世界战绩面板")
                .define("overlay", true);
        LEVEL_HEAD = b.comment("在玩家头顶显示战绩行")
                .define("levelHead", true);
        LEVEL_HEAD_MODE = b.comment("头顶指标：bedwars_level/bedwars_fkdr/bedwars_wins/bedwars_games"
                + "/duels_kd/duels_wins/practice_kills"
                + "（和面板的 overlayType 是两套东西，互不影响；duels_wins 上游无 wins 字段，恒为 0）")
                .define("levelHeadMode", "bedwars_level", value -> "bedwars_level".equals(value)
                        || "bedwars_fkdr".equals(value) || "bedwars_wins".equals(value)
                        || "bedwars_games".equals(value) || "duels_kd".equals(value)
                        || "duels_wins".equals(value) || "practice_kills".equals(value));
        OVERLAY_TYPE = b.comment("面板类型（多指标行，和 levelHeadMode 的单指标无关）："
                + "stats=★等级|K|W|WLR|FK|FKDR（默认）/bedwars_fkdr=★等级|FK|FKDR"
                + "/bedwars_wins=W|L|WLR/bedwars_games=Games|W|L|WR/duels_kd=ELO|K|D|KD"
                + "/practice_kills=K|D|KD/bilibili=绑定地址")
                // 同 hudAnchor：键缺失时 FG 会把 null 传给校验器，必须先判 null 再 contains
                .define("overlayType", OverlayLayout.DEFAULT_TYPE, value -> value != null
                        && OverlayLayout.TYPES.contains(value));
        SHOW_OWN_TAG = b.comment("头顶/面板里是否显示自己")
                .define("showOwnTag", false);

        HUD_X = b.comment("面板左上角 X 偏移").defineInRange("hudX", 4, 0, 4096);
        HUD_Y = b.comment("面板左上角 Y 偏移").defineInRange("hudY", 4, 0, 4096);
        HUD_MAX_ROWS = b.comment("面板最多显示多少行").defineInRange("hudMaxRows", 8, 1, 64);
        HUD_SCALE = b.comment("面板缩放（0.5 ~ 2.0）").defineInRange("hudScale", 1.0D, 0.5D, 2.0D);
        HUD_ANCHOR = b.comment("面板对齐：free/v1~v3/h1~h3/v1h1~v3h3"
                + "（free=手动 hudX/hudY；v1~v3=吸屏幕宽 1/4、1/2、3/4 竖轴；"
                + "h1~h3=吸屏幕高 1/4、1/2、3/4 横轴；v?h?=两轴交点，共 9 个）")
                // 注意：键缺失时 FG 会把 null 传给校验器，Set.of(...).contains(null) 直接 NPE，必须先判 null
                .define("hudAnchor", "free", value -> value != null && HudOverlay.ANCHORS.contains(value));
        CACHE_TTL_SECONDS = b.comment("同一个人的缓存时间（秒）").defineInRange("cacheTtlSeconds", 300, 30, 3600);
        MAX_CONCURRENT_REQUESTS = b.comment("同时进行的请求数，别调太高，接口会限流")
                .defineInRange("maxConcurrentRequests", 2, 1, 8);

        b.pop();
        SPEC = b.build();
    }

    private StatsConfig() {
    }

    static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            config = event.getConfig();
            bind();
        }
    }

    /** ⾸/overlay 与 /moveui 改完值后调用，把当前内存值写回 toml。 */
    static void save() {
        if (config != null) {
            config.save();
        }
    }

    /** 运行时改开关（/overlay）。 */
    static void setOverlay(boolean on) {
        OVERLAY.set(on);
    }

    /** 运行时改面板位置（/moveui）。 */
    static void setPosition(int x, int y) {
        HUD_X.set(x);
        HUD_Y.set(y);
    }

    /** 运行时改面板缩放（/overlay scale）。 */
    static void setScale(double scale) {
        double clamped = Math.max(0.5D, Math.min(2.0D, scale));
        HUD_SCALE.set(clamped);
        ClientRuntime.SETTINGS.hudScale = (float) clamped;
    }

    /** 运行时改面板对齐锚点（聊天栏拖动吸附落盘）。非法值忽略。 */
    static void setAnchor(String anchor) {
        if (anchor == null || !HudOverlay.ANCHORS.contains(anchor)) {
            return;
        }
        HUD_ANCHOR.set(anchor);
        ClientRuntime.SETTINGS.hudAnchor = anchor;
    }

    /** 运行时写 key（/tvs key <key>），立刻落盘。 */
    static void setApiKey(String key) {
        String k = cn.trystage.stats.core.KeyStore.normalize(key);
        // 先改内存：配置可能还没加载完（比如聊天里自动抓 key 时），不能因为落盘失败就丢掉
        ClientRuntime.SETTINGS.apiKey = k;
        try {
            API_KEY.set(k);
        } catch (RuntimeException e) {
            TrystageStatsMod.LOG.warn("[trystagestats] 写 key 到配置失败（内存已更新）：{}", e.toString());
        }
    }

    static void setLevelHead(boolean on) {
        LEVEL_HEAD.set(on);
        ClientRuntime.SETTINGS.levelHead = on;
    }

    static void setLevelHeadMode(String mode) {
        LEVEL_HEAD_MODE.set(mode);
        ClientRuntime.SETTINGS.levelHeadMode = mode;
    }

    /** 运行时改面板类型（/overlay type）。非法值忽略。 */
    static void setOverlayType(String type) {
        if (type == null || !OverlayLayout.TYPES.contains(type)) {
            return;
        }
        OVERLAY_TYPE.set(type);
        ClientRuntime.SETTINGS.overlayType = type;
    }

    static void bind() {
        CoreSettings s = ClientRuntime.SETTINGS;
        s.apiKey = cn.trystage.stats.core.KeyStore.normalize(API_KEY.get());
        s.overlay = OVERLAY.get();
        s.levelHead = LEVEL_HEAD.get();
        s.levelHeadMode = LEVEL_HEAD_MODE.get();
        String type = OVERLAY_TYPE.get();
        s.overlayType = type != null && OverlayLayout.TYPES.contains(type) ? type : OverlayLayout.DEFAULT_TYPE;
        s.showOwnTag = SHOW_OWN_TAG.get();
        s.hudX = HUD_X.get();
        s.hudY = HUD_Y.get();
        s.hudMaxRows = HUD_MAX_ROWS.get();
        s.hudScale = HUD_SCALE.get().floatValue();
        String anchor = HUD_ANCHOR.get();
        s.hudAnchor = anchor != null && HudOverlay.ANCHORS.contains(anchor) ? anchor : "free";
        s.cacheTtlSeconds = CACHE_TTL_SECONDS.get();
        s.maxConcurrentRequests = MAX_CONCURRENT_REQUESTS.get();
    }

    private static String trim(String v) {
        return v == null ? "" : v.trim();
    }
}

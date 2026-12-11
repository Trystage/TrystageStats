package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.CoreSettings;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Forge 配置定义。字段名和 {@link CoreSettings} 一一对应，
 * 加载/重载时统一 {@link #bind()} 到 {@link ClientRuntime#SETTINGS}。
 */
final class StatsConfig {

    static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.ConfigValue<String> API_KEY;
    private static final ForgeConfigSpec.BooleanValue OVERLAY;
    private static final ForgeConfigSpec.BooleanValue LEVEL_HEAD;
    private static final ForgeConfigSpec.BooleanValue SHOW_OWN_TAG;
    private static final ForgeConfigSpec.IntValue HUD_X;
    private static final ForgeConfigSpec.IntValue HUD_Y;
    private static final ForgeConfigSpec.IntValue HUD_MAX_ROWS;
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
        SHOW_OWN_TAG = b.comment("头顶/面板里是否显示自己")
                .define("showOwnTag", false);

        HUD_X = b.comment("面板左上角 X 偏移").defineInRange("hudX", 4, 0, 4096);
        HUD_Y = b.comment("面板左上角 Y 偏移").defineInRange("hudY", 4, 0, 4096);
        HUD_MAX_ROWS = b.comment("面板最多显示多少行").defineInRange("hudMaxRows", 8, 1, 64);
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
            bind();
        }
    }

    static void bind() {
        CoreSettings s = ClientRuntime.SETTINGS;
        s.apiKey = trim(API_KEY.get());
        s.overlay = OVERLAY.get();
        s.levelHead = LEVEL_HEAD.get();
        s.showOwnTag = SHOW_OWN_TAG.get();
        s.hudX = HUD_X.get();
        s.hudY = HUD_Y.get();
        s.hudMaxRows = HUD_MAX_ROWS.get();
        s.cacheTtlSeconds = CACHE_TTL_SECONDS.get();
        s.maxConcurrentRequests = MAX_CONCURRENT_REQUESTS.get();
    }

    private static String trim(String v) {
        return v == null ? "" : v.trim();
    }
}

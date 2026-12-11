package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.function.Predicate;

/** Forge 配置（1.21.11）。字段与 {@link CoreSettings} 一一对应，值统一推进 core。 */
final class StatsConfig {

    static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.ConfigValue<String> API_KEY;
    private static final ForgeConfigSpec.BooleanValue OVERLAY;
    private static final ForgeConfigSpec.ConfigValue<String> OVERLAY_TYPE;
    private static final ForgeConfigSpec.BooleanValue LEVEL_HEAD;
    private static final ForgeConfigSpec.ConfigValue<String> LEVEL_HEAD_MODE;
    private static final ForgeConfigSpec.BooleanValue SHOW_OWN_TAG;
    private static final ForgeConfigSpec.IntValue HUD_X;
    private static final ForgeConfigSpec.IntValue HUD_Y;
    private static final ForgeConfigSpec.IntValue HUD_MAX_ROWS;
    private static final ForgeConfigSpec.DoubleValue HUD_SCALE;
    private static final ForgeConfigSpec.ConfigValue<String> HUD_ANCHOR;
    private static final ForgeConfigSpec.IntValue MAX_CONCURRENT_REQUESTS;

    private static final Predicate<Object> TYPE_PREDICATE = new Predicate<Object>() {
        @Override
        public boolean test(Object value) {
            return value instanceof String && OverlayLayout.TYPES.contains(value);
        }
    };

    private static final Predicate<Object> MODE_PREDICATE = new Predicate<Object>() {
        @Override
        public boolean test(Object value) {
            return value instanceof String && LevelHeadText.isMode((String) value);
        }
    };

    private static boolean bound;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("TryStage 战绩查询").push("trystage");

        API_KEY = b.comment("接口 key，向 TryStage 申请后填这里").define("apiKey", "");
        OVERLAY = b.comment("显示世界战绩面板").define("overlay", true);
        OVERLAY_TYPE = b.comment("面板数据来源：bedwars / duels / practice")
                .define("overlayType", OverlayLayout.DEFAULT_TYPE, TYPE_PREDICATE);
        LEVEL_HEAD = b.comment("在玩家头顶显示战绩行").define("levelHead", true);
        LEVEL_HEAD_MODE = b.comment("头顶显示哪一条").define("levelHeadMode", "bedwars_level", MODE_PREDICATE);
        SHOW_OWN_TAG = b.comment("头顶/面板里是否显示自己").define("showOwnTag", false);

        HUD_X = b.comment("面板左上角 X").defineInRange("hudX", 4, 0, 4096);
        HUD_Y = b.comment("面板左上角 Y").defineInRange("hudY", 4, 0, 4096);
        HUD_MAX_ROWS = b.comment("面板最多显示多少行").defineInRange("hudMaxRows", 8, 1, 64);
        HUD_SCALE = b.comment("面板缩放").defineInRange("hudScale", 1.0D,
                OverlayGeometry.MIN_SCALE, OverlayGeometry.MAX_SCALE);
        HUD_ANCHOR = b.comment("面板对齐锚点").define("hudAnchor", "free");
        MAX_CONCURRENT_REQUESTS = b.comment("同时进行的请求数，别调太高，接口会限流")
                .defineInRange("maxConcurrentRequests", 2, 1, 8);

        b.pop();
        SPEC = b.build();
    }

    private StatsConfig() {
    }

    static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            bound = true;
            bind();
        }
    }

    static void bindOnce() {
        if (!bound) {
            bound = true;
            bind();
        }
    }

    static void bind() {
        CoreSettings s = ClientRuntime.SETTINGS;
        s.apiKey = KeyStore.normalize(API_KEY.get());
        ClientRuntime.KEYS.set(s.apiKey, false);
        s.overlay = OVERLAY.get();
        s.overlayType = OverlayLayout.normalize(OVERLAY_TYPE.get());
        s.levelHead = LEVEL_HEAD.get();
        s.levelHeadMode = LevelHeadText.isMode(LEVEL_HEAD_MODE.get())
                ? LEVEL_HEAD_MODE.get() : "bedwars_level";
        s.showOwnTag = SHOW_OWN_TAG.get();
        s.hudX = HUD_X.get();
        s.hudY = HUD_Y.get();
        s.hudMaxRows = HUD_MAX_ROWS.get();
        s.hudScale = OverlayGeometry.clampScale((float) (double) HUD_SCALE.get());
        String anchor = HUD_ANCHOR.get();
        s.hudAnchor = anchor != null && OverlayGeometry.ANCHORS.contains(anchor) ? anchor : "free";
        s.maxConcurrentRequests = MAX_CONCURRENT_REQUESTS.get();
    }

    static void setApiKey(String key) {
        String k = KeyStore.normalize(key);
        API_KEY.set(k);
        ClientRuntime.KEYS.set(k, false);
        ClientRuntime.SETTINGS.apiKey = k;
        SPEC.save();
    }

    static void setLevelHead(boolean on) {
        LEVEL_HEAD.set(on);
        ClientRuntime.SETTINGS.levelHead = on;
        SPEC.save();
    }

    static void setLevelHeadMode(String mode) {
        LEVEL_HEAD_MODE.set(mode);
        ClientRuntime.SETTINGS.levelHeadMode = mode;
        SPEC.save();
    }

    static void setOverlay(boolean on) {
        OVERLAY.set(on);
        ClientRuntime.SETTINGS.overlay = on;
        SPEC.save();
    }

    static void setOverlayType(String type) {
        String normalized = OverlayLayout.normalize(type);
        OVERLAY_TYPE.set(normalized);
        ClientRuntime.SETTINGS.overlayType = normalized;
        SPEC.save();
    }

    static void setPosition(int x, int y) {
        HUD_X.set(Math.max(0, x));
        HUD_Y.set(Math.max(0, y));
        ClientRuntime.SETTINGS.hudX = Math.max(0, x);
        ClientRuntime.SETTINGS.hudY = Math.max(0, y);
        SPEC.save();
    }

    static void setScale(float scale) {
        float clamped = OverlayGeometry.clampScale(scale);
        HUD_SCALE.set((double) clamped);
        ClientRuntime.SETTINGS.hudScale = clamped;
        SPEC.save();
    }

    static void setAnchor(String anchor) {
        if (anchor == null || !OverlayGeometry.ANCHORS.contains(anchor)) {
            return;
        }
        HUD_ANCHOR.set(anchor);
        ClientRuntime.SETTINGS.hudAnchor = anchor;
        SPEC.save();
    }

    static void save() {
        SPEC.save();
    }
}

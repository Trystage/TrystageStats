package cn.trystage.stats.forge189;

import cn.trystage.stats.core.CoreSettings;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * 配置文件（{@code config/trystagestats.cfg}）：1.8.9 没有 Forge 的配置注解 DSL，
 * 直接用 {@link Configuration} 读写，键名与高版本 mods.toml 一一对应。
 */
final class StatsConfig {

    private static Configuration config;

    private StatsConfig() {
    }

    static void load(File file) {
        config = new Configuration(file);
        config.load();
        CoreSettings s = new CoreSettings();
        s.apiKey = config.getString("apiKey", "api", "", "API key，聊天里 /api new 后自动抓");
        s.overlay = config.getBoolean("overlay", "display", true, "是否显示战绩面板");
        s.overlayType = config.getString("overlayType", "display", "bedwars", "面板指标: bedwars/duels/practice");
        s.levelHead = config.getBoolean("levelHead", "display", true, "头顶是否显示战绩");
        s.levelHeadMode = config.getString("levelHeadMode", "display", "level", "头顶模式");
        s.showOwnTag = config.getBoolean("showOwnTag", "display", false, "是否给自己也显示头顶战绩");
        s.hudX = config.getInt("hudX", "display", 4, 0, 4096, "面板 X");
        s.hudY = config.getInt("hudY", "display", 4, 0, 4096, "面板 Y");
        s.hudMaxRows = config.getInt("hudMaxRows", "display", 8, 1, 64, "面板最多显示几行");
        s.hudScale = (float) config.getFloat("hudScale", "display", 1.0F, 0.5F, 2.0F, "面板缩放");
        s.hudAnchor = config.getString("hudAnchor", "display", "free", "锚点: free/top_left/...");
        s.cacheTtlSeconds = config.getInt("cacheTtlSeconds", "api", 300, 5, 86400, "缓存秒数");
        s.maxConcurrentRequests = config.getInt("maxConcurrentRequests", "api", 2, 1, 8, "并发请求数");
        if (config.hasChanged()) {
            config.save();
        }
        ClientRuntime.init(s);
    }

    private static CoreSettings s() {
        return ClientRuntime.settings;
    }

    static void setApiKey(String key) {
        if (key == null || key.trim().isEmpty()) {
            // 空串不覆盖已存好的 key（OneConfig 页面镜像会把空值写回来）
            return;
        }
        s().apiKey = key.trim();
        config.get("apiKey", "api", "").set(key);
        save();
    }

    static void setOverlay(boolean on) {
        s().overlay = on;
        config.get("overlay", "display", true).set(on);
        save();
    }

    static void setOverlayType(String type) {
        s().overlayType = type;
        config.get("overlayType", "display", "bedwars").set(type);
        save();
    }

    static void setLevelHead(boolean on) {
        s().levelHead = on;
        config.get("levelHead", "display", true).set(on);
        save();
    }

    static void setLevelHeadMode(String mode) {
        s().levelHeadMode = mode;
        config.get("levelHeadMode", "display", "level").set(mode);
        save();
    }

    static void setShowOwnTag(boolean on) {
        s().showOwnTag = on;
        config.get("showOwnTag", "display", false).set(on);
        save();
    }

    static void setPosition(int x, int y) {
        s().hudX = x;
        s().hudY = y;
        config.get("hudX", "display", 4).set(x);
        config.get("hudY", "display", 4).set(y);
        save();
    }

    static void setScale(float scale) {
        s().hudScale = scale;
        config.get("hudScale", "display", 1.0F).set((double) scale);
        save();
    }

    static void setAnchor(String anchor) {
        s().hudAnchor = anchor;
        config.get("hudAnchor", "display", "free").set(anchor);
        save();
    }

    static void save() {
        if (config != null) {
            config.save();
        }
    }
}

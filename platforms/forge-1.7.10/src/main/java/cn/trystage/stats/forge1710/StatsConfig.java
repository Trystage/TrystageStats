package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.CoreSettings;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * {@code config/trystagestats.cfg}1.8.9  Forge  DSL
 *  {@link Configuration}  mods.toml 
 */
final class StatsConfig {

    private static Configuration config;

    private StatsConfig() {
    }

    static void load(File file) {
        config = new Configuration(file);
        config.load();
        CoreSettings s = new CoreSettings();
        s.apiKey = config.getString("apiKey", "api", "", "API key /api new ");
        s.overlay = config.getBoolean("overlay", "display", true, "");
        s.overlayType = config.getString("overlayType", "display", "bedwars", ": bedwars/duels/practice");
        s.levelHead = config.getBoolean("levelHead", "display", true, "");
        s.levelHeadMode = config.getString("levelHeadMode", "display", "level", "");
        s.showOwnTag = config.getBoolean("showOwnTag", "display", false, "");
        s.hudX = config.getInt("hudX", "display", 4, 0, 4096, " X");
        s.hudY = config.getInt("hudY", "display", 4, 0, 4096, " Y");
        s.hudMaxRows = config.getInt("hudMaxRows", "display", 8, 1, 64, "");
        s.hudScale = (float) config.getFloat("hudScale", "display", 1.0F, 0.5F, 2.0F, "");
        s.hudAnchor = config.getString("hudAnchor", "display", "free", ": free/top_left/...");
        s.cacheTtlSeconds = config.getInt("cacheTtlSeconds", "api", 300, 5, 86400, "");
        s.maxConcurrentRequests = config.getInt("maxConcurrentRequests", "api", 2, 1, 8, "");
        if (config.hasChanged()) {
            config.save();
        }
        ClientRuntime.init(s);
    }

    private static CoreSettings s() {
        return ClientRuntime.settings;
    }

    static void setApiKey(String key) {
        s().apiKey = key;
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

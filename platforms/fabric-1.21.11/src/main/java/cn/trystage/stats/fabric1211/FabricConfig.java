package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Fabric 侧配置：{@code config/trystagestats.properties}。
 * 字段名与 Forge 模块的 toml 配置项同名同默认值，读写都在这里。
 */
public final class FabricConfig {

    private static final String FILE_NAME = "trystagestats.properties";

    private static Properties props = new Properties();
    private static Path path;

    private FabricConfig() {
    }

    public static void load() {
        path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        props = new Properties();
        bind();
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                props.load(r);
                bind();
            } catch (IOException e) {
                TrystageStatsFabric.LOG("read config failed: " + e);
            }
        }
        bind();
        save();
    }

    public static void save() {
        if (path == null) {
            return;
        }
        try {
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                props.store(w, "TrystageStats - https://api.trystage.cn");
            }
        } catch (IOException e) {
            TrystageStatsFabric.LOG("write config failed: " + e);
        }
    }

    public static void bind() {
        CoreSettings s = ClientRuntime.SETTINGS;
        s.apiKey = KeyStore.normalize(str("apiKey", ""));
        ClientRuntime.KEYS.set(s.apiKey, false);
        s.overlay = bool("overlay", true);
        s.overlayType = OverlayLayout.normalize(str("overlayType", OverlayLayout.DEFAULT_TYPE));
        s.levelHead = bool("levelHead", true);
        s.levelHeadMode = LevelHeadText.isMode(str("levelHeadMode", "bedwars_level"))
                ? str("levelHeadMode", "bedwars_level") : "bedwars_level";
        s.showOwnTag = bool("showOwnTag", false);
        s.hudX = num("hudX", 4);
        s.hudY = num("hudY", 4);
        s.hudMaxRows = num("hudMaxRows", 8);
        s.hudScale = OverlayGeometry.clampScale((float) dbl("hudScale", 1.0D));
        String anchor = str("hudAnchor", "free");
        s.hudAnchor = OverlayGeometry.ANCHORS.contains(anchor) ? anchor : "free";
        s.maxConcurrentRequests = num("maxConcurrentRequests", 2);
    }

    public static void setApiKey(String key) {
        String k = KeyStore.normalize(key);
        props.setProperty("apiKey", k);
        ClientRuntime.SETTINGS.apiKey = k;
        ClientRuntime.KEYS.set(k, false);
        save();
    }

    public static void setLevelHead(boolean on) {
        props.setProperty("levelHead", String.valueOf(on));
        ClientRuntime.SETTINGS.levelHead = on;
        save();
    }

    public static void setLevelHeadMode(String mode) {
        props.setProperty("levelHeadMode", mode);
        ClientRuntime.SETTINGS.levelHeadMode = mode;
        save();
    }

    public static void setOverlay(boolean on) {
        props.setProperty("overlay", String.valueOf(on));
        ClientRuntime.SETTINGS.overlay = on;
        save();
    }

    public static void setOverlayType(String type) {
        String normalized = OverlayLayout.normalize(type);
        props.setProperty("overlayType", normalized);
        ClientRuntime.SETTINGS.overlayType = normalized;
        save();
    }

    public static void setShowOwnTag(boolean on) {
        props.setProperty("showOwnTag", String.valueOf(on));
        ClientRuntime.SETTINGS.showOwnTag = on;
        save();
    }

    public static void setPosition(int x, int y) {
        props.setProperty("hudX", String.valueOf(Math.max(0, x)));
        props.setProperty("hudY", String.valueOf(Math.max(0, y)));
        ClientRuntime.SETTINGS.hudX = Math.max(0, x);
        ClientRuntime.SETTINGS.hudY = Math.max(0, y);
        save();
    }

    public static void setScale(float scale) {
        float clamped = OverlayGeometry.clampScale(scale);
        props.setProperty("hudScale", String.valueOf(clamped));
        ClientRuntime.SETTINGS.hudScale = clamped;
        save();
    }

    public static void setAnchor(String anchor) {
        if (anchor == null || !OverlayGeometry.ANCHORS.contains(anchor)) {
            return;
        }
        props.setProperty("hudAnchor", anchor);
        ClientRuntime.SETTINGS.hudAnchor = anchor;
        save();
    }

    private static String str(String key, String def) {
        String v = props.getProperty(key);
        return v == null ? def : v.trim();
    }

    private static boolean bool(String key, boolean def) {
        String v = props.getProperty(key);
        return v == null ? def : Boolean.parseBoolean(v.trim());
    }

    private static int num(String key, int def) {
        String v = props.getProperty(key);
        if (v == null) {
            return def;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static double dbl(String key, double def) {
        String v = props.getProperty(key);
        if (v == null) {
            return def;
        }
        try {
            return Double.parseDouble(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}


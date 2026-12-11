package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.CoreSettings;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * 配置：{@code config/trystagestats.properties}，字段名与 {@link CoreSettings} 一一对应，
 * 与 Forge 模块的 mods.toml 配置项同名同默认值。
 */
final class FabricConfig {

    private static final String FILE_NAME = "trystagestats.properties";

    private FabricConfig() {
    }

    static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        Properties props = new Properties();
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                props.load(r);
            } catch (IOException e) {
                System.out.println("[trystagestats] read config failed: " + e);
            }
        } else {
            defaults(props);
            try {
                Files.createDirectories(path.getParent());
                try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    props.store(w, "TrystageStats - https://api.trystage.cn");
                }
            } catch (IOException e) {
                System.out.println("[trystagestats] write default config failed: " + e);
            }
        }
        bind(props);
    }

    private static void defaults(Properties p) {
        p.setProperty("apiKey", "");
        p.setProperty("overlay", "true");
        p.setProperty("levelHead", "true");
        p.setProperty("showOwnTag", "false");
        p.setProperty("hudX", "4");
        p.setProperty("hudY", "4");
        p.setProperty("hudMaxRows", "8");
        p.setProperty("cacheTtlSeconds", "300");
        p.setProperty("maxConcurrentRequests", "2");
    }

    private static void bind(Properties p) {
        CoreSettings s = ClientRuntime.SETTINGS;
        s.apiKey = p.getProperty("apiKey", "").trim();
        s.overlay = bool(p, "overlay", true);
        s.levelHead = bool(p, "levelHead", true);
        s.showOwnTag = bool(p, "showOwnTag", false);
        s.hudX = num(p, "hudX", 4);
        s.hudY = num(p, "hudY", 4);
        s.hudMaxRows = num(p, "hudMaxRows", 8);
        s.cacheTtlSeconds = num(p, "cacheTtlSeconds", 300);
        s.maxConcurrentRequests = num(p, "maxConcurrentRequests", 2);
    }

    private static boolean bool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        return v == null ? def : Boolean.parseBoolean(v.trim());
    }

    private static int num(Properties p, String key, int def) {
        String v = p.getProperty(key);
        if (v == null) {
            return def;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}

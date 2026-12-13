package cn.trystage.stats.fabric1211.oneconfig;

import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.fabric1211.ClientRuntime;
import cn.trystage.stats.fabric1211.FabricConfig;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;

import java.util.List;

public final class TrystageLevelHead extends Config {

    @Switch(title = "启用")
    public static boolean levelHead = true;

    @Dropdown(title = "显示类型",
            options = {"起床等级", "起床 FKDR", "起床胜场", "起床场次",
                    "决斗 KD", "决斗胜场", "现代决斗击杀"})
    public static int levelHeadMode = 0;

    @Switch(title = "渲染自身效果")
    public static boolean showOwnTag = false;

    private static TrystageLevelHead instance;

    private TrystageLevelHead() {
        super("levelhead.json", "TrystageLevelHead", Category.HYPIXEL);
    }

    public static void init() {
        syncFromRuntime();
        instance = new TrystageLevelHead();
        bindCallbacks();
        instance.preload();
    }

    private static void syncFromRuntime() {
        levelHead = ClientRuntime.SETTINGS.levelHead;
        levelHeadMode = indexOf(modeIds(), ClientRuntime.SETTINGS.levelHeadMode);
        showOwnTag = ClientRuntime.SETTINGS.showOwnTag;
    }

    private static void bindCallbacks() {
        instance.addCallback("levelHead", (java.lang.Runnable) () -> {
            ClientRuntime.SETTINGS.levelHead = levelHead;
            FabricConfig.setLevelHead(levelHead);
        });
        instance.addCallback("levelHeadMode", (java.lang.Runnable) () -> {
            ClientRuntime.SETTINGS.levelHeadMode = modeId(levelHeadMode);
            FabricConfig.setLevelHeadMode(ClientRuntime.SETTINGS.levelHeadMode);
        });
        instance.addCallback("showOwnTag", (java.lang.Runnable) () -> {
            ClientRuntime.SETTINGS.showOwnTag = showOwnTag;
            FabricConfig.setShowOwnTag(showOwnTag);
        });
    }

    static String modeId(int index) {
        List<String> ids = modeIds();
        return index >= 0 && index < ids.size() ? ids.get(index) : "bedwars_level";
    }

    static List<String> modeIds() {
        return new java.util.ArrayList<String>(LevelHeadText.MODES);
    }

    private static int indexOf(List<String> ids, String value) {
        int i = ids.indexOf(value);
        return i < 0 ? 0 : i;
    }
}

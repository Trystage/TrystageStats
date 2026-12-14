package cn.trystage.stats.forge189;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.annotations.Text;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.forge189.ClientRuntime;
import cn.trystage.stats.forge189.StatsConfig;

/**
 * OneConfig（V0 API）配置页的真实实现。
 *
 * <p><b>只有 OneConfig 已安装时才会被 {@link OneConfigBridge} 反射加载</b>，
 * 所以这个类里可以放心 import {@code cc.polyfrost.*}。
 *
 * <p>V0 没有回调，改了值不会通知我们，所以 {@link #sync()} 在每个客户端 tick 里比对一次，
 * 有变化就写回 {@link StatsConfig}，跟老配置界面保持同一份数据。
 */
public final class OneConfigPageImpl extends Config implements OneConfigPageBridge {
    @Switch(name = "战绩面板", description = "显示/隐藏右上角战绩面板", category = "TrystageStats")
    public static boolean overlay = true;

    @Dropdown(name = "面板指标", description = "面板里显示哪一类战绩", category = "TrystageStats",
            options = {"起床战争", "决斗游戏", "现代决斗"})
    public static int overlayType = 0;

    @Switch(name = "头顶战绩", description = "在自己和别人头顶显示战绩行", category = "TrystageStats")
    public static boolean levelHead = true;

    @Dropdown(name = "头顶模式", description = "头顶显示的具体指标", category = "TrystageStats",
            options = {"起床等级", "起床 FKDR", "起床胜场", "起床场次",
                    "决斗 KD", "决斗胜场", "现代决斗击杀"})
    public static int levelHeadMode = 0;

    @Switch(name = "显示自己", description = "给自己也加一行头顶战绩", category = "TrystageStats")
    public static boolean showOwnTag = false;

    @HUD(name = "战绩面板", category = "TrystageStats", subcategory = "面板")
    public static OneConfigHudImpl overlayHud = new OneConfigHudImpl();

    @Text(name = "API 密钥", description = "聊天里 /api new 拿到的 try- 开头密钥", category = "TrystageStats",
            placeholder = "try-xxxxxxxx", secure = false, multiline = false)
    public static String apiKey = "";

    public OneConfigPageImpl() {
        super(new Mod("TrystageStats", ModType.HUD), "trystagestats-oneconfig.json");
        // V0 的构造函数只存字段、不登记；不先 register 的话 mod 不会出现在 OneConfig 的模组列表里
        OneConfigBridge.markStage("Config.register");
        Config.register(mod);
        OneConfigBridge.markStage("seed");
        seed();
        OneConfigBridge.markStage("initialize");
        initialize();
        // 注册成功：HUD 交给 OneConfig 画，我们自己那套不再重复渲染
        OneConfigBridge.setHudActive(true);
    }

    @Override
    public void sync() {
        cn.trystage.stats.core.CoreSettings s = ClientRuntime.settings;
        if (overlay != s.overlay) {
            StatsConfig.setOverlay(overlay);
        }
        String type = typeId(overlayType);
        if (!type.equals(s.overlayType)) {
            StatsConfig.setOverlayType(type);
        }
        if (levelHead != s.levelHead) {
            StatsConfig.setLevelHead(levelHead);
        }
        String mode = modeId(levelHeadMode);
        if (!mode.equals(s.levelHeadMode)) {
            StatsConfig.setLevelHeadMode(mode);
        }
        if (showOwnTag != s.showOwnTag) {
            StatsConfig.setShowOwnTag(showOwnTag);
        }
        String key = KeyStore.normalize(apiKey);
        String current = s.apiKey == null ? "" : s.apiKey;
        if (!key.equals(current)) {
            StatsConfig.setApiKey(key);
        }
    }

    private static void seed() {
        cn.trystage.stats.core.CoreSettings s = ClientRuntime.settings;
        overlay = s.overlay;
        overlayType = indexOf(typeIds(), s.overlayType);
        levelHead = s.levelHead;
        levelHeadMode = indexOf(modeIds(), s.levelHeadMode);
        showOwnTag = s.showOwnTag;
        apiKey = s.apiKey == null ? "" : s.apiKey;
    }

    // 数组只能做成方法里的局部变量：OneConfig 会反射遍历所有 static 字段，static final 数组同样会炸
    private static String[] typeIds() {
        return new String[]{"bedwars", "duels", "practice"};
    }

    private static String[] modeIds() {
        return new String[]{"bedwars_level", "bedwars_fkdr", "bedwars_wins", "bedwars_games",
                "duels_kd", "duels_wins", "practice_kills"};
    }

    private static String typeId(int index) {
        String[] ids = typeIds();
        return index >= 0 && index < ids.length ? ids[index] : ids[0];
    }

    private static String modeId(int index) {
        String[] ids = modeIds();
        return index >= 0 && index < ids.length ? ids[index] : ids[0];
    }

    private static int indexOf(String[] ids, String value) {
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(value)) {
                return i;
            }
        }
        return 0;
    }
}

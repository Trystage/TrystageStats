package cn.trystage.stats.core;

/**
 * core 层可调参数。各平台模块（Forge 的 Configuration / Fabric 的 Config）只需把这几个字段
 * 读写成自己的配置项，业务代码全部共用。
 */
public final class CoreSettings {

    /** 线上地址，全项目唯一写死的地址。 */
    public static final String PROD_BASE_URL = "https://api.trystage.cn";

    public String baseUrl = PROD_BASE_URL;

    /** 由 KeyStore 管，这里只是初次注入的默认值。 */
    public String apiKey = "";

    public boolean levelHead = true;
    public String levelHeadMode = "bedwars_level";
    public boolean overlay = true;
    /**
     * Overlay 面板类型，合法值见 OverlayLayout.TYPES：
     * stats(全量)/bedwars_fkdr/bedwars_wins/bedwars_games/duels_kd/practice_kills/bilibili。
     * 字符串 id，之后接外置数据源可扩展新类型。
     */
    public String overlayType = "stats";
    public boolean showOwnTag = false;

    public int connectTimeoutMs = 1500;
    public int readTimeoutMs = 2500;
    public int cacheTtlSeconds = 300;
    public int maxConcurrentRequests = 2;

    /** free 锚点时面板左上角在屏幕里的坐标，默认放左侧偏中，别贴边。 */
    public int hudX = 200;
    public int hudY = 80;
    public int hudMaxRows = 8;

    /** 面板缩放，0.5 ~ 2.0。 */
    public float hudScale = 1.0f;

    /**
     * 对齐锚点，free 时用 hudX/hudY；其余按标题（面板左上角）对齐吸附轴：
     * v1~v3=屏幕宽 1/4、1/2、3/4 竖轴，h1~h3=屏幕高 1/4、1/2、3/4 横轴，
     * v?h?=两轴交点（共 9 个）。合法值见 HudOverlay.ANCHORS。
     */
    public String hudAnchor = "free";

    public String resolveBase() {
        String b = baseUrl;
        if (b == null || b.isEmpty()) {
            b = PROD_BASE_URL;
        }
        while (b.endsWith("/")) {
            b = b.substring(0, b.length() - 1);
        }
        return b;
    }

    public String playerUrl(String name) {
        return resolveBase() + "/v1/player?key=" + urlEncode(apiKey) + "&name=" + urlEncode(name);
    }

    private static String urlEncode(String s) {
        if (s == null) {
            return "";
        }
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return s;
        }
    }
}

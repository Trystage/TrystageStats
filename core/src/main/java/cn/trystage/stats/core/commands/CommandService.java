package cn.trystage.stats.core.commands;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.i18n.Localizers;
import cn.trystage.stats.core.ui.Texts;

/**
 * 客户端命令的业务逻辑（与 MC 无关）。
 *
 * <p>平台只做三件事：用 Brigadier 建命令树、把参数解析成基本类型、把 {@link Env#reply} 接到聊天栏。
 * 所有回复文案、参数校验、写配置的顺序都在这里。
 */
public final class CommandService {

    /** 平台要提供的能力。 */
    public interface Env {
        CoreSettings settings();

        StatsCache cache();

        /** 往聊天栏回一行。 */
        void reply(String text);

        void persistLevelHead(boolean on);

        void persistLevelHeadMode(String mode);

        void persistOverlay(boolean on);

        void persistOverlayType(String type);

        void persistScale(float scale);

        void persistPosition(int x, int y);

        void persistAnchor(String anchor);

        void persistApiKey(String key);

        /** 把当前内存设置刷进配置文件。 */
        void save();

        /** 名单里的人全部强制重查（key 变了之后用）。 */
        void refreshNames();

        /** 本地玩家名；拿不到返回 null。 */
        String selfName();

        /** 配置文件名，只用来拼提示文案。 */
        String configFileName();
    }

    private final Env env;

    public CommandService(Env env) {
        this.env = env;
    }

    // ===== /levelhead =====

    public void levelHeadShow() {
        CoreSettings s = env.settings();
        env.reply(Texts.levelHeadShow(s.levelHead, s.levelHeadMode));
        env.reply(Localizers.tr(Texts.LEVEL_HEAD_USAGE));
    }

    public void levelHeadSet(boolean on) {
        env.persistLevelHead(on);
        env.save();
        env.reply(Texts.levelHeadToggled(on));
    }

    public void levelHeadMode(String mode) {
        if (!LevelHeadText.isMode(mode)) {
            env.reply(Localizers.tr(Texts.LEVEL_HEAD_USAGE));
            return;
        }
        env.persistLevelHeadMode(mode);
        env.persistLevelHead(true);
        env.save();
        env.reply(Texts.levelHeadMode(mode));
    }

    // ===== /overlay =====

    public boolean overlayToggle() {
        boolean on = !env.settings().overlay;
        env.persistOverlay(on);
        env.save();
        env.reply(Texts.overlayToggled(on));
        return on;
    }

    public void scaleShow() {
        env.reply(Texts.scaleShow(env.settings().hudScale));
    }

    public void scaleSet(double value) {
        env.persistScale(OverlayGeometry.clampScale((float) value));
        env.save();
        env.reply(Texts.scaleSet(env.settings().hudScale));
    }

    public void typeShow() {
        env.reply(Texts.typeShow(env.settings().overlayType));
        env.reply(Localizers.tr(Texts.TYPE_OPTIONS));
        env.reply(Localizers.tr(Texts.TYPE_HINT));
    }

    public void typeSet(String type) {
        env.persistOverlayType(type);
        env.save();
        String now = env.settings().overlayType;
        env.reply(Texts.typeSet(now, OverlayLayout.header(now, 0, 0)));
    }

    // ===== /moveui =====

    public void positionShow() {
        CoreSettings s = env.settings();
        env.reply(Texts.positionShow(s.hudX, s.hudY, s.hudAnchor, s.hudScale));
        env.reply(Localizers.tr(Texts.POSITION_HELP));
    }

    public void moveTo(int x, int y) {
        env.persistPosition(x, y);
        // 手动坐标优先：从锚点模式切回 free，否则位置会被锚点盖掉
        env.persistAnchor("free");
        env.save();
        env.reply(Texts.positionMoved(x, y));
    }

    // ===== /tvs =====

    /**
     * 手动写入接口 key，写法 {@code /tvs key 46046f7c-...}。
     * 存完立刻拿自己的名字试查一次，直接告诉用户这个 key 能不能用。
     */
    public void key(String raw) {
        String key = KeyStore.normalize(raw);
        if (key.isEmpty()) {
            env.reply(Localizers.tr(Texts.KEY_USAGE));
            return;
        }
        env.persistApiKey(key);
        env.save();
        // 之前的查询结果全是"没有 key"，现在 key 有了必须重查，否则面板一直显示旧状态
        env.refreshNames();
        env.reply(Texts.keySaved(Texts.mask(key), env.configFileName()));
        verify(key);
    }

    /** 拿自己的名字试查一次，把结果直接回到聊天栏。 */
    public void verify(final String key) {
        final String self = env.selfName();
        if (self == null || self.isEmpty()) {
            return;
        }
        env.reply(Texts.verifying(self));
        env.cache().request(self, true, new StatsCache.Callback() {
            @Override
            public void onResult(String name, ApiResult result) {
                env.reply(describe(key, result));
            }
        });
    }

    public void status() {
        CoreSettings s = env.settings();
        String key = s.apiKey == null ? "" : s.apiKey.trim();
        env.reply(Texts.statusKey(key.isEmpty() ? null : Texts.mask(key)));
        env.reply(Texts.statusRequests(env.cache().requestCount(),
                env.cache().cachedCount(), env.cache().cacheHitCount()));
        env.reply(Texts.statusPanel(s.overlay, s.hudX, s.hudY, s.hudAnchor, s.hudScale,
                s.overlayType, s.hudMaxRows, s.levelHead));
        String self = env.selfName();
        if (self != null && !self.isEmpty()) {
            ApiResult r = env.cache().peek(self);
            env.reply(Texts.statusSelf(self, r == null ? Localizers.tr(Texts.NOT_QUERIED) : describe(key, r)));
        }
    }

    /** key 校验结果 → 一句话。 */
    public static String describe(String key, ApiResult r) {
        if (r == null) {
            return Localizers.tr(Texts.VERIFY_NO_RESULT);
        }
        switch (r.status) {
            case OK:
                return Localizers.tr(Texts.VERIFY_OK);
            case UNAUTHORIZED:
                return Localizers.tr(Texts.VERIFY_UNAUTHORIZED);
            case NO_KEY:
                return Localizers.tr(Texts.VERIFY_NO_KEY);
            case NOT_FOUND:
            case NO_PLAYER:
                return Localizers.tr(Texts.VERIFY_NO_DATA);
            case RATE_LIMITED:
                return Localizers.tr(Texts.VERIFY_RATE_LIMITED);
            case NETWORK_ERROR:
                return Texts.verifyNetworkError(r.message);
            default:
                return Texts.verifyFailed(String.valueOf(r.status), r.message);
        }
    }
}

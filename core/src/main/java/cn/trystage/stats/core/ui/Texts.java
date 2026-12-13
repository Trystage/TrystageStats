package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.i18n.Localizers;

import java.util.Locale;

/** 给玩家看的文案。真实文本在语言文件里，这里只是键名和参数顺序。 */
public final class Texts {

    private Texts() {
    }

    public static final String KEY_MISSING_HEADER = "trystagestats.key.missing_header";

    public static String levelHeadShow(boolean on, String mode) {
        return Localizers.tr("trystagestats.levelhead.show", on ? Localizers.tr("trystagestats.levelhead.on")
                : Localizers.tr("trystagestats.levelhead.off"), mode);
    }

    public static final String LEVEL_HEAD_USAGE = "trystagestats.levelhead.usage";

    public static String levelHeadToggled(boolean on) {
        return Localizers.tr(on ? "trystagestats.levelhead.toggled_on" : "trystagestats.levelhead.toggled_off");
    }

    public static String levelHeadMode(String mode) {
        return Localizers.tr("trystagestats.levelhead.mode", mode);
    }

    public static String overlayToggled(boolean on) {
        return Localizers.tr(on ? "trystagestats.overlay.toggled_on" : "trystagestats.overlay.toggled_off");
    }

    public static String scaleShow(float scale) {
        return Localizers.tr("trystagestats.overlay.scale.show", f2(scale));
    }

    public static String scaleSet(float scale) {
        return Localizers.tr("trystagestats.overlay.scale.set", f2(scale));
    }

    public static String typeShow(String type) {
        return Localizers.tr("trystagestats.overlay.type.show", type);
    }

    public static final String TYPE_OPTIONS = "trystagestats.overlay.type.options";

    public static final String TYPE_HINT = "trystagestats.overlay.type.hint";

    public static String typeSet(String now, String header) {
        return Localizers.tr("trystagestats.overlay.type.set", now, header);
    }

    public static String positionShow(int x, int y, String anchor, float scale) {
        return Localizers.tr("trystagestats.moveui.show", x, y, anchor, f2(scale));
    }


    public static final String POSITION_HELP = "trystagestats.moveui.help";

    public static String positionMoved(int x, int y) {
        return Localizers.tr("trystagestats.moveui.moved", x, y);
    }

    public static final String KEY_USAGE = "trystagestats.key.usage";

    public static String keySaved(String masked, String configFileName) {
        return Localizers.tr("trystagestats.key.saved", masked, configFileName);
    }

    public static String verifying(String self) {
        return Localizers.tr("trystagestats.key.verifying", self);
    }

    public static String statusKey(String maskedOrNull) {
        return maskedOrNull == null
                ? Localizers.tr("trystagestats.status.key_missing")
                : Localizers.tr("trystagestats.status.key_set", maskedOrNull);
    }

    public static String statusRequests(int requests, int cached, int hits) {
        return Localizers.tr("trystagestats.status.requests", requests, cached, hits);
    }

    public static String statusPanel(boolean overlay, int x, int y, String anchor,
                                     float scale, String type, int maxRows, boolean levelHead) {
        return Localizers.tr("trystagestats.status.panel",
                Localizers.tr(overlay ? "trystagestats.common.on" : "trystagestats.common.off"),
                x, y, anchor, scale, type, maxRows,
                Localizers.tr(levelHead ? "trystagestats.common.on" : "trystagestats.common.off"));
    }

    public static String statusSelf(String self, String desc) {
        return Localizers.tr("trystagestats.status.self", self, desc);
    }

    public static final String NOT_QUERIED = "trystagestats.status.not_queried";

    public static final String VERIFY_NO_RESULT = "trystagestats.verify.no_result";
    public static final String VERIFY_OK = "trystagestats.verify.ok";
    public static final String VERIFY_UNAUTHORIZED = "trystagestats.verify.unauthorized";
    public static final String VERIFY_NO_KEY = "trystagestats.verify.no_key";
    public static final String VERIFY_NO_DATA = "trystagestats.verify.no_data";
    public static final String VERIFY_RATE_LIMITED = "trystagestats.verify.rate_limited";

    public static String verifyNetworkError(String message) {
        return Localizers.tr("trystagestats.verify.network", message);
    }

    public static String verifyFailed(String status, String message) {
        return Localizers.tr("trystagestats.verify.failed", status,
                message == null || message.isEmpty() ? "" : " " + message);
    }

    /** 只露头尾，中间用点：46046f7c…f21a。 */
    public static String mask(String key) {
        if (key == null || key.length() <= 12) {
            return "****";
        }
        return key.substring(0, 8) + "…" + key.substring(key.length() - 4);
    }

    public static String f2(float v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}

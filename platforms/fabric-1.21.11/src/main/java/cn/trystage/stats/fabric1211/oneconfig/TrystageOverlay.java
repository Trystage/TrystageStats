package cn.trystage.stats.fabric1211.oneconfig;

import cn.trystage.stats.core.KeyStore;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.fabric1211.ClientRuntime;
import cn.trystage.stats.fabric1211.FabricConfig;
import cn.trystage.stats.fabric1211.TrystageStatsFabric;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;
import org.polyfrost.oneconfig.api.hud.v1.Hud;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.oneconfig.api.hud.v1.HudResize;
import org.polyfrost.compose.layout.PolyAlign;

import java.util.List;

public final class TrystageOverlay extends Hud {

    @Dropdown(title = "显示类型", description = "面板内显示内容的类型",
            options = {"起床战争", "决斗游戏", "现代决斗"})
    public static int overlayType = 0;

    @Text(title = "API 密钥", placeholder = "try-xxxxxxxx")
    public static String apiKey = "";

    private static TrystageOverlay instance;

    private TrystageOverlay() {
        super("trystageoverlay.json", "TrystageOverlay", Hud.Category.getINFO());
    }

    public static void init() {
        syncFromRuntime();
        instance = new TrystageOverlay();
        instance.setShowBackground(false);
        instance.setShowInTab(false);
        // 锚点/对齐不锁死：位置以 OneConfig 的 frame 坐标为准（见 HudOverlay 里的 frameX/frameY）
        // 开关交给 OneConfig 的存档（profile）决定，启动时把我们的配置播种进去，之后以它为准
        if (!ClientRuntime.SETTINGS.overlay) {
            instance.setHudEnabled(false);
        }
        // 自己的 hudScale 推进 OneConfig 的 customScale：这样边框和内容用的是同一个缩放源
        instance.setCustomScale(ClientRuntime.SETTINGS.hudScale > 0.0F ? ClientRuntime.SETTINGS.hudScale : 1.0F);
        // 上次的位置记在我们的配置里，启动时推回 OneConfig，否则它会从左上角开始
        if (ClientRuntime.SETTINGS.hudX != 0 || ClientRuntime.SETTINGS.hudY != 0) {
            instance.setAbsolutePosition((float) ClientRuntime.SETTINGS.hudX, (float) ClientRuntime.SETTINGS.hudY);
        }
        HudManager.register(instance);
        bindCallbacks();
    }

    @Override
    public void Content(androidx.compose.runtime.Composer composer, int changed) {
    }

    @Override
    public boolean update() {
        return false;
    }

    @Override
    public HudResize getResizeAxes() {
        // 编辑器拖四角会走 setStaticW/setStaticH，渲染侧按 frameW/frameH 等比缩放
        return HudResize.Both;
    }

    @Override
    public void setHudEnabled(boolean enabled) {
        super.setHudEnabled(enabled);
        ClientRuntime.SETTINGS.overlay = enabled;
        FabricConfig.setOverlay(enabled);
    }

    public static HudLocation overlay() {
        final TrystageOverlay h = instance;
        if (h == null) {
            return null;
        }
        return new HudLocation() {
            @Override
            public int x() {
                return Math.round(h.getX());
            }

            @Override
            public int y() {
                return Math.round(h.getY());
            }

            @Override
            public void size(int width, int height) {
                h.setRenderedW(width);
                h.setRenderedH(height);
            }

            @Override
            public float scale() {
                return h.getEffectiveScale();
            }

            @Override
            public void setPosition(int x, int y) {
                h.setAbsolutePosition((float) x, (float) y);
            }

            @Override
            public float rawScale() {
                return h.getCustomScale();
            }

            @Override
            public float configScale() {
                return h.getCustomScale();
            }

            @Override
            public void setScale(float value) {
                h.setCustomScale(value);
            }

            @Override
            public float textScale() {
                float v = h.getTextScale();
                return v > 0.0F ? v : 1.0F;
            }

            @Override
            public boolean textShadow() {
                return h.getShowShadow();
            }

            @Override
            public float frameW() {
                return h.getStaticWidth() ? h.getStaticW() : 0.0F;
            }

            @Override
            public float frameH() {
                return h.getStaticWidth() ? h.getStaticH() : 0.0F;
            }

            @Override
            public float frameX() {
                return h.getFrameX();
            }

            @Override
            public float frameY() {
                return h.getFrameY();
            }

            @Override
            public float pivotX() {
                return fraction(h.getAlignment(), true);
            }

            @Override
            public float pivotY() {
                return fraction(h.getAlignment(), false);
            }

            @Override
            public boolean enabled() {
                // 编辑器里那个开关可能落在同一类的另一个实例上（OneConfig 会按 hud-registry 自己建一份），
                // 所以同类的实例全都关着，才算真的关。
                boolean anyEnabled = false;
                for (Hud other : HudManager.instances()) {
                    if (other instanceof TrystageOverlay && other.getHudEnabled()) {
                        anyEnabled = true;
                        break;
                    }
                }
                boolean on = anyEnabled && h.getHudEnabled() && !h.getHidden() && !h.getEffectivelyHidden()
                        && h.shouldShow() && !HudManager.isSuppressed(h);
                return on;
            }

            @Override
            public boolean ready() {
                return true;
            }
        };
    }

    private static void syncFromRuntime() {
        overlayType = indexOf(OverlayGeometry.TYPES_IN_ORDER, ClientRuntime.SETTINGS.overlayType);
        apiKey = ClientRuntime.SETTINGS.apiKey == null ? "" : ClientRuntime.SETTINGS.apiKey;
    }

    private static void bindCallbacks() {
        instance.addCallback("overlayType", (java.lang.Runnable) () -> {
            ClientRuntime.SETTINGS.overlayType = typeId(overlayType);
            FabricConfig.setOverlayType(ClientRuntime.SETTINGS.overlayType);
        });
        instance.addCallback("apiKey", (java.lang.Runnable) () -> {
            String key = KeyStore.normalize(apiKey);
            ClientRuntime.SETTINGS.apiKey = key;
            FabricConfig.setApiKey(key);
            ClientRuntime.CACHE.clear();
            ClientRuntime.SESSION.refreshAll();
        });
    }

    /** PolyAlign → 0/0.5/1：名字里带 Left/Right、Top/Bottom 就是 0/1，其余取中点。 */
    private static float fraction(PolyAlign align, boolean horizontal) {
        String name = align.name();
        if (horizontal) {
            if (name.contains("Left")) {
                return 0.0F;
            }
            if (name.contains("Right")) {
                return 1.0F;
            }
            return 0.5F;
        }
        if (name.contains("Top")) {
            return 0.0F;
        }
        if (name.contains("Bottom")) {
            return 1.0F;
        }
        return 0.5F;
    }
    static String typeId(int index) {
        List<String> ids = OverlayGeometry.TYPES_IN_ORDER;
        return index >= 0 && index < ids.size() ? ids.get(index) : "bedwars";
    }

    private static int indexOf(List<String> ids, String value) {
        int i = ids.indexOf(value);
        return i < 0 ? 0 : i;
    }
}

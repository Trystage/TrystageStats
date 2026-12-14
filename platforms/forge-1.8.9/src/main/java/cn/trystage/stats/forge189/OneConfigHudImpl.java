package cn.trystage.stats.forge189;

import cc.polyfrost.oneconfig.hud.TextHud;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.i18n.Localizers;
import cn.trystage.stats.core.ui.OverlayLayout;

import java.util.List;

/**
 * 战绩面板的 OneConfig HUD 形态（V0 API）。
 *
 * <p>继承 {@link TextHud}：文字、阴影、背景、位置、缩放全交给 OneConfig 的 HUD Editor，
 * 我们只负责把 {@link OverlayLayout} 算出来的行塞进去。类里不放任何 static 字段
 * （OneConfig 会反射扫描 Config 子类的 static 字段，final 的会直接炸）。
 */
public final class OneConfigHudImpl extends TextHud {

    public OneConfigHudImpl() {
        // enabled=true，默认位置 (4,4)
        super(true, 4, 4);
    }

    @Override
    protected void getLines(List<String> out, boolean example) {
        CoreSettings s = ClientRuntime.settings;
        if (s == null) {
            out.add("§7TrystageStats");
            return;
        }
        if (example) {
            // HUD Editor 里没有真实数据时给一行示例，方便调位置
            out.add("§f[100✩] §7K §f1,234 §7W §f56 §8· §7FKDR §f2.5");
            return;
        }
        List<OverlayLayout.Row> rows = OverlayLayout.build(
                ClientRuntime.session.names(), ClientRuntime.cache, s.hudMaxRows, s.overlayType);
        if (rows.isEmpty()) {
            out.add("§7" + Localizers.tr("trystagestats.overlay.waiting"));
            return;
        }
        for (OverlayLayout.Row row : rows) {
            out.add(row.text);
        }
    }
}

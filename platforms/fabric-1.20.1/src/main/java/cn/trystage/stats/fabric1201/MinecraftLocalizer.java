package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.i18n.Localizer;
import net.minecraft.client.resource.language.I18n;

public final class MinecraftLocalizer implements Localizer {

    @Override
    public String tr(String key, Object... args) {
        if (!I18n.hasTranslation(key)) {
            return null;
        }
        return args == null || args.length == 0 ? I18n.translate(key) : I18n.translate(key, args);
    }
}

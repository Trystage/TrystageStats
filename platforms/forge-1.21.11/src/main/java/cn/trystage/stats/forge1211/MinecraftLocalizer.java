package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.i18n.Localizer;
import net.minecraft.client.resources.language.I18n;

import java.util.Locale;

public final class MinecraftLocalizer implements Localizer {

    @Override
    public String tr(String key, Object... args) {
        if (!I18n.exists(key)) {
            return null;
        }
        String pattern = I18n.get(key);
        return args == null || args.length == 0 ? pattern : String.format(Locale.ROOT, pattern, args);
    }
}
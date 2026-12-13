package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.i18n.Localizer;
import net.minecraft.locale.Language;

import java.util.Locale;

public final class MinecraftLocalizer implements Localizer {

    @Override
    public String tr(String key, Object... args) {
        Language lang = Language.getInstance();
        String pattern = lang.getOrDefault(key);
        if (pattern == null || pattern.equals(key)) {
            return null;
        }
        return args == null || args.length == 0 ? pattern : String.format(Locale.ROOT, pattern, args);
    }
}
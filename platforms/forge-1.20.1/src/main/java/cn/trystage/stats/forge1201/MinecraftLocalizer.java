package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.i18n.Localizer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;

import java.util.Locale;

/**
 * 语言键 → 文本。必须拿<b>未格式化</b>的原串再自己 {@code String.format}：
 * {@code I18n.get(key)} 会把参数按空数组格式化，模板里带 {@code %s} 时直接抛
 * {@code IllegalFormatException}，被 I18n 吞掉变成 "Format error: §fBedwars Level: %s[%s✩] "。
 */
public final class MinecraftLocalizer implements Localizer {

    @Override
    public String tr(String key, Object... args) {
        if (!I18n.exists(key)) {
            return null;
        }
        String pattern = Language.getInstance().getOrDefault(key);
        return args == null || args.length == 0 ? pattern : String.format(Locale.ROOT, pattern, args);
    }
}
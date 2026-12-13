package cn.trystage.stats.core.i18n;

/**
 * 字符串翻译入口。平台层用 Minecraft 的 {@code I18n} 实现，core 里只有一个中文兜底实现。
 */
public interface Localizer {

    /**
     * @param key  语言键，如 {@code trystagestats.overlay.header.bedwars}
     * @param args 按 {@code String.format} 顺序填入的参数
     * @return 当前语言下的文本；没有这个键时返回键本身
     */
    String tr(String key, Object... args);
}

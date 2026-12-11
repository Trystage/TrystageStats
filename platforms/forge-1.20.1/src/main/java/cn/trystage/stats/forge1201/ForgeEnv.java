package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.commands.CommandService;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

/**
 * core {@link CommandService.Env} 的 Forge 实现：回复走命令源（没有命令源时落到聊天栏），
 * 写配置全部转给 {@link StatsConfig}。业务判断一条都不在这。
 */
final class ForgeEnv implements CommandService.Env {

    private final CommandSourceStack source;

    /** @param source 命令源；快捷键触发的命令传 null，回复落到聊天栏 */
    ForgeEnv(CommandSourceStack source) {
        this.source = source;
    }

    @Override
    public CoreSettings settings() {
        return ClientRuntime.SETTINGS;
    }

    @Override
    public StatsCache cache() {
        return ClientRuntime.CACHE;
    }

    @Override
    public void reply(String text) {
        if (source != null) {
            source.sendSuccess(() -> Component.literal(text), false);
        } else {
            ForgePlatform.INSTANCE.chat(text);
        }
    }

    @Override
    public void persistLevelHead(boolean on) {
        StatsConfig.setLevelHead(on);
    }

    @Override
    public void persistLevelHeadMode(String mode) {
        StatsConfig.setLevelHeadMode(mode);
    }

    @Override
    public void persistOverlay(boolean on) {
        StatsConfig.setOverlay(on);
        ClientRuntime.SETTINGS.overlay = on;
    }

    @Override
    public void persistOverlayType(String type) {
        StatsConfig.setOverlayType(type);
    }

    @Override
    public void persistScale(float scale) {
        StatsConfig.setScale(scale);
    }

    @Override
    public void persistPosition(int x, int y) {
        StatsConfig.setPosition(x, y);
        ClientRuntime.SETTINGS.hudX = x;
        ClientRuntime.SETTINGS.hudY = y;
    }

    @Override
    public void persistAnchor(String anchor) {
        StatsConfig.setAnchor(anchor);
    }

    @Override
    public void persistApiKey(String key) {
        StatsConfig.setApiKey(key);
    }

    @Override
    public void save() {
        StatsConfig.save();
    }

    @Override
    public void refreshNames() {
        ClientRuntime.SESSION.refreshAll();
    }

    @Override
    public String selfName() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? null : mc.player.getGameProfile().getName();
    }

    @Override
    public String configFileName() {
        return "config/trystagestats-client.toml";
    }
}

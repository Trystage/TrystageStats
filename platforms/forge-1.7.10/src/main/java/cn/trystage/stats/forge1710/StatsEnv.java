package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.commands.CommandService;
import net.minecraft.client.Minecraft;

/** core {@link CommandService.Env}  1.8.9  */
final class StatsEnv implements CommandService.Env {

    private final boolean quiet;

    StatsEnv() {
        this(false);
    }

    StatsEnv(boolean quiet) {
        this.quiet = quiet;
    }

    @Override
    public CoreSettings settings() {
        return ClientRuntime.settings;
    }

    @Override
    public StatsCache cache() {
        return ClientRuntime.cache;
    }

    @Override
    public void reply(String text) {
        if (!quiet) {
            ForgeStatsPlatform.INSTANCE.chat(text);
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
        ClientRuntime.settings.overlay = on;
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
        ClientRuntime.settings.hudX = x;
        ClientRuntime.settings.hudY = y;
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
        ClientRuntime.session.refreshAll();
    }

    @Override
    public String selfName() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.thePlayer == null ? null : mc.thePlayer.getCommandSenderName();
    }

    @Override
    public String configFileName() {
        return "config/trystagestats.cfg";
    }
}

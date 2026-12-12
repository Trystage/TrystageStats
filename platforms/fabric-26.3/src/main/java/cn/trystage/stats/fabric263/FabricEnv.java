package cn.trystage.stats.fabric263;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.commands.CommandService;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** core {@link CommandService.Env} 的 Fabric 实现，业务判断一条都不在这。 */
final class FabricEnv implements CommandService.Env {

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
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            mc.gui.hud.getChat().addServerSystemMessage(Component.literal(text == null ? "" : text));
        }
    }

    @Override
    public void persistLevelHead(boolean on) {
        FabricConfig.setLevelHead(on);
    }

    @Override
    public void persistLevelHeadMode(String mode) {
        FabricConfig.setLevelHeadMode(mode);
    }

    @Override
    public void persistOverlay(boolean on) {
        FabricConfig.setOverlay(on);
        ClientRuntime.SETTINGS.overlay = on;
    }

    @Override
    public void persistOverlayType(String type) {
        FabricConfig.setOverlayType(type);
    }

    @Override
    public void persistScale(float scale) {
        FabricConfig.setScale(scale);
    }

    @Override
    public void persistPosition(int x, int y) {
        FabricConfig.setPosition(x, y);
        ClientRuntime.SETTINGS.hudX = x;
        ClientRuntime.SETTINGS.hudY = y;
    }

    @Override
    public void persistAnchor(String anchor) {
        FabricConfig.setAnchor(anchor);
    }

    @Override
    public void persistApiKey(String key) {
        FabricConfig.setApiKey(key);
    }

    @Override
    public void save() {
        FabricConfig.save();
    }

    @Override
    public void refreshNames() {
        ClientRuntime.SESSION.refreshAll();
    }

    @Override
    public String selfName() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? null : mc.player.getGameProfile().name();
    }

    @Override
    public String configFileName() {
        return "config/trystagestats.properties";
    }
}

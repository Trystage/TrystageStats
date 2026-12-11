package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsCache;
import cn.trystage.stats.core.commands.CommandService;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** core {@link CommandService.Env} 的 Fabric 实现，业务判断一条都不在这。 */
final class FabricEnv implements CommandService.Env {

    private final FabricClientCommandSource source;

    FabricEnv(FabricClientCommandSource source) {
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
        Text message = Text.literal(text == null ? "" : text);
        if (source != null) {
            source.sendFeedback(message);
        } else {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.inGameHud != null) {
                mc.inGameHud.getChatHud().addMessage(message);
            }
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
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player == null ? null : mc.player.getGameProfile().getName();
    }

    @Override
    public String configFileName() {
        return "config/trystagestats.properties";
    }
}

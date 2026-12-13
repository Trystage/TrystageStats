package cn.trystage.stats.fabric1201;

import net.fabricmc.api.ClientModInitializer;

/**
 * Fabric 入口（1.20.1）。
 *
 * <p>Fabric 没有 Forge 那种配置 DSL，也没有静态事件总线：配置从
 * {@code config/trystagestats.properties} 读，事件走 {@code fabric-api} 的回调注册。
 * 业务逻辑一行没改，改动都在这几个"接线"类里。
 */
public final class TrystageStatsFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        cn.trystage.stats.core.i18n.Localizers.set(new MinecraftLocalizer());
        ClientRuntime.SETTINGS.apiKey = cn.trystage.stats.core.KeyStore.normalize(ClientRuntime.SETTINGS.apiKey);
        FabricConfig.load();
        ChatEvents.register();
        FabricCommands.register();
        OverlayKeybind.register();
        HudOverlay.register();
        TrystageStatsFabric.LOG("trystagestats initialized");
    }

    static void LOG(String msg) {
        System.out.println("[trystagestats] " + msg);
    }
}


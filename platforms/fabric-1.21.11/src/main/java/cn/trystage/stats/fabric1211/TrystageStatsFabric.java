package cn.trystage.stats.fabric1211;

import net.fabricmc.api.ClientModInitializer;

/**
 * Fabric 入口（1.21.11）。
 *
 * <p>本模块不引用 fabric-api：HUD、tick、聊天、名牌、客户端命令四处全部用 Mixin 挂原版方法
 * （见 {@code trystagestats.mixins.json}），所以 fabric-api 升级不会打断构建。
 * 配置依旧是 {@code config/trystagestats.properties}。
 */
public final class TrystageStatsFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        cn.trystage.stats.core.i18n.Localizers.set(new MinecraftLocalizer());
        ClientRuntime.SETTINGS.apiKey = cn.trystage.stats.core.KeyStore.normalize(ClientRuntime.SETTINGS.apiKey);
        FabricConfig.load();
        // OneConfig 在场就把面板注册进去；不在场这一步什么都不做。
        cn.trystage.stats.fabric1211.oneconfig.OneConfigCompat.init();
        TrystageStatsFabric.LOG("trystagestats initialized");
    }

    public static void LOG(String msg) {
        System.out.println("[trystagestats] " + msg);
    }
}
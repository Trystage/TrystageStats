package cn.trystage.stats.fabric1211.oneconfig;

import cn.trystage.stats.fabric1211.TrystageStatsFabric;
import net.fabricmc.loader.api.FabricLoader;

public final class OneConfigCompat {

    private static final String OVERLAY = "cn.trystage.stats.fabric1211.oneconfig.TrystageOverlay";
    private static final String LEVELHEAD = "cn.trystage.stats.fabric1211.oneconfig.TrystageLevelHead";

    private static boolean failed;

    private static HudLocation hudValue;
    private static boolean hudTried;

    private OneConfigCompat() {
    }

    public static HudLocation hud() {
        if (!present()) {
            return null;
        }
        if (!hudTried) {
            hudTried = true;
            try {
                Class<?> hook = Class.forName(OVERLAY, true, OneConfigCompat.class.getClassLoader());
                hudValue = (HudLocation) hook.getMethod("overlay").invoke(null);
            } catch (Throwable ignored) {
                hudValue = null;
            }
        }
        if (hudValue != null && !hudValue.ready()) {
            return null;
        }
        return hudValue;
    }

    public static boolean present() {
        try {
            return FabricLoader.getInstance().isModLoaded("oneconfig");
        } catch (Throwable t) {
            return false;
        }
    }

    public static void init() {
        if (failed || !present()) {
            return;
        }
        try {
            ClassLoader cl = OneConfigCompat.class.getClassLoader();
            Class.forName(OVERLAY, true, cl).getMethod("init").invoke(null);
            Class.forName(LEVELHEAD, true, cl).getMethod("init").invoke(null);
            TrystageStatsFabric.LOG("OneConfig panels registered: TrystageOverlay, TrystageLevelHead");
        } catch (Throwable t) {
            failed = true;
            Throwable cause = t.getCause() == null ? t : t.getCause();
            TrystageStatsFabric.LOG("OneConfig panel register failed: " + cause);
            cause.printStackTrace();
        }
    }
}
package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.CoreSettings;

/** 头顶战绩该不该画：可见性、自己、距离这些判断从平台描边代码里搬出来。 */
public final class LevelHeadRules {

    /** 超过这个距离（方块²，64 格）就不画，免得远处一排小字糊在一起。 */
    public static final double MAX_DISTANCE_SQ = 4096.0D;

    private LevelHeadRules() {
    }

    /**
     * @param settings  当前设置
     * @param isSelf    被渲染的实体就是本地玩家
     * @param invisible 对本地玩家隐形（喝隐身药水之类）
     * @param discrete  名字被标记为 discrete（alt 管理器隐藏）
     * @param distanceSq 到本地玩家的距离平方
     */
    public static boolean visible(CoreSettings settings, boolean isSelf,
                                  boolean invisible, boolean discrete, double distanceSq) {
        return settings.levelHead
                && !invisible
                && !discrete
                && (!isSelf || settings.showOwnTag)
                && distanceSq <= MAX_DISTANCE_SQ;
    }
}

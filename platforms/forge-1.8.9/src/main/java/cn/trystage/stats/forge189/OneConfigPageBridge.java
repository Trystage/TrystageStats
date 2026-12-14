package cn.trystage.stats.forge189;

/**
 * OneConfig 页面的抽象：本接口**不引用任何 OneConfig 的类**。
 *
 * <p>玩家没装 OneConfig 时，实现类 {@code OneConfigPageImpl} 根本不会被加载，
 * 主类只跟这个接口打交道，自然不会出现 {@code NoClassDefFoundError: cc/polyfrost/...}。
 */
public interface OneConfigPageBridge {

    /** 每个客户端 tick 调一次：把 OneConfig 里改过的值写回 .cfg。 */
    void sync();
}

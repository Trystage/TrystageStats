package cn.trystage.stats.core;

/**
 * 平台桥。core 不允许直接碰 MC 类，所有需要落到游戏线程 / 需要打日志的地方都走这里。
 */
public interface Platform {

    /** 把任务丢回游戏主线程（渲染/聊天/发包都必须在主线程）。 */
    void runOnMainThread(Runnable task);

    /** 打日志，平台各自实现（Forge 用 LogManager，Fabric 用 SLF4J）。 */
    void log(String message);

    /** 往客户端聊天栏推一条消息；平台若不方便实现可空转。 */
    void chat(String message);
}

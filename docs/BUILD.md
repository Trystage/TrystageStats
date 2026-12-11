# 构建与验证

`core` 是纯 Java（字节码 8），8 个平台模块各自编一个 mod jar，`core` 的源码直接编进每个平台的 jar，
所以没有 `api` / `implementation` 的运行时依赖问题，装模组不用附带第二个文件。

## 版本矩阵

| 模块 | 构建插件 | Gradle | JDK | 目标 |
|---|---|---|---|---|
| `core` | `java-library` | 8.12 | 8+（编译用 17+） | 无 MC 依赖 |
| `platforms/forge-1.20.1` | ForgeGradle 6.0.54 | 8.12 | 17 | Forge 47.4.9 / 1.20.1 |
| `platforms/forge-1.21.11` | ForgeGradle 6.0.54 | 8.12 | 21 | Forge 61.0.4 / 1.21.11 |
| `platforms/forge-26.3` | ForgeGradle 6.0.54 | 8.12 | 21 | Forge 66.1.11 / 26.3 |
| `platforms/fabric-1.20.1` | Fabric Loom 1.10.5 | 8.12 | 17 | Fabric / 1.20.1（yarn） |
| `platforms/fabric-1.21.11` | Fabric Loom 1.10.5 | 8.12 | 21 | Fabric / 1.21.11（official） |
| `platforms/fabric-26.3` | Fabric Loom 1.10.5 | 8.12 | 21 | Fabric / 26.3（official） |
| `platforms/forge-1.7.10` | ForgeGradle 1.2 | 4.10.3（独立构建） | 8 | Forge 10.13.4 / 1.7.10 |
| `platforms/forge-1.8.9` | ForgeGradle 1.2 | 4.10.3（独立构建） | 8 | Forge 11.15.1 / 1.8.9 |

Gradle wrapper 在根目录，版本 8.12。**两个 Fabric 模块不依赖 fabric-api**：HUD / tick / 聊天 / 名牌
全用 Mixin 挂原版方法，所以 fabric-api 的 API 重构打不穿构建，也少一个下载目标。**1.7.10 / 1.8.9 不进根构建**：
ForgeGradle 1.2 只认 Gradle 4.x 和 JDK 8，和现代插件放一个构建里必然打架，所以它们是独立构建，进各自目录跑。

## 常用命令

```bash
./gradlew :core:check                        # core 编译 + 全部离线测试
./gradlew :core:runLive -Pplayer=Trystage4C01 -Pkey=<API_KEY>   # 打真接口看一行输出

# 只开某个平台（settings.gradle.kts 默认只带 forge-1.20.1，避免一次拉 8 套加载器依赖）
./gradlew -Ptrystage.modules=forge-1.20.1 :forge-1.20.1:build
./gradlew -Ptrystage.modules=forge-1.20.1 :forge-1.20.1:runClient

./gradlew -Ptrystage.modules=forge-1.21.11,fabric-1.20.1 build
```

老版本（在模块目录里，用它自己的 wrapper）：

```bash
cd platforms/forge-1.8.9 && ./gradlew build
```

## 不开客户端也能验证的部分

`./gradlew :core:check` 会跑两套断言，全部离线、不碰 MC、不需要 key：

- `CoreSmokeTest`（33 项）：URL 拼装、缓存 TTL / 去重 / 并发、ApiResult 状态映射、JSON 解析容错
- `OverlaySmokeTest`（67 项）：每档配色、称号前缀、行格式、排序、截断、未知玩家文案

渲染那部分（坐标、字体、事件时机）只能进客户端看，所以平台模块刻意把渲染压到几十行：
拿列 → 交给 core → 画字符串，出问题基本只会是坐标偏移，改 `hudX`/`hudY` 即可。

## 把 core 接进你自己的模组

不需要额外 SDK，`core/` 就是 SDK，Java 8 字节码，任何加载器都能编进去：

```java
CoreSettings settings = new CoreSettings();
settings.apiKey = "你的 key";

Platform platform = new Platform() {           // 三个方法，接你自己的调度器
    public void runOnMainThread(Runnable r) { /* 丢回游戏线程 */ }
    public void log(String msg) { /* 你的 logger */ }
    public void chat(String msg) { /* 可选 */ }
};

StatsCache cache = new StatsCache(
        new StatsApi(settings, new JdkHttpTransport(), platform), platform, settings);

cache.request("Notch");                        // 后台异步，立刻返回
PlayerStats stats = cache.peekStats("Notch");  // 渲染线程只读，没查完返回 null
if (stats != null) {
    String line = OverlayLayout.headLine(stats);       // 不带名字的一行：FK/FKDR/W/WLR/K/★
    String row  = OverlayLayout.ofStats(stats).text;   // 带称号和名字的整行
}
```

`platforms/forge-1.20.1` 的 `HudOverlay` / `LevelHead` 就是照这个顺序抄下来的，可以直接对着改。

## 常见问题

- **`您的构建当前配置为使用不兼容的 Java 25 和 Gradle 8.12`（IDEA 同步失败）**：
  Gradle 8.12 最高只认 JDK 23。**不要**把 Gradle 升到 9.x——实测 ForgeGradle 6.0.54 会直接抛
  `Found Gradle version Gradle 9.1.0. Versions Gradle 9.0 and newer are not supported yet`，
  ForgeGradle 1.2 更不用说。工程里已经在 `gradle.properties` 写了
  `org.gradle.java.home=F:/ideaproject/java/zul21`；如果 IDEA 仍然报这个，去 Settings →
  Build Tools → Gradle → Gradle JVM 手动选 `F:\ideaproject\java\zul21`（Zulu 21），再同步。
- **首次构建卡住**：要拉 Minecraft、映射和加载器，网慢属于正常；离线环境只能跑 `:core:check`。
- **改了配置没生效**：Forge 侧保存后触发 `ModConfigEvent`，会自动 rebind 到同一个 `CoreSettings` 实例，
  不需要重启客户端。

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

## Legacy 平台：1.8.9 / 1.7.10

这两个版本不能进主工程（Gradle 8.12），各自带独立 wrapper，构建链路如下：

| 平台 | 工具链 | Gradle | JDK | 命令 |
| --- | --- | --- | --- | --- |
| forge-1.8.9 | ForgeGradle 2.1 (1.8.9-11.15.1.2318) | 4.10.3（模块自带 wrapper） | 8 | `platforms/forge-1.8.9/gradlew.bat build` |
| forge-1.7.10 | ForgeGradle 1.2 (1.7.10-10.13.4.1614) | 2.14（`F:\ideaproject\gradle-2.14`） | 8 | `gradle-2.14\bin\gradle.bat build` |

一键构建（两个都跑）：`.\build-legacy.ps1`

### 踩过的坑（改之前先看）

1. **核心源码不会被自动带上**：FG 1.2 / 2.1 都把源码先拷到 `build/sources/main/java` 再编译，所以要在 `build.gradle` 里
   把 `../../core/src/main/java` 加进 `sourceSets.main.java.srcDirs`；1.8.9 用 `copy` 任务补，1.7.10 用 `srcDirs`。
2. **FG 1.2 只认 Gradle 2.x**：Gradle 4.10.3 下 apply `forge` 插件会直接抛 `You must set the Minecraft Version!`。
3. **javac 默认按 GBK 读源码**：中文注释/字符串必须显式 `options.encoding = 'UTF-8'`，否则报"未结束的字符串"。
   1.7.10 模块的源码目前是纯 ASCII，避免这条链路继续踩编码。
4. **1.7.10 API 差异**：`ScaledResolution(mc, displayWidth, displayHeight)`、`KeyBinding.setKeyBindState`、
   `RenderManager.instance`、`getCommandSenderName()`、`cpw.mods.fml.*`、`@Mod` 没有 `clientSideOnly`；
   没有 `addScheduledTask`，主线程任务走 `ForgeStatsPlatform` 的队列 + 客户端 tick 排空。
5. 产物：`platforms/forge-1.8.9/build/libs/trystagestats-1.8.9-<ver>-1.8.9.jar`、
   `platforms/forge-1.7.10/build/libs/trystagestats-1.7.10-<ver>-1.7.10.jar`。**不要拷进任何 `run/mods`**。

## OneConfig（可选兼容，fabric-1.21.11）

模组不硬依赖 OneConfig；装了才把配置页注册进去，入口是
`platforms/fabric-1.21.11/src/main/java/cn/trystage/stats/fabric1211/oneconfig/OneConfigCompat.java`，
真正的 Config 类在 `.../oneconfig/OneConfigHook.java`。

- 编译期：`compileOnly org.polyfrost.oneconfig:config:1.11.2`、`config-impl:1.11.2`，都 `transitive = false`。
  （直接依赖 `1.21.11-fabric` 那个坐标会把 58 个传递依赖拉进来，构建会卡死。）
- 运行期：`modLocalRuntime files("libs/…")`，Loom 会把这些 jar remap 成 named 再放进 runClient，
  这就是"runClient 里带 deobf 的 mod jar"；`build/libs` 里的产物不进 `run/mods`。
- `libs/` 里需要 4 个 jar（`.gitignore` 忽略 `*.jar`，换机器要重下）：
  1. `OneConfig-1.21.11-fabric-1.11.2.jar`（Modrinth 的 fat jar，14.3MB，带 44 个嵌套库）
  2. `fabric-api-0.141.7+1.21.11.jar`（maven.fabricmc.net）
  3. `fabric-language-kotlin-1.14.4+kotlin.2.5.0.jar`（maven.fabricmc.net）
  4. `polycompose-1.21.11-fabric-3.1.5.jar`（repo.polyfrost.org/releases）
- OneConfig/polycompose 的发行 jar 必须打两个补丁，否则 Loom 1.10.5 会拒绝：
  - `fabric.mod.json` 的 `accessWidener` 指向的 `*.classtweaker` 换成 classic `accessWidener v2` 头（内容相同）；
  - `META-INF/MANIFEST.MF` 删掉 `Fabric-Loom-Version`（OneConfig 写的是 1.19.7，比我们的 Loom 新）。

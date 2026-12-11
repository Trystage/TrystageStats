# TrystageStats

Hypixel 风格的客户端增强模组，数据来自自建统计接口 `https://api.trystage.cn/v1/player`：进世界自动查一遍周围玩家，把起床战绩直接铺在屏幕上。

## 功能

| 模块 | 说明 |
|---|---|
| Overlay 列表 | 当前世界每个玩家一行：段位+名字、FK、FKDR、Wins、WLR、Kills、★等级，按 FKDR 降序 |
| LevelHead | 玩家头顶名字下方挂一行紧凑战绩 |

## 目录结构

```
TrystageStats/
├─ core/                       纯 Java 共享层，零第三方依赖，不含任何 MC 引用
│  └─ src/main/java/cn/trystage/stats/core/
│     ├─ json/                 自带最小 JSON 解析（避开各版本 Gson 差异）
│     ├─ http/                 HttpTransport 抽象 + JDK 实现
│     ├─ model/                PlayerStats（上游 player 节点模型）
│     ├─ ui/                   OverlayLayout / RankFormatter / StatPalette（纯文本渲染）
│     └─ (根)                  StatsApi、StatsCache、KeyStore、CoreSettings、Platform
├─ platforms/
│  ├─ forge-1.7.10/            ForgeGradle 1.2 · JDK 8
│  ├─ forge-1.8.9/             ForgeGradle 1.2 · JDK 8
│  ├─ forge-1.20.1/            ForgeGradle 6 · JDK 17
│  ├─ forge-1.21.11/           ForgeGradle 6 · JDK 21
│  ├─ forge-26.3/              ForgeGradle 6 · JDK 21
│  ├─ fabric-1.20.1/           Loom · JDK 17
│  ├─ fabric-1.21.11/          Loom · JDK 21（不含 fabric-api，事件走 Mixin）
│  └─ fabric-26.3/             Loom · JDK 21（不含 fabric-api，事件走 Mixin）
├─ docs/                       接口说明、段位渲染规则、版本矩阵、构建说明
├─ gradlew / gradle/           Gradle wrapper（8.12）
└─ nya/                        本地数据与草稿（.gitignore 已忽略，不进版本库）
```

设计上 core 只输出**带颜色码的字符串**和**纯数值计算**，平台层只负责量宽度、画字符串、塞进 HUD 或名牌渲染事件。所以 8 个版本模块的渲染代码都能压到几十行，逻辑不会分叉。

## 快速开始

```bash
./gradlew :core:check                     # core 编译 + 全部离线断言（不联网、不需要 key）
./gradlew -Ptrystage.modules=forge-1.20.1 :forge-1.20.1:build   # 编一个 mod jar
./gradlew -Ptrystage.modules=forge-1.20.1 :forge-1.20.1:runClient
```

只想看一行真实输出，不想开客户端：

```bash
./gradlew :core:runLive -Pplayer=Trystage4C01 -Pkey=<API_KEY>
```

`settings.gradle.kts` 默认只带 `forge-1.20.1` 一个平台模块，其它平台用 `-Ptrystage.modules=...` 打开，
避免一次同步把 8 套加载器依赖全拉下来。Gradle/JDK 对应关系、1.7.10 与 1.8.9 的独立构建方式见
[docs/BUILD.md](docs/BUILD.md)，版本矩阵见 [docs/VERSIONS.md](docs/VERSIONS.md)。

## 配置项

平台模块把下面这些字段映射成各自的配置（Forge 的 `Configuration` / Fabric 的 `Config`），业务代码共用同一份 `CoreSettings`：

| 字段 | 默认 | 说明 |
|---|---|---|
| `baseUrl` | `https://api.trystage.cn` | 接口地址 |
| `apiKey` | 空 | 接口 key，也支持游戏内命令与聊天抓取 |
| `levelHead` / `overlay` | `true` | 两个渲染模块的总开关 |
| `connectTimeoutMs` / `readTimeoutMs` | `1500` / `2500` | HTTP 超时 |
| `cacheTtlSeconds` | `300` | 同一玩家结果的缓存时长 |
| `maxConcurrentRequests` | `2` | 并发请求上限 |
| `hudX` / `hudY` / `hudMaxRows` | `4` / `4` / `8` | Overlay 位置与行数上限 |

## 文档

- [docs/API.md](docs/API.md) —— 接口端点、响应约定、字段说明、key 来源
- [docs/RANKS.md](docs/RANKS.md) —— 段位名到游戏内前缀的渲染规则与配色
- [docs/VERSIONS.md](docs/VERSIONS.md) —— 版本矩阵与命名约定
- [docs/BUILD.md](docs/BUILD.md) —— 构建命令、Gradle/JDK 对应关系、不开客户端怎么验证、如何把 core 接进自己的模组

## 约定

- `core` 不引入任何第三方库，也不引用 MC 类；需要落到主线程的操作统一走 `Platform`。
- 渲染线程只读缓存，永不阻塞；网络失败静默降级。
- `nya/` 是本地数据目录，已被 `.gitignore` 忽略，不要往里放需要上版本库的内容。

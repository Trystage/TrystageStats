# 版本矩阵

`core` 是纯 Java、零依赖、无 MC 引用的共享层，所有平台模块只依赖它 + 各自的加载器 API。

| MC 版本 | 加载器 | 构建工具 | 目录 | JDK | 状态 |
|---|---|---|---|---|---|
| — | — | — | `core` | 8 | 已完成：接口层 / 缓存 / Overlay 文本层，单测全过 |
| 1.7.10 | Forge 10.13.4.1614 | ForgeGradle 1.2 | `platforms/forge-1.7.10` | 8 | 目录已建，渲染层待写 |
| 1.8.9 | Forge 11.15.1.2318 | ForgeGradle 1.2 | `platforms/forge-1.8.9` | 8 | 目录已建，渲染层待写 |
| 1.20.1 | Forge 47.4.10 | MDG `[6.0.16,6.2)` | `platforms/forge-1.20.1` | 17 | 目录已建，渲染层待写 |
| 1.21.11 | NeoForge | MDG 2.x | `platforms/forge-1.21.11` | 21 | 目录已建，渲染层待写 |
| 26.3 | NeoForge | MDG 2.x | `platforms/forge-26.3` | 21 | 目录已建，加载器坐标待填 |
| 1.20.1 | Fabric 0.15.x | Loom 1.6 | `platforms/fabric-1.20.1` | 17 | 目录已建，渲染层待写 |
| 1.21.11 | Fabric 0.16.x | Loom 1.9 | `platforms/fabric-1.21.11` | 21 | 目录已建，渲染层待写 |
| 26.3 | Fabric | Loom | `platforms/fabric-26.3` | 21 | 目录已建，加载器坐标待填 |

## 说明

1. **1.7.10 / 1.8.9 只有 Forge**（Fabric 从 1.14 起），这两个版本各一份模块。
2. **1.21.11 起官方线是 NeoForge**，Forge 在该版本通常滞后；目录名沿用 `forge-1.21.11`，构建按 NeoForge 走。
3. **26.3** 是 2026 年起的版本命名，`forge-26.3` / `fabric-26.3` 目录已建，构建脚本里的 NeoForge / Loom 坐标与 mappings 版本待确认后填。
4. 1.7.10、1.8.9 的渲染层要用 `FontRenderer` + `RenderGameOverlayEvent` 老 API；1.20.1+ 用 `RegisterGuiOverlaysEvent` 与 `RenderNameTagEvent`，core 侧的 `OverlayLayout` 两边通用。

## 命名约定

- modid：`trystagestats`（低版本 Forge 要求小写无特殊字符）
- 包名：`cn.trystage.stats.<platform>`
  - `cn.trystage.stats.core` — 共享层
  - `cn.trystage.stats.legacy` — 1.7.10 / 1.8.9
  - `cn.trystage.stats.forge` — 1.20.1+
  - `cn.trystage.stats.fabric` — Fabric
- 产物名：`trystagestats-<mcversion>-<loader>-<modversion>.jar`

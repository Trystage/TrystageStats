# 段位前缀渲染

接口返回的是**段位名**，不是可直接显示的文本，模组侧要自己把它渲染成聊天栏 / 列表里的前缀。

## 取哪几个字段

| 字段 | 用途 |
|---|---|
| `player.rank` | 实际段位，大写下划线格式，如 `MVP_PLUS_PLUS`、`OWNER`、`DEFAULT`。**优先用它** |
| `player.packageRank` | 权限等级，如 `HELPER`、`MVP_PLUS`。`rank` 取不到时回退 |
| `player.rankPlusColor` | 「+」段的颜色名（Hypixel 风格），段位没有「+」段时该键不存在 |

## rank 值 → 显示前缀

| rank | 前缀（游戏内） |
|---|---|
| `DEFAULT` / 空 | 无前缀，名字灰色 |
| `VIP` | `&a[VIP]` |
| `VIP_PLUS` | `&a[VIP&6+&a]` |
| `MVP` | `&b[MVP]` |
| `MVP_PLUS` | `&b[MVP&c+&b]` |
| `MVP_PLUS_PLUS` | `&6[MVP&c++&6]` |
| `YOUTUBE` | `&c[&fYOUTUBE&c]` |
| `BILIBILI` | `&d[Bilibili]` |
| `OWNER` / `ADMIN` / `GM` / `BUILD` / `BUILD_PLUS` | `&c[&9T&c]`（统一 `[T]` 标记，不带段位字样） |
| `HELPER` / `STAFFALT` | 无组级前缀，游戏内不显示 |

`&` 在游戏里换成 `§`。实现见 `core/src/main/java/cn/trystage/stats/core/ui/RankFormatter.java`。

## 两条容易写错的规则

1. **名字颜色 = 前缀里最后一个生效色码**。`MVP+` 是青色名，`MVP++` 是金色名，`[T]` 是红色名，无前缀是灰色名。
2. **`rankPlusColor` 只覆盖紧邻「+」串的那个色码**。例如 `MVP++` 的 `&c++` 在 `rankPlusColor=DARK_BLUE` 时变成 `&1++`，前缀其余部分不变；没有「+」段的段位（`VIP`、`YOUTUBE`）忽略该键。

## 颜色码速查

`0` 黑 `1` 深蓝 `2` 深绿 `3` 深青 `4` 深红 `5` 深紫 `6` 金 `7` 灰 `8` 深灰 `9` 蓝 `a` 绿 `b` 青 `c` 红 `d` 淡紫 `e` 黄 `f` 白。

色名与色码一一对应，即 `DARK_BLUE=1`、`LIGHT_PURPLE=d`、`GOLD=6`。

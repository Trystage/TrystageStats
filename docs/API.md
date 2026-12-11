## 端点

```
GET https://api.trystage.cn/v1/player?key=<API_KEY>&name=<玩家名>
```

- 只接受 `name`（玩家名），传 `uuid` 返回 400
- key 走 query，不需要额外 header

## 响应约定

| 场景 | HTTP | body |
|---|---|---|
| 正常 | 200 | `{"success":true,"player":{...}}` |
| 玩家无记录 | 200 | `{"success":false,"player":null}` |
| key 无效 | 403 | 空 / 挑战页 |

客户端判定顺序固定为：**HTTP 状态码 → `success` → `player != null`**，任一层失败一律按"无数据"处理，不允许把异常抛到渲染线程。

## key 来源

服务端 `/api new` 生成。模组按以下优先级取：

1. 配置项 `apiKey`
2. 游戏内命令 `/tvs key <uuid>`
3. 聊天栏自动抓取（`/api new` 的回显里带 key，命中即写入配置）
4. 服务端 plugin message `trystagestats:key`（可选，需服务端插件配合）

## 字段

- `player.uuid` / `player.name`
- `player.rank`（特殊身份，如 `OWNER`）/ `player.packageRank`（付费等级，如 `MVP_PLUS`）
- 网络等级：`player.level.lastlevel`
- 起床战争：`player.stats.Bedwars.*`，键形如 `wins_bedwars`、`final_kills_bedwars`、`four_four_wins_bedwars`
- 起床等级：`player.bedwarsLevel.level` / `xp` / `xpRequired`
- 决斗：`player.stats.Duels.fights|wins|losses`
- 练习：`player.stats.Practice.kills|deaths`

## 注意事项

- 字段名是**下划线风格**，不是 Hypixel 的驼峰命名，建模时别照抄 Hypixel 库。
- `first_play_time_bedwars` / `last_play_time_bedwars` 是**毫秒时间戳**。
- 客户端超时必须短（默认连接 1.5s / 读取 2.5s），失败静默降级，不能卡渲染。

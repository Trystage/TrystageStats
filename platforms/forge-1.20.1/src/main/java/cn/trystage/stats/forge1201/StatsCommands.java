package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.StatsCache;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 客户端命令：{@code /overlay}、{@code /moveui}、{@code /tvs key <key>}、{@code /tvs status}。
 *
 * <p>都是纯客户端命令，用 {@link RegisterClientCommandsEvent} 注册（只进客户端命令表），不会发到服务器。
 * 改完的值直接写回 {@code config/trystagestats-client.toml}，重启游戏仍然生效。
 */
final class StatsCommands {

    /** 默认面板位置：屏幕左侧偏中，别贴左上角。 */
    private static final int DEFAULT_X = 200;
    private static final int DEFAULT_Y = 80;

    @SubscribeEvent
    public void onRegister(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("overlay")
                .executes(ctx -> toggleOverlay(ctx.getSource()))
                .then(Commands.literal("scale")
                        .executes(ctx -> showScale(ctx.getSource()))
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.5, 2.0))
                                .executes(ctx -> setScale(ctx.getSource(),
                                        DoubleArgumentType.getDouble(ctx, "value")))))
                .then(Commands.literal("type")
                        .executes(ctx -> showType(ctx.getSource()))
                        .then(Commands.literal("stats")
                                .executes(ctx -> setType(ctx.getSource(), "stats")))
                        .then(Commands.literal("bedwars_fkdr")
                                .executes(ctx -> setType(ctx.getSource(), "bedwars_fkdr")))
                        .then(Commands.literal("duels_kd")
                                .executes(ctx -> setType(ctx.getSource(), "duels_kd")))
                        .then(Commands.literal("bilibili")
                                .executes(ctx -> setType(ctx.getSource(), "bilibili")))
                        .then(Commands.literal("bedwars_wins")
                                .executes(ctx -> setType(ctx.getSource(), "bedwars_wins")))
                        .then(Commands.literal("bedwars_games")
                                .executes(ctx -> setType(ctx.getSource(), "bedwars_games")))
                        .then(Commands.literal("practice_kills")
                                .executes(ctx -> setType(ctx.getSource(), "practice_kills")))));
        dispatcher.register(Commands.literal("moveui")
                .executes(ctx -> showPosition(ctx.getSource()))
                .then(Commands.literal("center").executes(ctx -> moveTo(ctx.getSource(), DEFAULT_X, DEFAULT_Y)))
                .then(Commands.argument("x", IntegerArgumentType.integer(0, 4096))
                        .then(Commands.argument("y", IntegerArgumentType.integer(0, 4096))
                                .executes(ctx -> moveTo(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx, "x"),
                                        IntegerArgumentType.getInteger(ctx, "y"))))));
        dispatcher.register(Commands.literal("levelhead")
                .executes(ctx -> showLevelHead(ctx.getSource()))
                .then(Commands.literal("on").executes(ctx -> setLevelHead(ctx.getSource(), true)))
                .then(Commands.literal("off").executes(ctx -> setLevelHead(ctx.getSource(), false)))
                .then(Commands.literal("bedwars_level")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "bedwars_level")))
                .then(Commands.literal("bedwars_fkdr")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "bedwars_fkdr")))
                .then(Commands.literal("bedwars_wins")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "bedwars_wins")))
                .then(Commands.literal("bedwars_games")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "bedwars_games")))
                .then(Commands.literal("duels_kd")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "duels_kd")))
                .then(Commands.literal("duels_wins")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "duels_wins")))
                .then(Commands.literal("practice_kills")
                        .executes(ctx -> selectLevelHead(ctx.getSource(), "practice_kills"))));
        dispatcher.register(Commands.literal("tvs")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("key")
                        .executes(ctx -> status(ctx.getSource()))
                        .then(Commands.argument("value", StringArgumentType.greedyString())
                                .executes(ctx -> setKey(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "value"))))));
    }

    private int showLevelHead(CommandSourceStack source) {
        CoreSettings s = ClientRuntime.SETTINGS;
        reply(source, "§7头顶战绩：" + (s.levelHead ? "§a开" : "§7关") + " §7指标：§f" + s.levelHeadMode);
        reply(source, "§7/levelhead <bedwars_level|bedwars_fkdr|bedwars_wins|bedwars_games"
                + "|duels_kd|duels_wins|practice_kills|on|off>");
        return 1;
    }

    private int setLevelHead(CommandSourceStack source, boolean on) {
        StatsConfig.setLevelHead(on);
        StatsConfig.save();
        reply(source, on ? "§a头顶战绩：开" : "§7头顶战绩：关");
        return 1;
    }

    private int selectLevelHead(CommandSourceStack source, String mode) {
        StatsConfig.setLevelHeadMode(mode);
        StatsConfig.setLevelHead(true);
        StatsConfig.save();
        reply(source, "§a头顶战绩已切换为 §f" + mode);
        return 1;
    }

    private int toggleOverlay(CommandSourceStack source) {
        CoreSettings s = ClientRuntime.SETTINGS;
        boolean on = !s.overlay;
        StatsConfig.setOverlay(on);
        StatsConfig.save();
        s.overlay = on;
        reply(source, on ? "§a战绩面板：开" : "§7战绩面板：关");
        return 1;
    }

    private int showPosition(CommandSourceStack source) {
        CoreSettings s = ClientRuntime.SETTINGS;
        reply(source, "§7当前面板：位置 §f" + s.hudX + " " + s.hudY + "§7，对齐 §f" + s.hudAnchor
                + "§7，缩放 §f" + String.format(java.util.Locale.ROOT, "%.2f", s.hudScale));
        reply(source, "§7聊天栏打开后：按住面板拖动=挪位置（标题靠近吸附轴——屏幕 1/4、1/2、3/4 横竖线，交点 9 个——自动吸附）；"
                + "按住右下角小方块拖拽=改大小；"
                + "§f/moveui <x> <y>§7 手动位置，§f/moveui center§7 回默认");
        return 1;
    }

    private int moveTo(CommandSourceStack source, int x, int y) {
        StatsConfig.setPosition(x, y);
        // 手动坐标优先：从锚点模式切回 free，否则位置会被锚点盖掉
        StatsConfig.setAnchor("free");
        StatsConfig.save();
        reply(source, "§a面板位置已改为 §f" + x + " " + y + "§7（对齐切回 free）");
        return 1;
    }

    private int showScale(CommandSourceStack source) {
        CoreSettings s = ClientRuntime.SETTINGS;
        reply(source, "§7面板缩放：§f" + String.format(java.util.Locale.ROOT, "%.2f", s.hudScale)
                + "§7；聊天栏里输入 §f/overlay scale <0.5~2.0>§7 实时预览，回车生效");
        return 1;
    }

    private int setScale(CommandSourceStack source, double value) {
        StatsConfig.setScale(value);
        StatsConfig.save();
        reply(source, "§a面板缩放已改为 §f"
                + String.format(java.util.Locale.ROOT, "%.2f", ClientRuntime.SETTINGS.hudScale));
        return 1;
    }

    private int showType(CommandSourceStack source) {
        CoreSettings s = ClientRuntime.SETTINGS;
        reply(source, "§7面板类型：§f" + s.overlayType);
        reply(source, "§7可选：§fstats§7(全量) §fbedwars_fkdr §fbedwars_wins §fbedwars_games");
        reply(source, "§7另有：§fduels_kd §fpractice_kills §fbilibili§7；切换用 §f/overlay type <类型>");
        return 1;
    }

    private int setType(CommandSourceStack source, String type) {
        StatsConfig.setOverlayType(type);
        StatsConfig.save();
        reply(source, "§a面板类型已切换为 §f" + ClientRuntime.SETTINGS.overlayType);
        return 1;
    }

    /**
     * 手动写入接口 key，写法 {@code /tvs key 46046f7c-...}。
     * 存完立刻拿自己的名字试查一次，直接告诉用户这个 key 能不能用。
     */
    private int setKey(CommandSourceStack source, String value) {
        String key = cn.trystage.stats.core.KeyStore.normalize(value);
        if (key.isEmpty()) {
            reply(source, "§c用法：/tvs key <key>");
            return 0;
        }
        StatsConfig.setApiKey(key);
        StatsConfig.save();
        ClientRuntime.SETTINGS.apiKey = key;
        // 之前的查询结果全是"没有 key"，现在 key 有了必须重查，否则面板一直显示旧状态
        WhoTracker.refreshAll();
        reply(source, "§a接口 key 已保存：§f" + mask(key) + " §7（已写入 config/trystagestats-client.toml）");
        verify(source, key);
        return 1;
    }

    /** 拿自己的名字试查一次，把结果直接回到聊天栏。 */
    private void verify(CommandSourceStack source, final String key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        final String self = mc.player.getGameProfile().getName();
        reply(source, "§7正在用 §f" + self + "§7 校验 key…");
        StatsCache cache = ClientRuntime.CACHE;
        cache.request(self, true, new StatsCache.Callback() {
            @Override
            public void onResult(String name, ApiResult result) {
                reply(source, describe(key, result));
            }
        });
    }

    private String describe(String key, ApiResult r) {
        if (r == null) {
            return "§7校验没拿到结果，稍后敲 §f/tvs status§7 看";
        }
        switch (r.status) {
            case OK:
                return "§akey 有效 §7（已查到该玩家的数据）";
            case UNAUTHORIZED:
                return "§ckey 无效 §7（接口返回 401/403，去服务器 §f/api new§7 重新要一个）";
            case NO_KEY:
                return "§ckey 是空的 §7，用 §f/tvs key <key>";
            case NOT_FOUND:
            case NO_PLAYER:
                return "§akey 有效 §7（只是这个名字没有起床数据）";
            case RATE_LIMITED:
                return "§ekey 有效但被限流 §7，过一会儿再试";
            case NETWORK_ERROR:
                return "§ckey 校验时网络不通 §7：" + r.message;
            default:
                return "§ckey 校验失败 §7：" + r.status + (r.message == null || r.message.isEmpty() ? "" : " " + r.message);
        }
    }

    private int status(CommandSourceStack source) {
        CoreSettings s = ClientRuntime.SETTINGS;
        String key = s.apiKey == null ? "" : s.apiKey.trim();
        reply(source, "§7key：" + (key.isEmpty() ? "§c未设置 §7用 §f/tvs key <key>" : "§a已设置 §f" + mask(key)));
        reply(source, "§7接口请求 §f" + ClientRuntime.CACHE.requestCount()
                + " §7次，缓存 §f" + ClientRuntime.CACHE.cachedCount()
                + " §7人，命中 §f" + ClientRuntime.CACHE.cacheHitCount() + " §7次");
        reply(source, "§7面板：" + (s.overlay ? "§a开" : "§7关") + " §7位置 §f" + s.hudX + " " + s.hudY
                + " §7对齐 §f" + s.hudAnchor + " §7缩放 §f" + s.hudScale + " §7类型 §f" + s.overlayType
                + " §7最多 §f" + s.hudMaxRows + " §7行；头顶：" + (s.levelHead ? "§a开" : "§7关"));
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            String self = mc.player.getGameProfile().getName();
            ApiResult r = ClientRuntime.CACHE.peek(self);
            reply(source, "§7自己（§f" + self + "§7）：" + (r == null ? "§8还没查过" : describe(key, r)));
        }
        return 1;
    }

    /** 只露头尾，中间用点：46046f7c…f21a。 */
    private static String mask(String key) {
        if (key.length() <= 12) {
            return "****";
        }
        return key.substring(0, 8) + "…" + key.substring(key.length() - 4);
    }

    private static void reply(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }
}

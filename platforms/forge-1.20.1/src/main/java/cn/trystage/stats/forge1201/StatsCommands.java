package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.commands.CommandService;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 客户端命令树。这里只建 Brigadier 结构 + 解析参数，业务全部走 core 的 {@link CommandService}。
 *
 * <p>都是纯客户端命令，用 {@link RegisterClientCommandsEvent} 注册（只进客户端命令表），不会发到服务器。
 * 改完的值直接写回 {@code config/trystagestats-client.toml}，重启游戏仍然生效。
 */
final class StatsCommands {

    @SubscribeEvent
    public void onRegister(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        LiteralArgumentBuilder<CommandSourceStack> overlay = Commands.literal("overlay")
                .executes(ctx -> {
                    service(ctx).overlayToggle();
                    return 1;
                })
                .then(Commands.literal("scale")
                        .executes(ctx -> {
                            service(ctx).scaleShow();
                            return 1;
                        })
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(
                                        OverlayGeometry.MIN_SCALE, OverlayGeometry.MAX_SCALE))
                                .executes(ctx -> {
                                    service(ctx).scaleSet(DoubleArgumentType.getDouble(ctx, "value"));
                                    return 1;
                                })))
                .then(Commands.literal("type")
                        .executes(ctx -> {
                            service(ctx).typeShow();
                            return 1;
                        }));
        for (String type : OverlayGeometry.TYPES_IN_ORDER) {
            overlay.then(Commands.literal(type).executes(ctx -> {
                service(ctx).typeSet(type);
                return 1;
            }));
        }
        dispatcher.register(overlay);

        dispatcher.register(Commands.literal("moveui")
                .executes(ctx -> {
                    service(ctx).positionShow();
                    return 1;
                })
                .then(Commands.literal("center").executes(ctx -> {
                    service(ctx).moveTo(OverlayGeometry.DEFAULT_X, OverlayGeometry.DEFAULT_Y);
                    return 1;
                }))
                .then(Commands.argument("x", IntegerArgumentType.integer(0, 4096))
                        .then(Commands.argument("y", IntegerArgumentType.integer(0, 4096))
                                .executes(ctx -> {
                                    service(ctx).moveTo(IntegerArgumentType.getInteger(ctx, "x"),
                                            IntegerArgumentType.getInteger(ctx, "y"));
                                    return 1;
                                }))));

        LiteralArgumentBuilder<CommandSourceStack> levelHead = Commands.literal("levelhead")
                .executes(ctx -> {
                    service(ctx).levelHeadShow();
                    return 1;
                })
                .then(Commands.literal("on").executes(ctx -> {
                    service(ctx).levelHeadSet(true);
                    return 1;
                }))
                .then(Commands.literal("off").executes(ctx -> {
                    service(ctx).levelHeadSet(false);
                    return 1;
                }));
        for (final String mode : LevelHeadText.MODES) {
            levelHead.then(Commands.literal(mode).executes(ctx -> {
                service(ctx).levelHeadMode(mode);
                return 1;
            }));
        }
        dispatcher.register(levelHead);

        dispatcher.register(Commands.literal("tvs")
                .executes(ctx -> {
                    service(ctx).status();
                    return 1;
                })
                .then(Commands.literal("status").executes(ctx -> {
                    service(ctx).status();
                    return 1;
                }))
                .then(Commands.literal("key")
                        .executes(ctx -> {
                            service(ctx).status();
                            return 1;
                        })
                        .then(Commands.argument("value", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    service(ctx).key(StringArgumentType.getString(ctx, "value"));
                                    return 1;
                                }))));
    }

    private static CommandService service(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        return new CommandService(new ForgeEnv(ctx.getSource()));
    }

    /** 快捷键触发的开关：没有命令源，回复落到聊天栏。 */
    static boolean toggleOverlay() {
        return new CommandService(new ForgeEnv(null)).overlayToggle();
    }
}

package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.commands.CommandService;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.command.CommandRegistryAccess;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** 客户端命令树（Fabric）：结构照抄 Forge 模块，业务全部走 core 的 {@link CommandService}。 */
final class FabricCommands {

    private FabricCommands() {
    }

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                build(dispatcher, registryAccess));
    }

    private static void build(CommandDispatcher<FabricClientCommandSource> dispatcher,
                              CommandRegistryAccess registryAccess) {
        LiteralArgumentBuilder<FabricClientCommandSource> overlay = literal("overlay")
                .executes(ctx -> {
                    service(ctx.getSource()).overlayToggle();
                    return 1;
                })
                .then(literal("scale")
                        .executes(ctx -> {
                            service(ctx.getSource()).scaleShow();
                            return 1;
                        })
                        .then(com.mojang.brigadier.builder.RequiredArgumentBuilder
                                .<FabricClientCommandSource, Double>argument("value",
                                        DoubleArgumentType.doubleArg(OverlayGeometry.MIN_SCALE,
                                                OverlayGeometry.MAX_SCALE))
                                .executes(ctx -> {
                                    service(ctx.getSource()).scaleSet(DoubleArgumentType.getDouble(ctx, "value"));
                                    return 1;
                                })))
                .then(literal("type")
                        .executes(ctx -> {
                            service(ctx.getSource()).typeShow();
                            return 1;
                        }));
        for (String type : OverlayGeometry.TYPES_IN_ORDER) {
            overlay.then(literal(type).executes(ctx -> {
                service(ctx.getSource()).typeSet(type);
                return 1;
            }));
        }
        dispatcher.register(overlay);

        dispatcher.register(literal("moveui")
                .executes(ctx -> {
                    service(ctx.getSource()).positionShow();
                    return 1;
                })
                .then(literal("center").executes(ctx -> {
                    service(ctx.getSource()).moveTo(OverlayGeometry.DEFAULT_X, OverlayGeometry.DEFAULT_Y);
                    return 1;
                }))
                .then(com.mojang.brigadier.builder.RequiredArgumentBuilder
                        .<FabricClientCommandSource, Integer>argument("x",
                                IntegerArgumentType.integer(0, 4096))
                        .then(com.mojang.brigadier.builder.RequiredArgumentBuilder
                                .<FabricClientCommandSource, Integer>argument("y",
                                        IntegerArgumentType.integer(0, 4096))
                                .executes(ctx -> {
                                    service(ctx.getSource()).moveTo(
                                            IntegerArgumentType.getInteger(ctx, "x"),
                                            IntegerArgumentType.getInteger(ctx, "y"));
                                    return 1;
                                }))));

        LiteralArgumentBuilder<FabricClientCommandSource> levelHead = literal("levelhead")
                .executes(ctx -> {
                    service(ctx.getSource()).levelHeadShow();
                    return 1;
                })
                .then(literal("on").executes(ctx -> {
                    service(ctx.getSource()).levelHeadSet(true);
                    return 1;
                }))
                .then(literal("off").executes(ctx -> {
                    service(ctx.getSource()).levelHeadSet(false);
                    return 1;
                }));
        for (final String mode : LevelHeadText.MODES) {
            levelHead.then(literal(mode).executes(ctx -> {
                service(ctx.getSource()).levelHeadMode(mode);
                return 1;
            }));
        }
        dispatcher.register(levelHead);

        dispatcher.register(literal("tvs")
                .executes(ctx -> {
                    service(ctx.getSource()).status();
                    return 1;
                })
                .then(literal("status").executes(ctx -> {
                    service(ctx.getSource()).status();
                    return 1;
                }))
                .then(literal("key")
                        .executes(ctx -> {
                            service(ctx.getSource()).status();
                            return 1;
                        })
                        .then(com.mojang.brigadier.builder.RequiredArgumentBuilder
                                .<FabricClientCommandSource, String>argument("value",
                                        StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    service(ctx.getSource()).key(StringArgumentType.getString(ctx, "value"));
                                    return 1;
                                }))));
    }

    private static CommandService service(FabricClientCommandSource source) {
        return new CommandService(new FabricEnv(source));
    }

    /** 快捷键触发的开关：没有命令源，回复落到聊天栏。 */
    static boolean toggleOverlay() {
        return new CommandService(new FabricEnv(null)).overlayToggle();
    }
}

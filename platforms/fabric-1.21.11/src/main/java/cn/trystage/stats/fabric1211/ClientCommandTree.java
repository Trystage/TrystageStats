package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayLayout;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;

/**
 * 客户端的"影子命令树"：只为了 Tab 补全。
 *
 * <p>1.21.11 模块不带 fabric-api，用不了 {@code ClientCommandRegistrationCallback}，所以由
 * {@code ClientPacketListenerMixin} 在 {@code handleCommands}（服务端下发的命令树到了）之后，
 * 把我们的根命令塞进同一个 dispatcher。真正执行还是 {@code CommandHandler} 在
 * {@code sendCommand} 的 HEAD 拦下来本地跑，这里的 {@code executes} 只是占位。
 */
public final class ClientCommandTree {

    private ClientCommandTree() {
    }

    /** 已经装过就别重复装（换服务器会重新下发命令树）。 */
    public static void install(CommandDispatcher<ClientSuggestionProvider> dispatcher) {
        if (dispatcher == null || dispatcher.getRoot().getChild("tvs") != null) {
            return;
        }

        dispatcher.register(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("tvs")
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("status").executes(ctx -> 1))
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("new").executes(ctx -> 1))
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("key")
                        .then(RequiredArgumentBuilder.<ClientSuggestionProvider, String>argument(
                                        "key", StringArgumentType.greedyString())
                                .executes(ctx -> 1))));

        dispatcher.register(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("overlay")
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("on").executes(ctx -> 1))
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("off").executes(ctx -> 1))
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("scale")
                        .then(RequiredArgumentBuilder.<ClientSuggestionProvider, Double>argument(
                                        "scale", DoubleArgumentType.doubleArg(0.25D, 2.0D))
                                .executes(ctx -> 1)))
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("type")
                        .then(RequiredArgumentBuilder.<ClientSuggestionProvider, String>argument(
                                        "type", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    for (String type : OverlayLayout.TYPES) {
                                        builder.suggest(type);
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> 1))));

        dispatcher.register(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("moveui")
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("center").executes(ctx -> 1))
                .then(RequiredArgumentBuilder.<ClientSuggestionProvider, Double>argument(
                                "x", DoubleArgumentType.doubleArg())
                        .then(RequiredArgumentBuilder.<ClientSuggestionProvider, Double>argument(
                                        "y", DoubleArgumentType.doubleArg())
                                .executes(ctx -> 1))));

        dispatcher.register(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("levelhead")
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("on").executes(ctx -> 1))
                .then(LiteralArgumentBuilder.<ClientSuggestionProvider>literal("off").executes(ctx -> 1))
                .then(RequiredArgumentBuilder.<ClientSuggestionProvider, String>argument(
                                "mode", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            for (String mode : LevelHeadText.MODES) {
                                builder.suggest(mode);
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> 1)));
    }
}
